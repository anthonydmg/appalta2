package pe.inicteluni.appalta2.data


import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import pe.inicteluni.appalta2.data.db.DatabaseManager
import pe.inicteluni.appalta2.data.models.CropFieldLocal
import pe.inicteluni.appalta2.data.models.CropFieldOverview
import pe.inicteluni.appalta2.network.CropFieldsApiService
import kotlin.coroutines.cancellation.CancellationException

class CropFieldRepository(
    private val api: CropFieldsApiService,
    private val databaseManager: DatabaseManager
) {

    /**
     * Obtiene las parcelas almacenadas localmente.
     */
    fun getCachedCropFields(): List<CropFieldOverview> {
        return databaseManager.getAllCropFields().map { local ->
            CropFieldOverview(
                id = local.id,
                fieldCode = local.fieldCode,
                name = local.name,
                department = local.department,
                province = local.province,
                district = local.district,
                latestFieldMapping = null
            )
        }
    }

    /**
     * Consulta el servidor y actualiza el caché SQLite.
     */
    suspend fun syncCropFields(): Result<List<CropFieldOverview>> =
        withContext(Dispatchers.IO) {
            try {
                val response = api.getCropFieldsOverview()

                if (!response.isSuccessful) {
                    return@withContext Result.failure(
                        Exception("Error ${response.code()}: ${response.message()}")
                    )
                }

                val cropFields = response.body() ?: emptyList()

                val localCropFields = cropFields.map { field ->
                    CropFieldLocal(
                        id = field.id,
                        fieldCode = field.fieldCode,
                        name = field.name,
                        department = field.department.orEmpty(),
                        province = field.province.orEmpty(),
                        district = field.district.orEmpty(),
                        cropCommonName = "Palto",
                        cropScientificName = "Persea americana",
                        cropVariety = "Hass",
                        createdAt = "",
                        updatedAt = "",
                        syncedAt = System.currentTimeMillis()
                    )
                }

                val saved = databaseManager.upsertCropFields(localCropFields)

                if (!saved) {
                    return@withContext Result.failure(
                        Exception("No se pudieron guardar las parcelas en SQLite.")
                    )
                }

                Result.success(cropFields)

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
}