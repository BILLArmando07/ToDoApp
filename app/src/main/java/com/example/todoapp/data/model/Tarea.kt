package com.example.todoapp.data.model

import com.google.gson.annotations.SerializedName

// Modelo que representa la tarea devuelta por el servidor Prisma.
// Contiene: id (UUID), title, description, completed, userId, groupId y assigneeIds.
data class Tarea(
    @SerializedName("id") val id: String = "",
    @SerializedName("title") val titulo: String,
    @SerializedName("description") val descripcion: String? = null,
    @SerializedName("completed") val completada: Boolean = false,
    @SerializedName("userId") val userId: String = "",
    @SerializedName("groupId") val groupId: String? = null,
    @SerializedName("assigneeIds") val assigneeIds: List<String> = emptyList()
)
