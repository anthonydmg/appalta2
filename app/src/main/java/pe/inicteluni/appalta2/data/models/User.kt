package pe.inicteluni.appalta2.data.models

data class User(
    val id: Int,
    val email: String,
    val password_hash: String,
    val first_name: String,
    val father_lastname: String,
    val mother_lastname: String
)