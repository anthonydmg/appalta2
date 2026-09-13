package pe.inicteluni.appalta2.data.models


data class DiagnoseClass(
    val id: Long,
    val idModelClass: Int,
    val name: String,
    val pest_taxonomy: String?,
    val description: String,
    val titulo_recomendacion_1: String?,
    val recomendacion_1:  String?,
    val titulo_recomendacion_2: String?,
    val recomendacion_2:  String?,
    val titulo_recomendacion_3: String?,
    val recomendacion_3:  String?
)