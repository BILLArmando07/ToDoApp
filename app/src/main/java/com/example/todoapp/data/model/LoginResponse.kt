package com.example.todoapp.data.model

import com.google.gson.annotations.SerializedName

// MODELO DTO SECUNDARIO PARA RESPUESTA DE AUTENTICACIÓN
// Nota: La API REST actual del profesor no requiere autenticación por Bearer Token en los headers.
data class LoginResponse(
    @SerializedName("token") val token: String? = null,
    @SerializedName("usuario") val usuario: Usuario? = null,
    @SerializedName("mensaje") val mensaje: String? = null
)
