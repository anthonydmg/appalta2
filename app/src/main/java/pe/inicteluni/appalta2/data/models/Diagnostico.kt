package pe.inicteluni.appalta2.data.models

data class Diagnostico(
    val id: Int,
    val title: String,
    val creation_date: Long,
    val image_path: String,
    val id_model_class: Int,
    val description: String,
    var seleccionado: Boolean = false
)