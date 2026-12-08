package com.example.todoapp.logic

import android.content.Context
import com.example.todoapp.R
import com.example.todoapp.api.RetrofitClient
import com.example.todoapp.data.AppDatabase
import com.example.todoapp.data.UserEntity
import com.example.todoapp.data.model.RegistroRequest
import java.io.IOException
import java.util.UUID

// REPOSISTORIO DE USUARIOS
// Criterio de Rúbrica: Separación de Componentes, Consumo de API REST y Manejo de Errores HTTP
// Coordina las peticiones de registro de usuarios en la API REST remota y gestiona el inicio de sesión local con Room.
class UserRepository(private val context: Context) {
    private val api = RetrofitClient.instance
    private val dao = AppDatabase.getInstance(context).userDao()

    // Registra un usuario enviando una llamada POST /users al servidor Node.js/Prisma.
    // Exige confirmación exitosa del servidor (HTTP 201 Created); si el servidor falla o no hay conexión, cancela.
    suspend fun registrar(nombre: String, correo: String, password: String): String? {
        val correoLimpio = correo.trim().lowercase()
        val request = RegistroRequest(nombre = nombre.trim(), correo = correoLimpio, password = password)

        return try {
            val response = api.registrarUsuario(request)
            val errorDetails = response.errorBody()?.string() ?: ""
            when (response.code()) {
                201, 200 -> {
                    // Éxito: Guarda el nuevo usuario en Room con su hash SHA-256 y salt de seguridad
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
                    null // Retorna null si la operación concluyó sin ningún error
                }
                409 -> "${context.getString(R.string.err_correo_repetido)} (HTTP 409): $errorDetails"
                400 -> "Datos inválidos (HTTP 400): $errorDetails"
                500 -> "Error en el servidor (HTTP 500): $errorDetails"
                else -> "Error en el servidor (HTTP ${response.code()}): $errorDetails"
            }
        } catch (e: IOException) {
            // Error de conexión de red o servidor fuera de línea
            "Error de conexión. No se pudo contactar al servidor."
        } catch (e: Exception) {
            "Error inesperado: ${e.localizedMessage}"
        }
    }

    // Valida las credenciales de inicio de sesión localmente en Room comparando el hash de la contraseña ingresada
    fun login(correo: String, password: String): UserEntity? {
        val user = dao.buscarPorCorreo(correo.trim().lowercase()) ?: return null
        return if (Seguridad.hash(password, user.salt) == user.passwordHash) user else null
    }

    fun obtener(id: String): UserEntity? = dao.buscarPorId(id)
}
