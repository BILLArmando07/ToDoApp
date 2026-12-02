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

// Estructura de colores por Tema con ALTO CONTRASTE y excelente legibilidad:
// 0 -> Modo Oscuro
// 1 -> Modo Claro
// 2 -> Doom (Avengers Doomsday Navideño)
// 3 -> GTA 6 (GTA VI Vice City)
fun Activity.aplicarTemaConfigurado() {
    val mainView = findViewById<View>(R.id.main) ?: return
    val tema = SessionManager(this).modoTema()

    val (bgCol, txtCol, campoBg, hintCol, btnBg, btnTxt) = when (tema) {
        3 -> Tuple6("#180E29", "#FFFFFF", "#2A1647", "#B888CF", "#FF007A", "#FFFFFF") // GTA 6
        2 -> Tuple6("#0A2B1D", "#FFFFFF", "#123E2A", "#8FBBA3", "#D4AF37", "#071F15") // Doom
        1 -> Tuple6("#F5EBE0", "#1A1008", "#FFFFFF", "#755E47", "#8C5311", "#FFFFFF") // Modo Claro
        else -> Tuple6("#1F1812", "#F5EBE0", "#38291D", "#D0BCA0", "#C9A227", "#1A1008") // Modo Oscuro
    }

    mainView.setBackgroundColor(Color.parseColor(bgCol))

    // Estiliza todos los elementos de la pantalla de forma recursiva
    aplicarEstiloRecursivo(mainView as? ViewGroup, txtCol, campoBg, hintCol, btnBg, btnTxt)
}

private data class Tuple6(
    val bg: String,
    val txt: String,
    val campoBg: String,
    val hintCol: String,
    val btnBg: String,
    val btnTxt: String
)

private fun aplicarEstiloRecursivo(
    parent: ViewGroup?,
    txtCol: String,
    campoBg: String,
    hintCol: String,
    btnBg: String,
    btnTxt: String
) {
    if (parent == null) return
    for (i in 0 until parent.childCount) {
        val child = parent.getChildAt(i)
        when (child) {
            is EditText -> {
                child.setTextColor(Color.parseColor(txtCol))
                child.setHintTextColor(Color.parseColor(hintCol))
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
            is ViewGroup -> aplicarEstiloRecursivo(child, txtCol, campoBg, hintCol, btnBg, btnTxt)
        }
    }
}
