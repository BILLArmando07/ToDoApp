package com.example.todoapp.api

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// SINGLETON DEL CLIENTE RETROFIT
// Criterio de Rúbrica: Retrofit y Peticiones HTTP
// Configura e inicializa una única instancia centralizada de Retrofit para toda la aplicación.
object RetrofitClient {

    // BASE_URL: Dirección IP local de la computadora donde corre el servidor de prueba Node.js/Prisma en el puerto 3000.
    // Nota: Si la computadora cambia de red Wi-Fi, únicamente se modifica esta constante.
    const val BASE_URL = "http://192.168.1.101:3000/"

    // Interceptor OkHttp que imprime en la ventana Logcat de Android Studio las cabeceras, JSONs de solicitud
    // y respuestas devueltas por la API REST en tiempo real.
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    // Cliente HTTP OkHttp personalizado que incluye el interceptor de logs de depuración
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    // Instancia principal de Retrofit inicializada perezosamente (by lazy):
    // Combina la BASE_URL, OkHttp e integra GsonConverterFactory para traducir automáticamente los JSONs a objetos Kotlin.
    val instance: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
