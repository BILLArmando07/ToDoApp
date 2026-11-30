package com.example.todoapp.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

// ForeignKey: cada tarea pertenece a un usuario (UUID String). Si se borra el usuario,
// sus tareas se borran solas (CASCADE).
@Entity(
    tableName = "tareas",
    foreignKeys = [ForeignKey(
        entity = UserEntity::class,
        parentColumns = ["id"],
        childColumns = ["usuarioId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("usuarioId")]
)
data class TareaEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val usuarioId: String = "",
    val titulo: String = "",
    val prioridad: String = "Media",
    val categoria: String = "Escuela",
    val estado: String = "Pendiente" // Pendiente, En progreso o Completada
)
