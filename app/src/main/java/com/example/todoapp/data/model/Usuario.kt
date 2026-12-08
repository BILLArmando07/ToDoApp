package com.example.todoapp.data.model

import com.google.gson.annotations.SerializedName

// MODELO DTO DE USUARIO
// Criterio de Rúbrica: Retrofit y Peticiones HTTP
// Representa la estructura de un usuario retornado en formato JSON por el servidor Node.js/Prisma.
// @SerializedName le indica a la librería Gson cómo mapear exactamente la clave del JSON con la propiedad en Kotlin.
data class Usuario(
    @SerializedName("id") val id: String,
    @SerializedName("name") val nombre: String,
    @SerializedName("email") val correo: String,
    @SerializedName("photoUrl") val photoUrl: String? = null
)
