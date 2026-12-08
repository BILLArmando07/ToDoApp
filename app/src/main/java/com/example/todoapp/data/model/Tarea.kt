package com.example.todoapp.data.model

import com.google.gson.annotations.SerializedName

// MODELO DTO DE TAREA (RESPUESTA Y CONSULTA DE LA API REST)
// Representa el JSON completo que retorna la API REST al consultar o modificar tareas (/tasks).
data class Tarea(
    @SerializedName("id") val id: String = "",
    @SerializedName("title") val titulo: String,
    @SerializedName("description") val descripcion: String? = null,
    @SerializedName("completed") val completada: Boolean = false,
    @SerializedName("userId") val userId: String = "",
    @SerializedName("groupId") val groupId: String? = null,
    @SerializedName("assigneeIds") val assigneeIds: List<String> = emptyList()
)
