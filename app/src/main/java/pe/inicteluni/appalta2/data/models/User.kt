package pe.inicteluni.appalta2.data.models

data class User(
    val id: Long,
    val email: String,
    val password_hash: String,
    val firstname: String,
    val father_lastname: String,
    val mother_lastname: String,
    val is_verified: Boolean = false
)