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

// Interfaz de Retrofit con los endpoints reales del servidor Node.js + Prisma del profesor.
// No utiliza JWT/Bearer token (la API no requiere autenticación en headers).
// Devuelve objetos Response<T> para verificar los códigos de estado (200, 201, 204, 400, 404, 409, 500).
interface ApiService {

    // POST /users: Registra un usuario en la API. Si el correo existe devuelve HTTP 409.
    @POST("users")
    suspend fun registrarUsuario(
        @Body request: RegistroRequest
    ): Response<Usuario>

    // GET /users: Consulta la lista de todos los usuarios registrados
    @GET("users")
    suspend fun obtenerUsuarios(): Response<List<Usuario>>

    // GET /users/{id}: Consulta un usuario por su ID (UUID)
    @GET("users/{id}")
    suspend fun obtenerUsuarioPorId(
        @Path("id") id: String
    ): Response<Usuario>

    // GET /users/{id}/tasks: Obtiene todas las tareas asociadas a un usuario especifico
    @GET("users/{id}/tasks")
    suspend fun obtenerTareasDeUsuario(
        @Path("id") userId: String
    ): Response<List<Tarea>>

    // GET /tasks: Obtiene la lista completa de tareas
    @GET("tasks")
    suspend fun obtenerTodasLasTareas(): Response<List<Tarea>>

    // POST /tasks: Crea una nueva tarea enviando exclusivamente TareaRequest (title, description, userId, completed)
    @POST("tasks")
    suspend fun crearTarea(
        @Body request: TareaRequest
    ): Response<Tarea>

    // PATCH /tasks/{id}: Actualización parcial de una tarea (ej. title, description, completed)
    @PATCH("tasks/{id}")
    suspend fun actualizarTarea(
        @Path("id") id: String,
        @Body campos: Map<String, @JvmSuppressWildcards Any?>
    ): Response<Tarea>

    // DELETE /tasks/{id}: Elimina una tarea por su ID (devuelve HTTP 204 No Content)
    @DELETE("tasks/{id}")
    suspend fun eliminarTarea(
        @Path("id") id: String
    ): Response<Unit>
}
