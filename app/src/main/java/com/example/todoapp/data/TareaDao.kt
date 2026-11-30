package com.example.todoapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

@Dao
interface TareaDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertTarea(tarea: TareaEntity)

    @Update
    fun updateTarea(tarea: TareaEntity)

    @Query("DELETE FROM tareas WHERE id = :id AND usuarioId = :usuarioId")
    fun eliminar(id: String, usuarioId: String)

    @Query("SELECT * FROM tareas WHERE id = :id AND usuarioId = :usuarioId LIMIT 1")
    fun buscarPorId(id: String, usuarioId: String): TareaEntity?

    @Query("SELECT * FROM tareas WHERE usuarioId = :usuarioId AND titulo LIKE '%' || :texto || '%' AND (:estado = 'Todos' OR estado = :estado) ORDER BY id DESC")
    fun buscar(usuarioId: String, texto: String, estado: String): List<TareaEntity>
}
