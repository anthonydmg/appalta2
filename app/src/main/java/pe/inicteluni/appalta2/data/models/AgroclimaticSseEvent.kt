package pe.inicteluni.appalta2.data.models

import com.google.gson.JsonObject

data class AgroclimaticSseEvent(
    val event: String,
    val data: JsonObject
)