package com.example.todoapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

// DATA ACCESS OBJECT (DAO) DE USUARIOS
// Interfaz de Room con las instrucciones de acceso SQL para la tabla "users".
@Dao
interface UserDao {
    // Inserta o reemplaza un registro de usuario en Room
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertUser(user: UserEntity)

    // Busca un usuario registrado por su correo electrónico
    @Query("SELECT * FROM users WHERE correo = :correo LIMIT 1")
    fun buscarPorCorreo(correo: String): UserEntity?

    // Busca un usuario registrado por su identificador UUID
    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun buscarPorId(id: String): UserEntity?
}
