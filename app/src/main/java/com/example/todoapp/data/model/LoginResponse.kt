package com.example.todoapp.data.model

import com.google.gson.annotations.SerializedName

// Respuesta que el servidor devuelve cuando la autenticación es correcta o falla.
// Contiene el token JWT para autorizar futuras peticiones de la API REST.
data class LoginResponse(
    @SerializedName("token") val token: String? = null,
    @SerializedName("usuario") val usuario: Usuario? = null,
    @SerializedName("mensaje") val mensaje: String? = null
)
