package com.example.todoapp

import android.app.Application
import androidx.appcompat.app.AppCompatDelegate
import com.example.todoapp.logic.SessionManager

// CLASE DE APLICACIÓN GLOBAL
// Esta clase hereda de Application y se ejecuta una sola vez cuando el proceso de la app arranca,
// antes de dibujar la primera Activity (pantalla).
// ¿Por qué la usamos aquí?: Para leer la preferencia de tema guardada en DataStore y aplicar el modo visual
// (Oscuro o Claro) a nivel global antes de que se dibuje la interfaz.
class TodoApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Consulta si el usuario tenía activo el modo oscuro desde DataStore
        val oscuro = SessionManager(this).modoOscuro()
        AppCompatDelegate.setDefaultNightMode(
            if (oscuro) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        )
    }
}
