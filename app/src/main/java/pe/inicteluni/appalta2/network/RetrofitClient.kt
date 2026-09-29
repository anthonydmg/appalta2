package pe.inicteluni.appalta2.network

import pe.inicteluni.appalta2.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

object RetrofitClient {
    // Se define en app/build.gradle.kts: debug -> backend local, release -> producción
    private val BASE_URL = BuildConfig.BASE_URL

    fun provideRetrofit(): Retrofit {
        val client = OkHttpClient.Builder()
            .callTimeout(30, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    fun provideApiService(): ApiService = provideRetrofit().create(ApiService::class.java)

    // Asistente IA (módulo del mismo backend, /v1/chat): el modelo corre en CPU y
    // puede tardar en responder, por eso no hay límite total de llamada (el stream
    // se mantiene abierto) y la espera entre eventos es amplia.
    fun provideAgriSenseApi(): AgriSenseApi {
        val client = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(180, TimeUnit.SECONDS)
            .callTimeout(0, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AgriSenseApi::class.java)
    }
}

