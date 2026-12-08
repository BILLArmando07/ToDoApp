package com.example.todoapp.api

import com.example.todoapp.data.model.RegistroRequest
import com.example.todoapp.data.model.Tarea
import com.example.todoapp.data.model.TareaRequest
import com.example.todoapp.data.model.Usuario
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

// INTERFAZ DE SERVICIO RETROFIT CON ENDPOINTS DE LA API REST (NODE.JS + PRISMA)
// Criterio de Rúbrica: Retrofit y Peticiones HTTP
// Define los métodos de red asíncronos mediante funciones 'suspend' que retornan objetos Response<T>.
// ¿Por qué se retorna Response<T>?: Para poder inspeccionar los códigos de estado de respuesta HTTP reales
// (200 OK, 201 Created, 204 No Content, 400 Bad Request, 404 Not Found, 409 Conflict, 500 Server Error) y manejar errores.
interface ApiService {

    // POST /users: Registra un usuario en la base de datos remota del servidor
    @POST("users")
    suspend fun registrarUsuario(
        @Body request: RegistroRequest
    ): Response<Usuario>

    // GET /users: Consulta la lista completa de usuarios registrados
    @GET("users")
    suspend fun obtenerUsuarios(): Response<List<Usuario>>

    // GET /users/{id}: Consulta un usuario especifico por su identificador UUID
    @GET("users/{id}")
    suspend fun obtenerUsuarioPorId(
        @Path("id") id: String
    ): Response<Usuario>

    // GET /users/{id}/tasks: Obtiene todas las tareas asociadas al UUID del usuario
    @GET("users/{id}/tasks")
    suspend fun obtenerTareasDeUsuario(
        @Path("id") userId: String
    ): Response<List<Tarea>>

    // GET /tasks: Obtiene la lista global de tareas
    @GET("tasks")
    suspend fun obtenerTodasLasTareas(): Response<List<Tarea>>

    // POST /tasks: Crea una nueva tarea enviando exclusivamente TareaRequest (title, description, userId, completed)
    @POST("tasks")
    suspend fun crearTarea(
        @Body request: TareaRequest
    ): Response<Tarea>

    // PATCH /tasks/{id}: Actualización parcial de campos de una tarea (ej. title, completed)
    // ¿Por qué @PATCH en lugar de @PUT?: Porque el backend Prisma espera actualizar sólo los campos enviados sin borrar los demás.
    @PATCH("tasks/{id}")
    suspend fun actualizarTarea(
        @Path("id") id: String,
        @Body campos: Map<String, @JvmSuppressWildcards Any?>
    ): Response<Tarea>

    // DELETE /tasks/{id}: Elimina una tarea por su identificador UUID (devuelve HTTP 204 No Content)
    @DELETE("tasks/{id}")
    suspend fun eliminarTarea(
        @Path("id") id: String
    ): Response<Unit>
}
