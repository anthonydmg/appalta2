package pe.inicteluni.appalta2.data.models

import com.google.gson.annotations.SerializedName

data class TileJsonResponse(

    @SerializedName("tilejson")
    val tileJson: String? = null,

    @SerializedName("name")
    val name: String? = null,

    @SerializedName("version")
    val version: String? = null,

    @SerializedName("scheme")
    val scheme: String? = null,

    @SerializedName("tiles")
    val tiles: List<String> = emptyList(),

    @SerializedName("minzoom")
    val minZoom: Int? = null,

    @SerializedName("maxzoom")
    val maxZoom: Int? = null,

    @SerializedName("bounds")
    val bounds: List<Double>? = null,

    @SerializedName("center")
    val center: List<Double>? = null,

    @SerializedName("attribution")
    val attribution: String? = null,

)