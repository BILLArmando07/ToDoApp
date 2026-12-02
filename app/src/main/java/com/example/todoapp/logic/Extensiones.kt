package com.example.todoapp.logic

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import com.example.todoapp.MainActivity
import com.example.todoapp.R

fun Activity.irALogin() {
    val intent = Intent(this, MainActivity::class.java)
    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
    startActivity(intent)
}

// Estructura de colores por Tema:
// 0 -> Modo Oscuro (#22160E)
// 1 -> Modo Claro (#D9B98C)
// 2 -> Avengers Doomsday Navideño (#0A2B1D Verde Esmeralda + #D4AF37 Oro + #8B0000 Carmesí)
// 3 -> GTA VI Vice City (#180E29 Púrpura Índigo + #FF007A Magenta Neón + #00F0FF Turquesa)
fun Activity.aplicarTemaConfigurado() {
    val mainView = findViewById<View>(R.id.main) ?: return
    val tema = SessionManager(this).modoTema()

    val (bgCol, txtCol, campoBg, btnBg, btnTxt) = when (tema) {
        3 -> Tuple5("#180E29", "#FFFFFF", "#2A1647", "#FF007A", "#FFFFFF") // GTA VI
        2 -> Tuple5("#0A2B1D", "#E0E0E0", "#123E2A", "#D4AF37", "#0A2B1D") // Doomsday Navideño
        1 -> Tuple5("#D9B98C", "#2B1A0E", "#F2E6C8", "#6B3F0B", "#F2E6C8") // Modo Claro
        else -> Tuple5("#22160E", "#F2E6C8", "#332216", "#C9A227", "#22160E") // Modo Oscuro
    }

    mainView.setBackgroundColor(Color.parseColor(bgCol))

    // Estiliza todos los elementos de la pantalla
    aplicarEstiloRecursivo(mainView as? ViewGroup, txtCol, campoBg, btnBg, btnTxt)
}

private data class Tuple5(
    val bg: String,
    val txt: String,
    val campoBg: String,
    val btnBg: String,
    val btnTxt: String
)

private fun aplicarEstiloRecursivo(
    parent: ViewGroup?,
    txtCol: String,
    campoBg: String,
    btnBg: String,
    btnTxt: String
) {
    if (parent == null) return
    for (i in 0 until parent.childCount) {
        val child = parent.getChildAt(i)
        when (child) {
            is EditText -> {
                child.setTextColor(Color.parseColor(txtCol))
                val shape = GradientDrawable().apply {
                    setColor(Color.parseColor(campoBg))
                    cornerRadius = 16f
                    setStroke(2, Color.parseColor(btnBg))
                }
                child.background = shape
            }
            is Button -> {
                child.setTextColor(Color.parseColor(btnTxt))
                val shape = GradientDrawable().apply {
                    setColor(Color.parseColor(btnBg))
                    cornerRadius = 24f
                }
                child.background = shape
            }
            is TextView -> {
                if (child.id != R.id.tvIrRegistro && child.id != R.id.tvIrLogin && child.id != R.id.tvAjustes && child.id != R.id.tvCancelar) {
                    child.setTextColor(Color.parseColor(txtCol))
                }
            }
            is ViewGroup -> aplicarEstiloRecursivo(child, txtCol, campoBg, btnBg, btnTxt)
        }
    }
}
