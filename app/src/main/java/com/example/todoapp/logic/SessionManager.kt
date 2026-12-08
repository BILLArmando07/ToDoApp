package com.example.todoapp.logic

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

// GESTIÓN DE PREFERENCIAS CON DATASTORE PREFERENCES
// Criterio de Rúbrica: Preferencias con DataStore
// Se declara la propiedad delegada dataStore a nivel de Context para garantizar que sólo exista una instancia del archivo "ajustes".
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ajustes")

class SessionManager(context: Context) {
    private val store = context.applicationContext.dataStore

    // Claves tipadas para guardar las preferencias en DataStore
    companion object {
        private val KEY_USER_ID = stringPreferencesKey("userId")
        private val KEY_NOTIF = booleanPreferencesKey("notificaciones")
        private val KEY_OSCURO = booleanPreferencesKey("modo_oscuro")
        private val KEY_TEMA = intPreferencesKey("modo_tema")
    }

    // ---- Control de Sesión ----
    // ¿Por qué se usa runBlocking en las lecturas de sesión?:
    // Para resolver de manera directa el UUID del usuario autenticado en la Activity antes de dibujar la UI.
    fun iniciar(userId: String) {
        runBlocking {
            store.edit { prefs ->
                prefs[KEY_USER_ID] = userId
            }
        }
    }

    fun usuarioActual(): String = try {
        runBlocking { store.data.first()[KEY_USER_ID] ?: "" }
    } catch (e: Exception) {
        cerrar()
        ""
    }

    fun haySesion(): Boolean = usuarioActual().isNotEmpty()

    fun cerrar() {
        runBlocking {
            store.edit { prefs ->
                prefs.clear()
            }
        }
    }

    // Restablece únicamente las preferencias visuales y de notificaciones manteniendo activa la sesión del usuario
    fun restablecer() {
        runBlocking {
            store.edit { prefs ->
                prefs.remove(KEY_NOTIF)
                prefs.remove(KEY_OSCURO)
                prefs.remove(KEY_TEMA)
            }
        }
    }

    // ---- Preferencias de Notificaciones y Temas ----
    fun notificacionesActivas(): Boolean = try {
        runBlocking { store.data.first()[KEY_NOTIF] ?: true }
    } catch (e: Exception) {
        true
    }

    fun guardarNotificaciones(activas: Boolean) {
        runBlocking { store.edit { it[KEY_NOTIF] = activas } }
    }

    fun modoOscuro(): Boolean = try {
        runBlocking { store.data.first()[KEY_OSCURO] ?: true }
    } catch (e: Exception) {
        true
    }

    fun guardarModoOscuro(oscuro: Boolean) {
        runBlocking { store.edit { it[KEY_OSCURO] = oscuro } }
    }

    // 0: Modo Oscuro (Predeterminado), 1: Modo Claro, 2: Doom (Avengers Doomsday Navideño)
    fun modoTema(): Int = try {
        runBlocking { (store.data.first()[KEY_TEMA] ?: 0) % 3 }
    } catch (e: Exception) {
        0
    }

    fun guardarModoTema(tema: Int) {
        val tLimpio = tema % 3
        runBlocking {
            store.edit { prefs ->
                prefs[KEY_TEMA] = tLimpio
                prefs[KEY_OSCURO] = (tLimpio == 0 || tLimpio == 2)
            }
        }
    }
}
