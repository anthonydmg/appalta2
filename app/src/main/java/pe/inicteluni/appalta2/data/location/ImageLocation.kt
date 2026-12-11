package pe.inicteluni.appalta2.data.location

data class ImageLocation(
    val latitude: Double,
    val longitude: Double,
    val accuracy: Float? = null,
    val source: String,
    val capturedAt: Long? = null
)
