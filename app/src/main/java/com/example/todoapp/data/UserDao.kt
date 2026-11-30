package com.example.todoapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertUser(user: UserEntity)

    @Query("SELECT * FROM users WHERE correo = :correo LIMIT 1")
    fun buscarPorCorreo(correo: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    fun buscarPorId(id: String): UserEntity?
}
