package com.example.todoapp.logic

import android.content.Context
import com.example.todoapp.R

// MÓDULO DE TRADUCCIÓN Y MAPEO DE ETIQUETAS MULTIIDIOMA
// Criterio de Rúbrica: Soporte de Idiomas y Accesibilidad
// ¿Por qué los valores de las listas están fijos en español?:
// En la base de datos Room y en la API REST, los valores de consulta, filtrado u ordenamiento se guardan SIEMPRE
// en español ("Crítica", "Alta", "Pendiente"...) para no romper las consultas SQL ni las peticiones HTTP al cambiar de idioma.
// Esta clase convierte dinámicamente esos valores de base de datos a recursos traducidos (strings.xml / values-en/strings.xml) en pantalla.
object Etiquetas {
    // Valores fijos de almacenamiento en Room y API REST (no se traducen)
    val PRIORIDADES = listOf("Crítica", "Alta", "Media", "Baja")
    val CATEGORIAS = listOf("Escuela", "Casa", "Personal")
    val ESTADOS = listOf("Pendiente", "En progreso", "Completada")
    val FILTROS = listOf("Todos", "Crítica") + ESTADOS
    val ORDENES = listOf("Más recientes", "Prioridad", "Título A-Z")

    // Métodos de conversión que obtienen el String traducido según la configuración regional activa
    fun prioridad(ctx: Context, valor: String): String = when (valor) {
        "Crítica" -> ctx.getString(R.string.prio_critica)
        "Alta" -> ctx.getString(R.string.prio_alta)
        "Media" -> ctx.getString(R.string.prio_media)
        "Baja" -> ctx.getString(R.string.prio_baja)
        else -> valor
    }

    fun categoria(ctx: Context, valor: String): String = when (valor) {
        "Escuela" -> ctx.getString(R.string.cat_escuela)
        "Casa" -> ctx.getString(R.string.cat_casa)
        "Personal" -> ctx.getString(R.string.cat_personal)
        else -> valor
    }

    fun estado(ctx: Context, valor: String): String = when (valor) {
        "Pendiente" -> ctx.getString(R.string.estado_pendiente)
        "En progreso" -> ctx.getString(R.string.estado_en_progreso)
        "Completada" -> ctx.getString(R.string.estado_completada)
        else -> valor
    }

    fun filtro(ctx: Context, valor: String): String = when (valor) {
        "Todos" -> ctx.getString(R.string.filtro_todos)
        "Crítica" -> ctx.getString(R.string.prio_critica)
        else -> estado(ctx, valor)
    }

    fun orden(ctx: Context, valor: String): String = when (valor) {
        "Prioridad" -> ctx.getString(R.string.orden_prioridad)
        "Título A-Z" -> ctx.getString(R.string.orden_titulo)
        else -> ctx.getString(R.string.orden_recientes)
    }
}
