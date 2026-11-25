package pe.inicteluni.appalta2.network

import pe.inicteluni.appalta2.data.models.CropFieldOverview
import retrofit2.Response
import retrofit2.http.GET

interface CropFieldsApiService {

    @GET("v1/crop-fields/overview")
    suspend fun getCropFieldsOverview(): Response<List<CropFieldOverview>>
}