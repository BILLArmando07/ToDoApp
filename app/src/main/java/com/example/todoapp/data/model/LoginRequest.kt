package com.example.todoapp.data.model

import com.google.gson.annotations.SerializedName

// Objeto que se convierte a JSON para enviarse en la petición POST de inicio de sesión.
data class LoginRequest(
    @SerializedName("correo") val correo: String,
    @SerializedName("password") val password: String
)
