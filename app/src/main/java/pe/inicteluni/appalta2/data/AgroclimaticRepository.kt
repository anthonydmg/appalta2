package pe.inicteluni.appalta2.data


import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import okhttp3.ResponseBody
import pe.inicteluni.appalta2.data.models.AgroclimaticSseEvent
import pe.inicteluni.appalta2.data.models.VisionDiagnosisRequest
import pe.inicteluni.appalta2.network.RetrofitClient
import java.io.IOException

class AgroclimaticRepository {

    private val api = RetrofitClient.agroclimaticStreamApi

    fun generateReport(
        request: VisionDiagnosisRequest
    ): Flow<AgroclimaticSseEvent> = flow {

        val response = api.generateReportStream(request)

        if (!response.isSuccessful) {
            val errorMessage = response.errorBody()?.string()
                ?: "Error HTTP ${response.code()}"

            throw IOException(errorMessage)
        }

        val body: ResponseBody = response.body()
            ?: throw IOException("El servidor devolvió una respuesta vacía")

        body.use { responseBody ->

            val source = responseBody.source()

            var currentEvent = "message"
            val dataLines = mutableListOf<String>()

            while (true) {

                val line = source.readUtf8Line() ?: break

                when {
                    line.isEmpty() -> {
                        // Fin de un evento SSE.
                        if (dataLines.isNotEmpty()) {

                            val jsonText = dataLines.joinToString("\n")

                            val jsonData = try {
                                JsonParser.parseString(jsonText).asJsonObject
                            } catch (e: Exception) {
                                throw IOException(
                                    "No se pudo interpretar el evento SSE: $jsonText",
                                    e
                                )
                            }

                            emit(
                                AgroclimaticSseEvent(
                                    event = currentEvent,
                                    data = jsonData
                                )
                            )
                        }

                        currentEvent = "message"
                        dataLines.clear()
                    }

                    line.startsWith(":") -> {
                        // Comentario SSE: se ignora.
                    }

                    line.startsWith("event:") -> {
                        currentEvent = line
                            .removePrefix("event:")
                            .trim()
                    }

                    line.startsWith("data:") -> {
                        dataLines.add(
                            line.removePrefix("data:").trimStart()
                        )
                    }
                }
            }

            // Procesar un posible último evento sin salto de línea final.
            if (dataLines.isNotEmpty()) {

                val jsonText = dataLines.joinToString("\n")

                val jsonData = try {
                    JsonParser.parseString(jsonText).asJsonObject
                } catch (e: Exception) {
                    throw IOException(
                        "No se pudo interpretar el último evento SSE",
                        e
                    )
                }

                emit(
                    AgroclimaticSseEvent(
                        event = currentEvent,
                        data = jsonData
                    )
                )
            }
        }
    }.flowOn(Dispatchers.IO)
}
