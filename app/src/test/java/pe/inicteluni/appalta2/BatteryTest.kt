package pe.inicteluni.appalta2

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import pe.inicteluni.appalta2.network.StationResponse
import pe.inicteluni.appalta2.network.batteryPercent
import pe.inicteluni.appalta2.ui.screens.BatteryLowAmber
import pe.inicteluni.appalta2.ui.screens.OfflineRed
import pe.inicteluni.appalta2.ui.screens.PrimaryGreen
import pe.inicteluni.appalta2.ui.screens.TextGray
import pe.inicteluni.appalta2.ui.screens.batteryColor

class BatteryTest {

    private fun station(battery: Double?) = StationResponse(
        station_code = "EST001", name = "Estación", measurement_timestamp = null, online = true,
        latitude = null, longitude = null, battery_level = battery, measurements = emptyList()
    )

    @Test
    fun `porcentaje redondeado y acotado a 0-100`() {
        assertEquals(87, station(87.4).batteryPercent())
        assertEquals(88, station(87.5).batteryPercent())
        assertEquals(100, station(101.0).batteryPercent())
        assertEquals(0, station(-3.0).batteryPercent())
    }

    @Test
    fun `sin dato de bateria`() {
        assertNull(station(null).batteryPercent())
    }

    @Test
    fun `color segun el nivel`() {
        assertEquals(TextGray, batteryColor(null))
        assertEquals(OfflineRed, batteryColor(20))
        assertEquals(BatteryLowAmber, batteryColor(50))
        assertEquals(PrimaryGreen, batteryColor(51))
    }
}
