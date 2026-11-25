package pe.inicteluni.appalta2.network

import okhttp3.OkHttpClient
import pe.inicteluni.appalta2.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Clientes HTTP únicos para toda la app: comparten el pool de conexiones y los hilos
 * de OkHttp en lugar de crear uno nuevo cada vez que se recrea la Activity.
 */
object RetrofitClient {
    // API_BASE_URL de .env (debug) o .env.production (release); plantilla: .env.example
    private val BASE_URL = BuildConfig.API_BASE_URL

    private val baseClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .callTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    val apiService: ApiService by lazy { build(baseClient).create(ApiService::class.java) }

    // Asistente IA (módulo del mismo backend, /v1/chat): el modelo corre en CPU y
    // puede tardar en responder, por eso no hay límite total de llamada (el stream
    // se mantiene abierto) y la espera entre eventos es amplia.
    val agriSenseApi: AgriSenseApi by lazy {
        val client = baseClient.newBuilder()  // comparte el pool de conexiones
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(180, TimeUnit.SECONDS)
            .callTimeout(0, TimeUnit.SECONDS)
            .build()
        build(client).create(AgriSenseApi::class.java)
    }

    val agroclimaticStreamApi: AgroclimaticStreamApi by lazy {
        val client = baseClient.newBuilder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(300, TimeUnit.SECONDS)
            .callTimeout(0, TimeUnit.SECONDS)
            .build()

        build(client).create(AgroclimaticStreamApi::class.java)
    }

    val mapsApi: MapsApiService by lazy {
        build(baseClient).create(MapsApiService::class.java)
    }

    val cropFieldsApi: CropFieldsApiService by lazy {
        build(baseClient).create(CropFieldsApiService::class.java)
    }

    private fun build(client: OkHttpClient): Retrofit =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
}
