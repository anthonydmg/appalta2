package pe.inicteluni.appalta2

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import pe.inicteluni.appalta2.data.apiErrorMessage

class ApiErrorMessageTest {

    @Test
    fun duplicateDniShowsBackendMessage() {
        assertEquals(
            "El número de DNI ya está registrado",
            apiErrorMessage("""{"detail":"El número de DNI ya está registrado"}""")
        )
    }

    @Test
    fun validationErrorShowsFirstMessageWithoutPrefix() {
        val body = """{"detail":[{"type":"value_error","loc":["body","cellphone"],
            "msg":"Value error, El número de celular debe tener exactamente 9 dígitos"}]}"""
        assertEquals("El número de celular debe tener exactamente 9 dígitos", apiErrorMessage(body))
    }

    @Test
    fun unknownBodiesReturnNull() {
        assertNull(apiErrorMessage(null))
        assertNull(apiErrorMessage(""))
        assertNull(apiErrorMessage("<html>Bad gateway</html>"))
        assertNull(apiErrorMessage("""{"error":"x"}"""))
    }
}
