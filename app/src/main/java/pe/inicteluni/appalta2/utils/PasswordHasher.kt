package pe.inicteluni.appalta2.utils

import at.favre.lib.crypto.bcrypt.BCrypt
import java.security.MessageDigest

/**
 * Hash de la contraseña guardada en el teléfono para el login sin conexión.
 *
 * Usa bcrypt (con sal y costo ajustable). Las cuentas guardadas por versiones anteriores
 * tienen SHA-256 sin sal: se siguen aceptando y [needsRehash] indica que hay que
 * reemplazarlas por bcrypt en cuanto el usuario ingrese con su contraseña.
 *
 * bcrypt es costoso a propósito (~100–300 ms): llamar fuera del hilo principal.
 */
object PasswordHasher {
    private const val COST = 10
    private val LEGACY_SHA256 = Regex("^[0-9a-f]{64}$")

    fun hash(password: String): String =
        BCrypt.withDefaults().hashToString(COST, password.toCharArray())

    fun verify(password: String, storedHash: String?): Boolean = when {
        storedHash.isNullOrEmpty() -> false
        isBcrypt(storedHash) -> BCrypt.verifyer().verify(password.toCharArray(), storedHash).verified
        LEGACY_SHA256.matches(storedHash) -> MessageDigest.isEqual(
            legacySha256(password).toByteArray(), storedHash.toByteArray()
        )
        else -> false  // p. ej. "!" (contraseña invalidada)
    }

    fun needsRehash(storedHash: String?): Boolean = storedHash == null || !isBcrypt(storedHash)

    private fun isBcrypt(hash: String) = hash.startsWith("\$2")

    private fun legacySha256(password: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(password.toByteArray())
            .joinToString("") { "%02x".format(it) }
}
