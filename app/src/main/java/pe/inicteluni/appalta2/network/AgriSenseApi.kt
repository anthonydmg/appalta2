package pe.inicteluni.appalta2.network

import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Streaming

// API del asistente IA: módulo app/assistant del backend (rutas /api/v1/chat/...)

data class ChatRequest(
    val question: String,
    val session_id: String,
    val action_id: String? = null,
    val sync_status: String? = null,
    val synced_records: Int = 0
)

// Consultas rápidas ("/ahora", "/temp-suelo ayer"…): la lista la define el backend por estación
data class QuickCommand(
    val command: String,      // "/temp-aire"
    val usage: String,        // "/temp-aire [periodo]"
    val description: String,
    val example: String,      // "/temp-aire ayer"
    val insert: String        // texto que se copia al campo al tocar el comando
)

data class QuickCommandGroup(
    val title: String,
    val commands: List<QuickCommand>
)

data class QuickCommandsResponse(
    val groups: List<QuickCommandGroup>,
    val periods: String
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

    @Streaming
    @POST("v1/chatbot/stream")
    suspend fun chatbotStream(
        @Header("Authorization") authorization: String,
        @Body request: ChatRequest
    ): Response<ResponseBody>

    @GET("v1/chat/{station_code}/commands")
    suspend fun commands(
        @Header("Authorization") authorization: String,
        @Path("station_code") stationCode: String
    ): Response<QuickCommandsResponse>
}
