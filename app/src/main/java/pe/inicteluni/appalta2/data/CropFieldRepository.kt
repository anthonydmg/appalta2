package pe.inicteluni.appalta2.data


import pe.inicteluni.appalta2.data.models.CropFieldOverview
import pe.inicteluni.appalta2.network.CropFieldsApiService

class CropFieldRepository(
    private val api: CropFieldsApiService
) {

    suspend fun getCropFieldsOverview(): Result<List<CropFieldOverview>> {
        return try {
            val response = api.getCropFieldsOverview()

            if (response.isSuccessful) {
                Result.success(response.body() ?: emptyList())
            } else {
                Result.failure(
                    Exception("Error ${response.code()}: ${response.message()}")
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}