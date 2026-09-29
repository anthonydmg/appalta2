package pe.inicteluni.appalta2.network

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Streaming

// API del asistente IA: módulo app/assistant del backend (rutas /api/v1/chat/...)

data class ChatRequest(
    val question: String,
    val session_id: String
)

interface AgriSenseApi {
    // Respuesta en streaming (Server-Sent Events): eventos tool, delta, reset, done y error
    @Streaming
    @POST("v1/chat/{station_code}/stream")
    suspend fun chatStream(
        @Header("Authorization") authorization: String,
        @Path("station_code") stationCode: String,
        @Body request: ChatRequest
    ): Response<ResponseBody>
}
