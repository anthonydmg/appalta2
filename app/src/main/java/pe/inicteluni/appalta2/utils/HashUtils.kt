package pe.inicteluni.appalta2.utils

import java.security.MessageDigest
// Hash simple SHA-256 -> en producción usar bcrypt/argon2
fun hashPassword(password: String): String{
    val md = MessageDigest.getInstance("SHA-256")
    val digest = md.digest(password.toByteArray())
    return digest.fold("") {str, it -> str + "%02x".format(it) }
}