package pe.inicteluni.appalta2.data.db

import android.content.Context
import android.content.ContentValues
import android.util.Log
import androidx.core.database.getDoubleOrNull
import androidx.core.database.getLongOrNull
import androidx.core.database.getStringOrNull
import pe.inicteluni.appalta2.data.models.DetectedConditionSyncItem
import pe.inicteluni.appalta2.data.models.DiagnoseClass
import pe.inicteluni.appalta2.data.models.Diagnostico
import pe.inicteluni.appalta2.data.models.LocalDiagnosisSync
import pe.inicteluni.appalta2.data.models.User
import java.util.UUID

data class SintomaUI(
    val clase: DiagnoseClass,
    val probabilidad: Float // Ejemplo: 0.94f
)

class DatabaseManager(context: Context){
    private val dbHelper = AppDatabase(context)

    fun insertImage(
        filePath: String,
        optimizedFilePath: String,
        capturedAt: Long,
        clientUuid: String = UUID.randomUUID().toString(),
        latitude: Double? = null,
        longitude: Double? = null
    ): Long {

        val db = dbHelper.writableDatabase

        return try {
            val values = ContentValues().apply {
                put("file_path", filePath)
                put("optimized_file_path", optimizedFilePath)
                put("captured_at", capturedAt)
                put("client_uuid", clientUuid)

                if (latitude != null) put("latitude", latitude)
                else putNull("latitude")

                if (longitude != null) put("longitude", longitude)
                else putNull("longitude")

                put("optimized_sync_status", "PENDING")
                put("original_sync_status", "PENDING")
                putNull("server_image_id")
            }

            val result = db.insertOrThrow("imagen", null, values)

            Log.d("DB_IMAGE", "Imagen insertada. ID: $result")

            result

        } catch (e: Exception) {
            Log.e("DB_IMAGE", "Error insertando imagen", e)
            -1L
        }
    }


    fun deleteDiagnoses(ids: List<Long>): Int {

        if (ids.isEmpty()) return 0

        val db = dbHelper.writableDatabase

        try {
            db.beginTransaction()

            val placeholders = ids.joinToString(",") { "?" }
            val args = ids.map { it.toString() }.toTypedArray()

            // 1. Obtener los IDs de las imágenes asociadas
            val imageIds = mutableListOf<Long>()

            db.rawQuery(
                """
            SELECT id_imagen
            FROM diagnostico
            WHERE id_diagnostico IN ($placeholders)
            """.trimIndent(),
                args
            ).use { cursor ->

                while (cursor.moveToNext()) {
                    imageIds.add(cursor.getLong(0))
                }
            }

            // 2. Eliminar diagnósticos.
            // Los síntomas se eliminan automáticamente
            // si tienen ON DELETE CASCADE.
            val deleted = db.delete(
                "diagnostico",
                "id_diagnostico IN ($placeholders)",
                args
            )

            // 3. Eliminar imágenes asociadas
            if (imageIds.isNotEmpty()) {
                val imagePlaceholders =
                    imageIds.joinToString(",") { "?" }

                db.delete(
                    "imagen",
                    "id_imagen IN ($imagePlaceholders)",
                    imageIds.map { it.toString() }.toTypedArray()
                )
            }

            db.setTransactionSuccessful()

            Log.d(
                "DB_DIAGNOSIS",
                "Diagnósticos eliminados: $deleted"
            )

            return deleted

        } catch (e: Exception) {
            Log.e("DB_DIAGNOSIS", "Error eliminando diagnósticos", e)
            return 0

        } finally {
            db.endTransaction()
        }
    }

//    fun deleteDiagnoses(ids: List<Long>): Int {
//        if(ids.isEmpty()) return 0
//        val db = dbHelper.writableDatabase
//        val placeholder = ids.joinToString(",") { "?" }
//        val result = db.delete(
//            "diagnostico",
//            "id_diagnostico IN ($placeholder)",
//            ids.map { it.toString() }.toTypedArray()
//        )
//        db.close()
//        return result
//    }

    fun insertDiagnosis(
        creationDate: Long,
        idImage: Long,
        idUser: Long,
        clientUuid: String = UUID.randomUUID().toString()
    ): Long {

        val db = dbHelper.writableDatabase

        return try {
            val values = ContentValues().apply {
                put("client_uuid", clientUuid)
                putNull("server_id")

                put("created_date", creationDate)

                put("id_imagen", idImage)
                put("id_user", idUser)

                put("sync_status", "LOCAL")
                put("source", "LOCAL")
            }

            val result = db.insertOrThrow(
                "diagnostico",
                null,
                values
            )

            Log.d(
                "DB_DIAGNOSIS",
                "Diagnóstico insertado. ID: $result, UUID: $clientUuid"
            )

            result

        } catch (e: Exception) {
            Log.e("DB_DIAGNOSIS", "Error insertando diagnóstico", e)
            -1L
        }
    }

    // 2. Guarda cada plaga encontrada asociada a ese evento
    fun insertSintomaDetectado(
        id_diagnostico: Long,
        id_clase: Long,
        probabilidad: Float
    ): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("id_diagnostico", id_diagnostico)
            put("id_clase", id_clase)
            put("probabilidad", probabilidad)
        }

        val result = db.insert("sintoma_detectado", null, values)
        db.close()
        return result
    }

    fun getDiagnosesByUser(user_id: Long): List<Diagnostico> {
        val list_diagnose = mutableListOf<Diagnostico>()
        val db = dbHelper.readableDatabase

        val query = """
        SELECT 
            d.id_diagnostico,
            d.created_date,
            s.probabilidad,
            c.nombre AS clase,
            c.descripcion AS descripcion,
            i.file_path AS ruta_imagen,
            c.id_clase_modelo AS id_clase_modelo
        FROM diagnostico d
        INNER JOIN sintoma_detectado s 
            ON d.id_diagnostico = s.id_diagnostico
        INNER JOIN clase_diagnostico c 
            ON s.id_clase = c.id_clase
        INNER JOIN imagen i 
            ON d.id_imagen = i.id_imagen
        WHERE d.id_user = ?
        ORDER BY d.created_date DESC, s.probabilidad DESC
    """.trimIndent()

        val cursor = db.rawQuery(query, arrayOf(user_id.toString()))

        if (cursor.moveToFirst()) {
            do {
                val diagnostico = Diagnostico(
                    id = cursor.getInt(
                        cursor.getColumnIndexOrThrow("id_diagnostico")
                    ),
                    creation_date = cursor.getLong(
                        cursor.getColumnIndexOrThrow("created_date")
                    ),
                    title = cursor.getString(
                        cursor.getColumnIndexOrThrow("clase")
                    ),
                    image_path = cursor.getString(
                        cursor.getColumnIndexOrThrow("ruta_imagen")
                    ),
                    id_model_class = cursor.getInt(
                        cursor.getColumnIndexOrThrow("id_clase_modelo")
                    ),
                    description = cursor.getString(
                        cursor.getColumnIndexOrThrow("descripcion")
                    )
                )

                list_diagnose.add(diagnostico)

            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()

        return list_diagnose
    }

    fun getAllDiagnoseClass(): List<DiagnoseClass> {
        val db = dbHelper.readableDatabase
        val list = mutableListOf<DiagnoseClass>()
        val cursor = db.rawQuery("SELECT * FROM clase_diagnostico", null)
        if (cursor.moveToFirst()){
            do {
                val diagnoseClass = DiagnoseClass(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow("id_clase")),
                    idModelClass = cursor.getInt(cursor.getColumnIndexOrThrow("id_clase_modelo")),
                    name = cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
                    description = cursor.getString(cursor.getColumnIndexOrThrow("descripcion")),
                    pest_taxonomy = cursor.getStringOrNull(cursor.getColumnIndexOrThrow("pest_taxonomy")),
                    titulo_recomendacion_1 = cursor.getStringOrNull(cursor.getColumnIndexOrThrow("titulo_recomendacion_1")),
                    recomendacion_1 = cursor.getStringOrNull(cursor.getColumnIndexOrThrow("recomendacion_1")),
                    titulo_recomendacion_2 = cursor.getStringOrNull(cursor.getColumnIndexOrThrow("titulo_recomendacion_2")),
                    recomendacion_2 = cursor.getStringOrNull(cursor.getColumnIndexOrThrow("recomendacion_2")),
                    titulo_recomendacion_3 = cursor.getStringOrNull(cursor.getColumnIndexOrThrow("titulo_recomendacion_3")),
                    recomendacion_3 = cursor.getStringOrNull(cursor.getColumnIndexOrThrow("recomendacion_3"))
                )
                list.add(diagnoseClass)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return list
    }

    fun insertUser(email: String, password_hash : String, fisrtname: String? = null, father_lastname: String? = null, mother_lastname: String? = null): Boolean{
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("email", email)
            put("password_hash", password_hash)
            put("firstname", fisrtname)
            put("father_lastname", father_lastname)
            put("mother_lastname", mother_lastname)
        }

        return db.insert("users", null, values) != -1L
    }

    fun updateUserData(
        email: String,                 // se usa solo para identificar al usuario
        firstname: String? = null,
        fatherLastname: String? = null,
        motherLastname: String? = null
    ): Boolean {

        val db = dbHelper.writableDatabase
        val values = ContentValues()

        firstname?.let { values.put("firstname", it) }
        fatherLastname?.let { values.put("father_lastname", it) }
        motherLastname?.let { values.put("mother_lastname", it) }

        // si no hay nada que actualizar
        if (values.size() == 0) return false

        val rows = db.update(
            "users",
            values,
            "email = ? COLLATE NOCASE",
            arrayOf(email)
        )

        return rows > 0
    }

    fun updateUserPassword(
        email: String,
        newPasswordHash: String
    ): Boolean {

        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("password_hash", newPasswordHash)
        }

        val rows = db.update(
            "users",
            values,
            "email = ? COLLATE NOCASE",
            arrayOf(email)
        )

        return rows > 0
    }

    // La contraseña no se compara en SQL: el hash bcrypt lleva sal, se verifica con PasswordHasher
    fun getUser(email: String): User? {
        val db = dbHelper.readableDatabase
        db.rawQuery("SELECT * FROM users WHERE email = ? COLLATE NOCASE", arrayOf(email.trim())).use { cursor ->
            if (!cursor.moveToFirst()) return null
            return User(
                id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                email = cursor.getString(cursor.getColumnIndexOrThrow("email")),
                password_hash = cursor.getString(cursor.getColumnIndexOrThrow("password_hash")) ?: "",
                firstname = cursor.getString(cursor.getColumnIndexOrThrow("firstname")) ?: "",
                father_lastname = cursor.getString(cursor.getColumnIndexOrThrow("father_lastname")) ?: "",
                mother_lastname = cursor.getString(cursor.getColumnIndexOrThrow("mother_lastname")) ?: ""
            )
        }
    }

    fun getSintomasPorDiagnostico(id_diagnostico: Long): List<SintomaUI> {
        val list = mutableListOf<SintomaUI>()
        val db = dbHelper.readableDatabase

        // Unimos sintoma_detectado con clase_diagnostico basándonos en el id_clase
        val query = """
        SELECT c.*, s.probabilidad 
        FROM sintoma_detectado s
        INNER JOIN clase_diagnostico c ON s.id_clase = c.id_clase
        WHERE s.id_diagnostico = ?
        ORDER BY s.probabilidad DESC
    """.trimIndent()

        val cursor = db.rawQuery(query, arrayOf(id_diagnostico.toString()))

        if (cursor.moveToFirst()) {
            do {
                // Leer todos los campos (ajusta los índices según tu tabla real)
                val clase = DiagnoseClass(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow("id_clase")),
                    idModelClass = cursor.getInt(cursor.getColumnIndexOrThrow("id_clase_modelo")),
                    name = cursor.getString(cursor.getColumnIndexOrThrow("nombre")),
                    pest_taxonomy = cursor.getString(cursor.getColumnIndexOrThrow("pest_taxonomy")),
                    description = cursor.getString(cursor.getColumnIndexOrThrow("descripcion")),
                    titulo_recomendacion_1 = cursor.getString(cursor.getColumnIndexOrThrow("titulo_recomendacion_1")),
                    recomendacion_1 = cursor.getString(cursor.getColumnIndexOrThrow("recomendacion_1")),
                    titulo_recomendacion_2 = cursor.getString(cursor.getColumnIndexOrThrow("titulo_recomendacion_2")),
                    recomendacion_2 = cursor.getString(cursor.getColumnIndexOrThrow("recomendacion_2")),
                    titulo_recomendacion_3 = cursor.getString(cursor.getColumnIndexOrThrow("titulo_recomendacion_3")),
                    recomendacion_3 = cursor.getString(cursor.getColumnIndexOrThrow("recomendacion_3"))
                )

                val probabilidad = cursor.getFloat(cursor.getColumnIndexOrThrow("probabilidad"))

                list.add(SintomaUI(clase, probabilidad))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return list
    }

    fun getPendingDiagnosesForSync(userId: Long): List<LocalDiagnosisSync> {

        val db = dbHelper.readableDatabase
        val result = mutableListOf<LocalDiagnosisSync>()

        val query = """
        SELECT
            d.id_diagnostico,
            d.client_uuid AS diagnosis_uuid,
            d.created_date,
            d.server_id,
            d.sync_status,
            i.client_uuid AS image_uuid,
            i.captured_at,
            i.optimized_file_path,
            i.latitude,
            i.longitude,
            i.server_image_id,
            i.optimized_sync_status
        FROM diagnostico d
        INNER JOIN imagen i
            ON d.id_imagen = i.id_imagen
        WHERE d.id_user = ?
          AND (
                d.sync_status IN ('LOCAL', 'ERROR')
                OR i.optimized_sync_status IN ('PENDING', 'ERROR')
          )
        ORDER BY d.created_date ASC
    """.trimIndent()

        db.rawQuery(query, arrayOf(userId.toString())).use { cursor ->

            while (cursor.moveToNext()) {

                val diagnosisId = cursor.getLong(
                    cursor.getColumnIndexOrThrow("id_diagnostico")
                )

                val symptoms = getSintomasPorDiagnostico(diagnosisId).map {
                    DetectedConditionSyncItem(
                        id_model_class = it.clase.idModelClass,
                        probability = it.probabilidad.toDouble()
                    )
                }

                result.add(
                    LocalDiagnosisSync(
                        diagnosisId = diagnosisId,
                        diagnosisUuid = cursor.getString(
                            cursor.getColumnIndexOrThrow("diagnosis_uuid")
                        ),
                        imageUuid = cursor.getString(
                            cursor.getColumnIndexOrThrow("image_uuid")
                        ),
                        createdDate = cursor.getLong(
                            cursor.getColumnIndexOrThrow("created_date")
                        ),
                        capturedAt = cursor.getLong(
                            cursor.getColumnIndexOrThrow("captured_at")
                        ),
                        optimizedImagePath = cursor.getString(
                            cursor.getColumnIndexOrThrow("optimized_file_path")
                        ),
                        latitude = cursor.getDoubleOrNull(
                            cursor.getColumnIndexOrThrow("latitude")
                        ),
                        longitude = cursor.getDoubleOrNull(
                            cursor.getColumnIndexOrThrow("longitude")
                        ),
                        serverDiagnosisId = cursor.getLongOrNull(
                            cursor.getColumnIndexOrThrow("server_id")
                        ),
                        serverImageId = cursor.getLongOrNull(
                            cursor.getColumnIndexOrThrow("server_image_id")
                        ),
                        imageSyncStatus = cursor.getString(
                            cursor.getColumnIndexOrThrow("optimized_sync_status")
                        ),
                        diagnosisSyncStatus = cursor.getString(
                            cursor.getColumnIndexOrThrow("sync_status")
                        ),
                        sideLeaf = cursor.getString(
                            cursor.getColumnIndexOrThrow("side_leaf")
                        ),
                        symptoms = symptoms
                    )
                )
            }
        }

        return result
    }

    fun updateDiagnosisSyncStatus(
        diagnosisId: Long,
        status: String
    ) {
        val db = dbHelper.writableDatabase

        val values = ContentValues().apply {
            put("sync_status", status)
        }

        db.update(
            "diagnostico",
            values,
            "id_diagnostico = ?",
            arrayOf(diagnosisId.toString())
        )

        db.close()
    }

    fun updateImageSyncStatus(
        imageUuid: String,
        status: String,
        serverImageId: Long? = null
    ) {
        val values = ContentValues().apply {
            put("optimized_sync_status", status)

            serverImageId?.let {
                put("server_image_id", it)
            }
        }

        dbHelper.writableDatabase.update(
            "imagen",
            values,
            "client_uuid = ?",
            arrayOf(imageUuid)
        )
    }

    fun updateDiagnosisServerId(
        diagnosisId: Long,
        serverId: Long
    ) {
        val values = ContentValues().apply {
            put("server_id", serverId)
            put("sync_status", "LOCAL")
        }

        dbHelper.writableDatabase.update(
            "diagnostico",
            values,
            "id_diagnostico = ?",
            arrayOf(diagnosisId.toString())
        )
    }

    fun getDiagnosisSyncStatus(id: Long): String? {
        val db = dbHelper.readableDatabase

        db.rawQuery(
            "SELECT sync_status FROM diagnostico WHERE id_diagnostico = ?",
            arrayOf(id.toString())
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    }

    fun getImageSyncStatus(uuid: String): String? {
        val db = dbHelper.readableDatabase

        db.rawQuery(
            "SELECT optimized_sync_status FROM imagen WHERE client_uuid = ?",
            arrayOf(uuid)
        ).use { cursor ->
            return if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    }

    fun getServerDiagnosisId(diagnosisId: Long): Long? {
        val db = dbHelper.readableDatabase

        val cursor = db.rawQuery(
            """
        SELECT server_id
        FROM diagnostico
        WHERE id_diagnostico = ?
        """.trimIndent(),
            arrayOf(diagnosisId.toString())
        )

        return cursor.use {
            if (it.moveToFirst() && !it.isNull(0)) {
                it.getLong(0)
            } else {
                null
            }
        }
    }
}