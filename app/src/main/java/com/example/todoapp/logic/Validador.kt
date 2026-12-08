package com.example.todoapp.logic

import android.content.Context
import android.util.Patterns
import com.example.todoapp.R

// CLASE DE VALIDACIÓN DE FORMULARIOS
// Criterio de Rúbrica: Validación de Campos Obligatorios y Estados de Error
// Cada validación recibe el Context de la Activity para retornar mensajes traducidos desde strings.xml
object Validador {
    // Comprueba el formato de correo electrónico mediante patrones estándar de Android
    fun correoValido(correo: String) = Patterns.EMAIL_ADDRESS.matcher(correo).matches()

    // Valida las reglas de registro del servidor Node.js/Prisma:
    // - Nombre >= 2 caracteres
    // - Correo válido
    // - Contraseña >= 8 caracteres (requerimiento estricto del servidor scrypt del profesor)
    // - Coincidencia exacta de contraseña y confirmación
    fun validarRegistro(ctx: Context, nombre: String, correo: String, password: String, confirmar: String): String? {
        if (nombre.trim().length < 2) return ctx.getString(R.string.err_nombre)
        if (!correoValido(correo)) return ctx.getString(R.string.err_correo_invalido)
        if (password.length < 8) return ctx.getString(R.string.err_password_corta)
        if (password != confirmar) return ctx.getString(R.string.err_password_no_coincide)
        return null // Devuelve null si no hay ningún error de validación
    }

    // Valida la longitud aceptable del título de una tarea (de 3 a 60 caracteres)
    fun validarTarea(ctx: Context, titulo: String): String? {
        if (titulo.trim().length < 3) return ctx.getString(R.string.err_titulo_corto)
        if (titulo.trim().length > 60) return ctx.getString(R.string.err_titulo_largo)
        return null
    }
}
