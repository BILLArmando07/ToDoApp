package com.example.todoapp.data.model

import com.google.gson.annotations.SerializedName

// MODELO DTO EXCLUSIVO PARA CREACIÓN DE TAREAS (POST /tasks)
// Contiene únicamente los campos requeridos por el backend Node.js/Prisma en el cuerpo JSON de la petición POST /tasks.
data class TareaRequest(
    @SerializedName("title") val titulo: String,
    @SerializedName("description") val descripcion: String? = null,
    @SerializedName("userId") val userId: String,
    @SerializedName("completed") val completada: Boolean = false
)
