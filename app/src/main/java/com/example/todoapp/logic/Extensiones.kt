package com.example.todoapp.logic

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.view.View
import com.example.todoapp.MainActivity
import com.example.todoapp.R

// Una función que cualquier pantalla puede usar para volver al login
// y borrar las pantallas anteriores (así "atrás" no regresa a la app).
fun Activity.irALogin() {
    val intent = Intent(this, MainActivity::class.java)
    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
    startActivity(intent)
}

// Aplica dinámicamente el color de fondo de las pantallas según el tema activo:
// 0 -> Modo Oscuro (#22160E)
// 1 -> Modo Claro (#D9B98C)
// 2 -> Tema Avengers Doomsday Navideño (#0A2B1D - Verde Esmeralda Doomsday)
fun Activity.aplicarTemaConfigurado() {
    val mainView = findViewById<View>(R.id.main) ?: return
    val tema = SessionManager(this).modoTema()
    when (tema) {
        2 -> { // Avengers Doomsday Navideño
            mainView.setBackgroundColor(Color.parseColor("#0A2B1D"))
        }
        1 -> { // Modo Claro
            mainView.setBackgroundColor(Color.parseColor("#D9B98C"))
        }
        else -> { // Modo Oscuro
            mainView.setBackgroundColor(Color.parseColor("#22160E"))
        }
    }
}
