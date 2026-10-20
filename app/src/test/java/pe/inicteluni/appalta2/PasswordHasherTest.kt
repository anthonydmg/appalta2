package pe.inicteluni.appalta2

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import pe.inicteluni.appalta2.data.normalizeEmail
import pe.inicteluni.appalta2.utils.PasswordHasher

class PasswordHasherTest {

    @Test
    fun `bcrypt verifica la contraseña correcta y rechaza otra`() {
        val hash = PasswordHasher.hash("Clave#2026")
        assertTrue(hash.startsWith("\$2"))
        assertTrue(PasswordHasher.verify("Clave#2026", hash))
        assertFalse(PasswordHasher.verify("clave#2026", hash))
        assertFalse(PasswordHasher.needsRehash(hash))
    }

    @Test
    fun `cada hash lleva sal distinta`() {
        assertNotEquals(PasswordHasher.hash("Clave#2026"), PasswordHasher.hash("Clave#2026"))
    }

    @Test
    fun `hash SHA-256 de versiones anteriores se acepta y pide migracion`() {
        // SHA-256 de "Clave#2026", como lo guardaba HashUtils.hashPassword
        val legacy = java.security.MessageDigest.getInstance("SHA-256")
            .digest("Clave#2026".toByteArray()).joinToString("") { "%02x".format(it) }
        assertTrue(PasswordHasher.verify("Clave#2026", legacy))
        assertFalse(PasswordHasher.verify("Otra#2026", legacy))
        assertTrue(PasswordHasher.needsRehash(legacy))
    }

    @Test
    fun `hash invalidado o vacio nunca coincide`() {
        assertFalse(PasswordHasher.verify("Inictel123.", "!"))
        assertFalse(PasswordHasher.verify("", ""))
        assertFalse(PasswordHasher.verify("x", null))
    }

    @Test
    fun `el correo se normaliza como en el backend`() {
        assertEquals("juan@mail.com", normalizeEmail("  Juan@Mail.COM "))
    }
}
