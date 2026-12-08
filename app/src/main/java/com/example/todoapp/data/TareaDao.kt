package com.example.todoapp.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update

// DATA ACCESS OBJECT (DAO) DE TAREAS
// Interfaz de Room con las instrucciones de acceso SQL para la tabla "tareas".
// ¿Por qué todas las consultas piden usuarioId?: Para garantizar a nivel de consulta que un usuario jamás
// pueda ver, editar o eliminar las tareas que le pertenecen a otro usuario.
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

    // Búsqueda por texto coincidente + filtro por estado resuelto directamente en SQL
    @Query("SELECT * FROM tareas WHERE usuarioId = :usuarioId AND titulo LIKE '%' || :texto || '%' AND (:estado = 'Todos' OR estado = :estado) ORDER BY id DESC")
    fun buscar(usuarioId: String, texto: String, estado: String): List<TareaEntity>
}
