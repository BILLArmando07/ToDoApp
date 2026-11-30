package com.example.todoapp.data.model

import com.google.gson.annotations.SerializedName

// Objeto JSON enviado exclusivamente en la petición POST /tasks para crear una tarea.
// Contiene únicamente: title, description, userId y completed.
data class TareaRequest(
    @SerializedName("title") val titulo: String,
    @SerializedName("description") val descripcion: String? = null,
    @SerializedName("userId") val userId: String,
    @SerializedName("completed") val completada: Boolean = false
)
