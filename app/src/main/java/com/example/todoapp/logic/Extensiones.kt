package com.example.todoapp.logic

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import com.example.todoapp.MainActivity
import com.example.todoapp.R

// FUNCIÓN DE EXTENSIÓN: Permite navegar de vuelta al Login cerrando todas las actividades anteriores.
// Explicación para el profe: "Intent.FLAG_ACTIVITY_CLEAR_TASK borra el historial de pantallas para que al presionar 'atrás' no regrese a la app".
fun Activity.irALogin() {
    val intent = Intent(this, MainActivity::class.java)
    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
    startActivity(intent)
}

// ESTRUCTURA DE TEMAS Y COLORES:
// 0 -> Modo Oscuro Clásico (#1F1812 Café Oscuro / #C9A227 Dorado)
// 1 -> Modo Claro (#F5EBE0 Pergamino / #8C5311 Café Tinta)
// 2 -> Avengers Doomsday Navideño (#0A2B1D Verde Esmeralda Doom + #D4AF37 Oro + #8B0000 Carmesí)
// 3 -> GTA VI Vice City (#180E29 Púrpura Índigo + #FF007A Magenta Neón + #00F0FF Turquesa)

// Aplica el tema seleccionado a nivel de vista (fondo, inputs, botones, tarjetas) en tiempo real.
fun Activity.aplicarTemaConfigurado() {
    val mainView = findViewById<View>(R.id.main) ?: return
    val tema = SessionManager(this).modoTema()

    // Seleccionamos los colores según el tema activo
    val (bgCol, txtCol, campoBg, hintCol, btnBg, btnTxt, borderCol) = when (tema) {
        3 -> Tuple7("#180E29", "#00F0FF", "#2A1647", "#B888CF", "#FF007A", "#FFFFFF", "#00F0FF") // GTA VI
        2 -> Tuple7("#0A2B1D", "#FFD700", "#123E2A", "#8FBBA3", "#D4AF37", "#071F15", "#D4AF37") // Doom
        1 -> Tuple7("#F5EBE0", "#1A1008", "#FFFFFF", "#755E47", "#8C5311", "#FFFFFF", "#8C5311") // Modo Claro
        else -> Tuple7("#1F1812", "#F5EBE0", "#38291D", "#D0BCA0", "#C9A227", "#1A1008", "#C9A227") // Modo Oscuro
    }

    // 1. Cambia el color de fondo principal de la Activity
    mainView.setBackgroundColor(Color.parseColor(bgCol))

    // 2. Recorre recursivamente todas las vistas secundarias (botones, textos, inputs, spinners)
    aplicarEstiloRecursivo(mainView as? ViewGroup, txtCol, campoBg, hintCol, btnBg, btnTxt, borderCol)
}

// Estructura de datos auxiliar para agrupar los 7 colores del tema
private data class Tuple7(
    val bg: String,
    val txt: String,
    val campoBg: String,
    val hintCol: String,
    val btnBg: String,
    val btnTxt: String,
    val borderCol: String
)

// Recorre recursivamente el árbol de vistas (ViewGroup) aplicando estilos dinámicos a cada tipo de control
private fun aplicarEstiloRecursivo(
    parent: ViewGroup?,
    txtCol: String,
    campoBg: String,
    hintCol: String,
    btnBg: String,
    btnTxt: String,
    borderCol: String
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
                    cornerRadius = 18f
                    setStroke(3, Color.parseColor(borderCol))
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
            is Spinner -> {
                val shape = GradientDrawable().apply {
                    setColor(Color.parseColor(campoBg))
                    cornerRadius = 16f
                    setStroke(2, Color.parseColor(borderCol))
                }
                child.background = shape
            }
            is TextView -> {
                // Evitamos cambiar los enlaces o botones especiales que tienen sus propios colores
                if (child.id != R.id.tvIrRegistro && child.id != R.id.tvIrLogin && child.id != R.id.tvAjustes && child.id != R.id.tvCancelar) {
                    child.setTextColor(Color.parseColor(txtCol))
                }
            }
            is ViewGroup -> aplicarEstiloRecursivo(child, txtCol, campoBg, hintCol, btnBg, btnTxt, borderCol)
        }
    }
}

// Devuelve el color de tarjeta para las filas de la lista de tareas en MainActivity3 según el tema activo
fun obtenerEstiloTarjetaTarea(context: Context): Pair<Int, Int> {
    val tema = SessionManager(context).modoTema()
    return when (tema) {
        3 -> Pair(Color.parseColor("#2A1647"), Color.parseColor("#00F0FF")) // GTA 6 (Fondo Púrpura, Texto Turquesa)
        2 -> Pair(Color.parseColor("#123E2A"), Color.parseColor("#FFD700")) // Doom (Fondo Verde Noche, Texto Oro)
        1 -> Pair(Color.parseColor("#FFFFFF"), Color.parseColor("#1A1008")) // Claro (Fondo Blanco, Texto Oscuro)
        else -> Pair(Color.parseColor("#38291D"), Color.parseColor("#F5EBE0")) // Oscuro (Fondo Café, Texto Pergamino)
    }
}
