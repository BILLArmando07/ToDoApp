package com.example.todoapp.data.model

import com.google.gson.annotations.SerializedName

// Objeto JSON enviado en la petición POST /users para registrar un usuario.
// Contiene: name, email, password y photoUrl requerido por el servidor Node.js/Prisma.
data class RegistroRequest(
    @SerializedName("name") val nombre: String,
    @SerializedName("email") val correo: String,
    @SerializedName("password") val password: String,
    @SerializedName("photoUrl") val photoUrl: String = "https://example.com/foto.jpg"
)
