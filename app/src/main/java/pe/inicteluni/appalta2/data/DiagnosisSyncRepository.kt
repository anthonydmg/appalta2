package pe.inicteluni.appalta2.data


import android.content.Context
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import pe.inicteluni.appalta2.data.db.DatabaseManager
import pe.inicteluni.appalta2.data.db.SharedPrefManager
import pe.inicteluni.appalta2.data.models.*
import pe.inicteluni.appalta2.network.ApiService
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class SyncSummary(
    val total: Int,
    val synced: Int,
    val failed: Int,
    val message: String
)

class DiagnosisSyncRepository(
    private val dbManager: DatabaseManager,
    private val prefs: SharedPrefManager,
    private val api: ApiService
) {

    companion object {
        private const val TAG = "DIAGNOSIS_SYNC"
        private const val BATCH_SIZE = 5
    }

    private fun authorization(): String {
        val token = prefs.getAccessToken()

        if (token.isNullOrBlank()) {
            throw IllegalStateException(
                "No existe una sesión activa. Inicia sesión nuevamente."
            )
        }

        return "Bearer $token"
    }

    suspend fun synchronizePendingDiagnoses(
        userId: Long,
        onProgress: (Int, Int, String) -> Unit
    ): SyncSummary = withContext(Dispatchers.IO) {

        val pending = dbManager.getPendingDiagnosesForSync(userId)

        if (pending.isEmpty()) {
            return@withContext SyncSummary(
                total = 0,
                synced = 0,
                failed = 0,
                message = "No hay diagnósticos pendientes."
            )
        }

        var syncedCount = 0
        var failedCount = 0

        val batches = pending.chunked(BATCH_SIZE)

        batches.forEachIndexed { batchIndex, batch ->

            // FASE 1: registrar metadatos que todavía no tienen ID de servidor.
            val metadataPending = batch.filter {
                it.serverDiagnosisId == null
            }

            if (metadataPending.isNotEmpty()) {
                try {
                    val request = DiagnosisSyncRequest(
                        diagnoses = metadataPending.map { diagnosis ->
                            DiagnosisSyncItem(
                                diagnosis_client_uuid = diagnosis.diagnosisUuid,
                                image_client_uuid = diagnosis.imageUuid,
                                created_date = toIsoDate(diagnosis.createdDate),
                                captured_at = toIsoDate(diagnosis.capturedAt),
                                side_leaf = diagnosis.sideLeaf,
                                latitude = diagnosis.latitude,
                                longitude = diagnosis.longitude,
                                detectedLeafConditions = diagnosis.detectedLeafConditions
                            )
                        }
                    )

                    val response = api.syncDiagnosisMetadata(
                        authorization(),
                        request
                    )

                    if (!response.isSuccessful) {
                        throw Exception(
                            "Error registrando metadatos: HTTP ${response.code()}"
                        )
                    }

                    val body = response.body()
                        ?: throw Exception("Respuesta vacía del servidor.")

                    body.results.forEach { item ->

                        val local = metadataPending.firstOrNull {
                            it.diagnosisUuid == item.diagnosis_client_uuid
                        } ?: return@forEach

                        if (
                            item.status == "METADATA_SYNCED" ||
                            item.status == "SYNCED"
                        ) {
                            val serverId = item.id_diagnosis

                            if (serverId != null) {
                                // Guardar ID del servidor.
                                // El estado local continúa siendo LOCAL.
                                dbManager.updateDiagnosisServerId(
                                    local.diagnosisId,
                                    serverId
                                )
                            } else {
                                dbManager.updateDiagnosisSyncStatus(
                                    local.diagnosisId,
                                    "ERROR"
                                )
                            }
                        } else {
                            dbManager.updateDiagnosisSyncStatus(
                                local.diagnosisId,
                                "ERROR"
                            )
                        }
                    }

                } catch (e: Exception) {
                    Log.e(TAG, "Error enviando metadatos", e)

                    metadataPending.forEach {
                        dbManager.updateDiagnosisSyncStatus(
                            it.diagnosisId,
                            "ERROR"
                        )
                    }
                }
            }

            // FASE 2: subir únicamente imágenes cuyos metadatos
            // tienen un ID de diagnóstico registrado en el servidor.
            val imagesPending = batch.filter { diagnosis ->

                val hasServerId =
                    dbManager.getServerDiagnosisId(diagnosis.diagnosisId) != null

                diagnosis.imageSyncStatus != "UPLOADED" &&
                        hasServerId &&
                        File(diagnosis.optimizedImagePath).exists()
            }

            imagesPending.chunked(BATCH_SIZE).forEach { imageBatch ->

                try {
                    val parts = imageBatch.map { diagnosis ->

                        val file = File(diagnosis.optimizedImagePath)

                        val mimeType = when (
                            file.extension.lowercase()
                        ) {
                            "png" -> "image/png"
                            "webp" -> "image/webp"
                            else -> "image/jpeg"
                        }

                        val requestBody = file.asRequestBody(
                            mimeType.toMediaType()
                        )

                        MultipartBody.Part.createFormData(
                            "files",
                            "${diagnosis.imageUuid}.${file.extension.ifBlank { "jpg" }}",
                            requestBody
                        )
                    }

                    val response = api.uploadOptimizedImages(
                        authorization(),
                        parts
                    )

                    if (!response.isSuccessful) {
                        throw Exception(
                            "Error subiendo imágenes: HTTP ${response.code()}"
                        )
                    }

                    val body = response.body()
                        ?: throw Exception("Respuesta vacía del servidor.")

                    body.results.forEach { result ->

                        val local = imageBatch.firstOrNull {
                            it.imageUuid == result.image_client_uuid
                        } ?: return@forEach

                        val uploadCompleted =
                            result.status == "UPLOADED" &&
                                    result.diagnosis_status == "SYNCED"

                        if (uploadCompleted) {

                            dbManager.updateImageSyncStatus(
                                local.imageUuid,
                                "UPLOADED",
                                result.id_image
                            )

                            dbManager.updateDiagnosisSyncStatus(
                                local.diagnosisId,
                                "SYNCED"
                            )

                        } else {

                            // La imagen no se sincronizó completamente.
                            dbManager.updateImageSyncStatus(
                                local.imageUuid,
                                "ERROR"
                            )

                            // No marcar el diagnóstico como SYNCED.
                            // Si los metadatos están registrados,
                            // permanece en LOCAL.
                            dbManager.updateDiagnosisSyncStatus(
                                local.diagnosisId,
                                "LOCAL"
                            )
                        }
                    }

                } catch (e: Exception) {
                    Log.e(TAG, "Error subiendo imágenes", e)

                    imageBatch.forEach { diagnosis ->

                        dbManager.updateImageSyncStatus(
                            diagnosis.imageUuid,
                            "ERROR"
                        )

                        // El fallo de la imagen no significa que
                        // el registro de metadatos haya fallado.
                        dbManager.updateDiagnosisSyncStatus(
                            diagnosis.diagnosisId,
                            "LOCAL"
                        )
                    }
                }
            }

            // FASE 3: verificar el estado real en SQLite.
            batch.forEach { diagnosis ->

                val isSynced =
                    dbManager.getDiagnosisSyncStatus(
                        diagnosis.diagnosisId
                    ) == "SYNCED" &&
                            dbManager.getImageSyncStatus(
                                diagnosis.imageUuid
                            ) == "UPLOADED"

                if (isSynced) {
                    syncedCount++
                } else {
                    failedCount++
                }

                onProgress(
                    syncedCount + failedCount,
                    pending.size,
                    "Procesando lote ${batchIndex + 1} de ${batches.size}"
                )
            }
        }

        SyncSummary(
            total = pending.size,
            synced = syncedCount,
            failed = failedCount,
            message = if (failedCount == 0) {
                "Sincronización completada."
            } else {
                "Sincronización parcial. Algunos diagnósticos requieren reintento."
            }
        )
    }

    private fun toIsoDate(timestamp: Long): String {
        val formatter = SimpleDateFormat(
            "yyyy-MM-dd'T'HH:mm:ss'Z'",
            Locale.US
        )

        formatter.timeZone = TimeZone.getTimeZone("UTC")

        return formatter.format(Date(timestamp))
    }
}