package com.example.todoapp.data.model

import com.google.gson.annotations.SerializedName

// MODELO DTO PARA PETICIÓN DE REGISTRO DE USUARIO (POST /users)
// Objeto que Retrofit y Gson serializan automáticamente a formato JSON para enviarlo en el cuerpo de la petición POST /users.
data class RegistroRequest(
    @SerializedName("name") val nombre: String,
    @SerializedName("email") val correo: String,
    @SerializedName("password") val password: String,
    @SerializedName("photoUrl") val photoUrl: String = "https://example.com/foto.jpg" // Requerido por el servidor Prisma
)
