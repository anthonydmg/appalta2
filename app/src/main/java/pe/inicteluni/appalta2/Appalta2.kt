package pe.inicteluni.appalta2


import android.app.Application
import org.maplibre.android.MapLibre

class Appalta2 : Application() {
    override fun onCreate() {
        super.onCreate()
        // Aquí se inicializa MapLibre una sola vez globalmente
        MapLibre.getInstance(this)
    }
}