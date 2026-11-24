package pe.inicteluni.appalta2.network


import okhttp3.ResponseBody
import pe.inicteluni.appalta2.data.models.NdviSummaryResponse
import pe.inicteluni.appalta2.data.models.TileJsonResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface MapsApiService {

    @GET("v1/maps/flights/{flightId}/rgb/tilejson")
    suspend fun getRgbTileJson(
        @Path("flightId") flightId: String
    ): Response<TileJsonResponse>

    @GET("v1/maps/flights/{flightId}/trees/ndvi")
    suspend fun getTreesNdvi(
        @Path("flightId") flightId: String
    ): Response<ResponseBody>

    @GET("v1/maps/flights/{flightId}/trees/ndvi/summary")
    suspend fun getTreesNdviSummary(
        @Path("flightId") flightId: String
    ): Response<NdviSummaryResponse>
}