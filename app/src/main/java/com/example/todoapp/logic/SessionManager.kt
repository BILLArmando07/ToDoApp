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

// Se declara UNA sola vez, fuera de la clase. Crea el archivo "ajustes" donde se guarda todo en DataStore.
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ajustes")

class SessionManager(context: Context) {
    private val store = context.applicationContext.dataStore

    // Las "llaves" son los nombres con los que se guarda cada dato en DataStore
    companion object {
        private val KEY_USER_ID = stringPreferencesKey("userId")
        private val KEY_NOTIF = booleanPreferencesKey("notificaciones")
        private val KEY_OSCURO = booleanPreferencesKey("modo_oscuro")
        private val KEY_TEMA = intPreferencesKey("modo_tema")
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

    // Restablece solo las preferencias de notificaciones y tema
    fun restablecer() {
        runBlocking {
            store.edit { prefs ->
                prefs.remove(KEY_NOTIF)
                prefs.remove(KEY_OSCURO)
                prefs.remove(KEY_TEMA)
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

    // 0: Oscuro (Predeterminado), 1: Claro, 2: Avengers Doomsday Navideño
    fun modoTema(): Int = try {
        runBlocking { store.data.first()[KEY_TEMA] ?: 0 }
    } catch (e: Exception) {
        0
    }

    fun guardarModoTema(tema: Int) {
        runBlocking {
            store.edit { prefs ->
                prefs[KEY_TEMA] = tema
                prefs[KEY_OSCURO] = (tema == 0 || tema == 2)
            }
        }
    }
}
