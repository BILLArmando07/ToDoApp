package com.example.todoapp.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

// ENTIDAD DE TAREA DE ROOM
// Criterio de Rúbrica: Persistencia de Datos con Room
// Define la tabla "tareas" en la base de datos local SQLite.
// ForeignKey: Relaciona cada tarea con un usuario (usuarioId). Si el usuario se elimina de Room,
// onDelete = ForeignKey.CASCADE borra automáticamente todas sus tareas asociadas en cascada.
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
    val prioridad: String = "Media",   // Crítica, Alta, Media, Baja
    val categoria: String = "Escuela", // Escuela, Casa, Personal
    val estado: String = "Pendiente"   // Pendiente, En progreso, Completada
)
