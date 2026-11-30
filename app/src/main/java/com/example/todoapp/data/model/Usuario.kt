package com.example.todoapp.data.model

import com.google.gson.annotations.SerializedName

// Modelo que representa la información de un usuario devuelto por la API REST del profesor.
// Contiene: id (UUID String), name, email y photoUrl opcional.
data class Usuario(
    @SerializedName("id") val id: String,
    @SerializedName("name") val nombre: String,
    @SerializedName("email") val correo: String,
    @SerializedName("photoUrl") val photoUrl: String? = null
)
