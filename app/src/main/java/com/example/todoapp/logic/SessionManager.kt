package com.example.todoapp.logic

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

// Se declara UNA sola vez, fuera de la clase. Crea el archivo "ajustes" donde se guarda todo en DataStore.
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ajustes")

class SessionManager(context: Context) {
    private val store = context.applicationContext.dataStore

    // Las "llaves" son los nombres con los que se guarda cada dato en DataStore
    companion object {
        private val KEY_USER_ID = stringPreferencesKey("userId")
        private val KEY_NOTIF = booleanPreferencesKey("notificaciones")
        private val KEY_OSCURO = booleanPreferencesKey("modo_oscuro")
    }

    // ---- Sesión ----
    fun iniciar(userId: String) {
        runBlocking {
            store.edit { prefs ->
                prefs[KEY_USER_ID] = userId
            }
        }
    }

    // Devuelve el UUID del usuario actual o cadena vacía si no hay sesión.
    // Incluye try/catch para limpiar automáticamente valores viejos de tipo Integer que hayan quedado guardados.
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

    // Restablece solo las preferencias de notificaciones y modo oscuro (mantiene la sesión del userId activa)
    fun restablecer() {
        runBlocking {
            store.edit { prefs ->
                prefs.remove(KEY_NOTIF)
                prefs.remove(KEY_OSCURO)
            }
        }
    }

    // ---- Preferencias ----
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
}
