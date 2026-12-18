package pe.inicteluni.appalta2.data.models

data class CropFieldLocal(
    val id: Long,
    val fieldCode: String,
    val name: String,
    val department: String,
    val province: String,
    val district: String,
    val cropCommonName: String,
    val cropScientificName: String,
    val cropVariety: String,
    val createdAt: String,
    val updatedAt: String,
    val syncedAt: Long
)