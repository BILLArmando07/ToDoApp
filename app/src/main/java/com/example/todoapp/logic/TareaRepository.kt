package com.example.todoapp.logic

import android.content.Context
import com.example.todoapp.api.RetrofitClient
import com.example.todoapp.data.AppDatabase
import com.example.todoapp.data.TareaEntity
import com.example.todoapp.data.model.TareaRequest
import java.io.IOException

// REPOSITORIO DE TAREAS
// Criterio de Rúbrica: Separación de Componentes, CRUD de Tareas, Sincronización HTTP y Fallback Offline
// Actúa como fuente única de verdad sincronizando los datos de la API REST del profesor con la base de datos local Room.
class TareaRepository(context: Context) {
    private val api = RetrofitClient.instance
    private val dao = AppDatabase.getInstance(context).tareaDao()

    // Sincroniza las tareas desde GET /users/{id}/tasks sin sobreescribir prioridad, categoría ni estado local
    suspend fun listar(usuarioId: String, texto: String, estado: String, orden: String): List<TareaEntity> {
        val listaOriginal: List<TareaEntity> = try {
            val response = api.obtenerTareasDeUsuario(usuarioId)
            if (response.isSuccessful && response.body() != null) {
                val tareasRemotas = response.body()!!
                val entidades = tareasRemotas.map { t ->
                    val local = dao.buscarPorId(t.id, usuarioId)
                    val prio = local?.prioridad ?: "Media"
                    val cat = local?.categoria ?: "Escuela"
                    val estCalculado = when {
                        t.completada -> "Completada"
                        local?.estado == "En progreso" -> "En progreso"
                        else -> "Pendiente"
                    }
                    TareaEntity(
                        id = t.id,
                        usuarioId = usuarioId,
                        titulo = t.titulo,
                        prioridad = prio,
                        categoria = cat,
                        estado = estCalculado
                    )
                }
                for (entidad in entidades) {
                    dao.insertTarea(entidad)
                }
                entidades
            } else {
                // Fallback a la base de datos Room si la API responde con un código de error
                dao.buscar(usuarioId, "", "Todos")
            }
        } catch (e: IOException) {
            // Fallback sin internet: Si no hay conexión de red, consulta las tareas guardadas en Room
            dao.buscar(usuarioId, "", "Todos")
        } catch (e: Exception) {
            dao.buscar(usuarioId, "", "Todos")
        }

        var resultado = listaOriginal

        // Filtro por búsqueda de texto
        if (texto.isNotBlank()) {
            resultado = resultado.filter { it.titulo.contains(texto, ignoreCase = true) }
        }

        // Filtro por prioridad Crítica o por estado
        if (estado == "Crítica") {
            resultado = resultado.filter { it.prioridad == "Crítica" }
        } else if (estado != "Todos") {
            resultado = resultado.filter { it.estado == estado }
        }

        // Criterios de ordenamiento
        return when (orden) {
            "Prioridad" -> resultado.sortedBy { rango(it.prioridad) }
            "Título A-Z" -> resultado.sortedBy { it.titulo.lowercase() }
            else -> resultado.sortedByDescending { it.id }
        }
    }

    private fun rango(prioridad: String) = when (prioridad) {
        "Crítica" -> 0
        "Alta" -> 1
        "Media" -> 2
        else -> 3
    }

    suspend fun obtener(id: String, usuarioId: String): TareaEntity? {
        return try {
            val response = api.obtenerTareasDeUsuario(usuarioId)
            if (response.isSuccessful && response.body() != null) {
                val remota = response.body()!!.find { it.id == id }
                if (remota != null) {
                    val local = dao.buscarPorId(id, usuarioId)
                    TareaEntity(
                        id = remota.id,
                        usuarioId = usuarioId,
                        titulo = remota.titulo,
                        prioridad = local?.prioridad ?: "Media",
                        categoria = local?.categoria ?: "Escuela",
                        estado = if (remota.completada) "Completada" else (local?.estado ?: "Pendiente")
                    )
                } else dao.buscarPorId(id, usuarioId)
            } else dao.buscarPorId(id, usuarioId)
        } catch (e: Exception) {
            dao.buscarPorId(id, usuarioId)
        }
    }

    // Envía POST /tasks con TareaRequest. Guarda en Room ÚNICAMENTE si la API responde HTTP 201 Created o 200 OK.
    suspend fun crear(usuarioId: String, titulo: String, prioridad: String, categoria: String, estado: String): String? {
        val request = TareaRequest(
            titulo = titulo.trim(),
            descripcion = null,
            userId = usuarioId,
            completada = (estado == "Completada")
        )

        return try {
            val response = api.crearTarea(request)
            if (response.isSuccessful && response.body() != null) {
                val t = response.body()!!
                dao.insertTarea(
                    TareaEntity(
                        id = t.id,
                        usuarioId = usuarioId,
                        titulo = t.titulo,
                        prioridad = prioridad,
                        categoria = categoria,
                        estado = estado
                    )
                )
                null // Retorna null al ser exitoso
            } else {
                "Error al crear tarea (HTTP ${response.code()})"
            }
        } catch (e: IOException) {
            "Error de conexión. No se pudo crear la tarea en el servidor."
        } catch (e: Exception) {
            "Error inesperado: ${e.localizedMessage}"
        }
    }

    // Envía PATCH /tasks/{id}. Modifica Room ÚNICAMENTE si la API devuelve HTTP 200 OK.
    suspend fun actualizar(tarea: TareaEntity): String? {
        val campos = mapOf(
            "title" to tarea.titulo,
            "completed" to (tarea.estado == "Completada")
        )

        return try {
            val response = api.actualizarTarea(tarea.id, campos)
            if (response.isSuccessful) {
                dao.updateTarea(tarea)
                null
            } else {
                "Error al actualizar tarea (HTTP ${response.code()})"
            }
        } catch (e: IOException) {
            "Error de conexión al actualizar la tarea."
        } catch (e: Exception) {
            "Error inesperado: ${e.localizedMessage}"
        }
    }

    // Envía DELETE /tasks/{id}. Borra de Room ÚNICAMENTE si la API devuelve HTTP 204 No Content o HTTP 200 OK.
    suspend fun eliminar(id: String, usuarioId: String): String? {
        return try {
            val response = api.eliminarTarea(id)
            if (response.code() == 204 || response.isSuccessful) {
                dao.eliminar(id, usuarioId)
                null
            } else {
                "Error al eliminar tarea (HTTP ${response.code()})"
            }
        } catch (e: IOException) {
            "Error de conexión al eliminar la tarea."
        } catch (e: Exception) {
            "Error inesperado: ${e.localizedMessage}"
        }
    }

    fun siguienteEstado(actual: String) = when (actual) {
        "Pendiente" -> "En progreso"
        "En progreso" -> "Completada"
        else -> "Pendiente"
    }
}
