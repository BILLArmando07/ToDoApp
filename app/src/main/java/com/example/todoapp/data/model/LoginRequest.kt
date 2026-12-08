package com.example.todoapp.data.model

import com.google.gson.annotations.SerializedName

// MODELO DTO SECUNDARIO PARA INICIO DE SESIÓN EN RED
// Nota: La API REST actual del profesor no requiere inicio de sesión con JWT por HTTP,
// por lo que el inicio de sesión se procesa localmente contra Room en UserRepository.kt.
data class LoginRequest(
    @SerializedName("correo") val correo: String,
    @SerializedName("password") val password: String
)
