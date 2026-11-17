package pe.inicteluni.appalta2.data.models

enum class SyncStatus {
    LOCAL_PENDING,
    SYNCING,
    SYNCED,
    ERROR
}
data class Diagnostico(
    val id: Int,
    val title: String,
    val creation_date: Long,
    val image_path: String,
    val id_model_class: Int,
    val description: String,
    var seleccionado: Boolean = false,
    val sync_status: SyncStatus = SyncStatus.LOCAL_PENDING,
    val syncMessage: String? = null
)