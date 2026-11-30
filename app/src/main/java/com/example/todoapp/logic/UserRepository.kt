package com.example.todoapp.logic

import android.content.Context
import com.example.todoapp.R
import com.example.todoapp.api.RetrofitClient
import com.example.todoapp.data.AppDatabase
import com.example.todoapp.data.UserEntity
import com.example.todoapp.data.model.RegistroRequest
import java.io.IOException
import java.util.UUID

// Repositorio de Usuarios: Administra el registro estricto en el servidor Node.js/Prisma mediante Retrofit.
// El inicio de sesión se verifica localmente en Room preservando contraseñas cifradas y salting.
class UserRepository(private val context: Context) {
    private val api = RetrofitClient.instance
    private val dao = AppDatabase.getInstance(context).userDao()

    // Registra un usuario en el servidor ejecutando una llamada POST /users.
    // Exige respuesta exitosa de la API; no permite registro offline sin confirmación del servidor.
    suspend fun registrar(nombre: String, correo: String, password: String): String? {
        val correoLimpio = correo.trim().lowercase()
        val request = RegistroRequest(nombre = nombre.trim(), correo = correoLimpio, password = password)

        return try {
            val response = api.registrarUsuario(request)
            val errorDetails = response.errorBody()?.string() ?: ""
            when (response.code()) {
                201, 200 -> {
                    val usuarioRemoto = response.body()
                    val salt = Seguridad.generarSalt()
                    val nuevoId = usuarioRemoto?.id ?: UUID.randomUUID().toString()
                    dao.insertUser(
                        UserEntity(
                            id = nuevoId,
                            nombre = nombre.trim(),
                            correo = correoLimpio,
                            passwordHash = Seguridad.hash(password, salt),
                            salt = salt
                        )
                    )
                    null // null indica que se registró exitosamente en el servidor y localmente
                }
                409 -> "${context.getString(R.string.err_correo_repetido)} (HTTP 409): $errorDetails"
                400 -> "Datos inválidos (HTTP 400): $errorDetails"
                500 -> "Error en el servidor (HTTP 500): $errorDetails"
                else -> "Error en el servidor (HTTP ${response.code()}): $errorDetails"
            }
        } catch (e: IOException) {
            // Sin conexión a internet o el servidor está apagado: Se notifica al usuario y NO se guarda
            "Error de conexión. No se pudo contactar al servidor."
        } catch (e: Exception) {
            "Error inesperado: ${e.localizedMessage}"
        }
    }

    // Autentica localmente al usuario en Room comparando el hash con salt
    fun login(correo: String, password: String): UserEntity? {
        val user = dao.buscarPorCorreo(correo.trim().lowercase()) ?: return null
        return if (Seguridad.hash(password, user.salt) == user.passwordHash) user else null
    }

    fun obtener(id: String): UserEntity? = dao.buscarPorId(id)
}
