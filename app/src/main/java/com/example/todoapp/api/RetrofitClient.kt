package com.example.todoapp.api

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Objeto Singleton que configura e inicializa el cliente Retrofit para toda la aplicación.
object RetrofitClient {

    // BASE_URL: Constante centralizada con la dirección del servidor de la API REST real Node.js/Prisma.
    // Apunta a la IP de la laptop donde se ejecuta el servidor en el puerto 3000.
    const val BASE_URL = "http://192.168.1.101:3000/"

    // Interceptor de OkHttp que imprime en la ventana Logcat de Android Studio todos los encabezados y cuerpos
    // de las peticiones HTTP que envía la app y las respuestas que devuelve el servidor.
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    // Cliente OkHttp personalizado que incluye el interceptor de logs para inspeccionar las peticiones en tiempo real.
    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    // Instancia principal de Retrofit configurada con la BASE_URL, el convertidor Gson para transformar JSONs a objetos Kotlin,
    // y el cliente OkHttp con logs.
    val instance: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
