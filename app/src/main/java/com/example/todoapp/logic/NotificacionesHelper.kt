package com.example.todoapp.logic

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.todoapp.R

// GESTOR DE NOTIFICACIONES LOCALES
// Criterio de Rúbrica: Notificaciones y Permisos del Sistema
object NotificacionesHelper {
    const val CANAL_ID = "canal_tareas"

    // Registra el canal de notificaciones exigido a partir de Android 8.0 (API 26)
    // ¿Por qué es obligatorio?: Android requiere que cada notificación pertenezca a un canal con un nivel de importancia definido.
    fun crearCanal(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                CANAL_ID,
                context.getString(R.string.notif_canal_nombre),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.notif_canal_desc)
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(canal)
        }
    }

    // Muestra una notificación local en la barra de estado cuando el usuario crea una tarea o activa la opción
    @SuppressLint("MissingPermission")
    fun mostrarNotificacion(context: Context, titulo: String, mensaje: String, notificationId: Int = 1001) {
        // 1. Verifica si el usuario activó la preferencia en DataStore
        if (!SessionManager(context).notificacionesActivas()) return

        // 2. Para Android 13+ (API 33), comprueba si el permiso POST_NOTIFICATIONS fue otorgado en runtime
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        crearCanal(context)

        val notificacion = NotificationCompat.Builder(context, CANAL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(titulo)
            .setContentText(mensaje)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notificacion)
    }
}
