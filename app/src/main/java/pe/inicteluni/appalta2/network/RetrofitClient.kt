package pe.inicteluni.appalta2.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

object RetrofitClient {
    private const val BASE_URL = "https://proyectos-didt.inictel-uni.edu.pe/api/palta/" //"https://appalta2-backend.onrender.com/" // Cambia por tu IP de desarrollo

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
}

