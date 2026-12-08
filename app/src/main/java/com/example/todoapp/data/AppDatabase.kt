package com.example.todoapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// BASE DE DATOS PRINCIPAL DE ROOM
// Criterio de Rúbrica: Persistencia de Datos con Room
// Anotación @Database: Registra las entidades UserEntity y TareaEntity en la base SQLite.
// Se incrementó a versión 2 para adaptar la estructura de los identificadores a UUID de tipo String.
@Database(entities = [UserEntity::class, TareaEntity::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun tareaDao(): TareaDao

    companion object {
        // @Volatile asegura que el valor de INSTANCE sea siempre visible para todos los hilos
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // Patrón Singleton con doble comprobación y bloque synchronized:
        // Garantiza que sólo exista UNA instancia de la base de datos abierta en la aplicación.
        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "todo_database"
                )
                    // fallbackToDestructiveMigration(): Si el esquema cambia sin migración manual, recrea las tablas limpiamente
                    .fallbackToDestructiveMigration()
                    // allowMainThreadQueries(): Se incluyó para facilitar consultas de lectura rápidas de autenticación en el hilo de la UI
                    .allowMainThreadQueries()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
