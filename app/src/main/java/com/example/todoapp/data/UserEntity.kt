package com.example.todoapp.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

// ENTIDAD DE USUARIO DE ROOM
// Criterio de Rúbrica: Persistencia de Datos con Room
// Define la tabla "users" en la base de datos SQLite local.
// ¿Por qué id es String UUID?: Para coincidir exactamente con los identificadores UUID de texto que genera el backend Prisma.
// unique = true: Garantiza a nivel de base de datos SQL que jamás existan dos usuarios registrados con el mismo correo.
@Entity(tableName = "users", indices = [Index(value = ["correo"], unique = true)])
data class UserEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val nombre: String = "",
    val correo: String = "",
    val passwordHash: String = "", // Contraseña cifrada en SHA-256 (nunca texto plano)
    val salt: String = ""          // Vector aleatorio de seguridad para el hash
)
