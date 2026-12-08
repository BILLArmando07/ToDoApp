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

// FUNCIÓN DE EXTENSIÓN PARA NAVEGACIÓN
// Redirige al usuario a la pantalla de Login (MainActivity) limpiando la pila de actividades.
// ¿Por qué es importante FLAG_ACTIVITY_CLEAR_TASK?: Para que al presionar el botón físico "Atrás" de Android no regrese a las pantallas privadas de la app.
fun Activity.irALogin() {
    val intent = Intent(this, MainActivity::class.java)
    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK)
    startActivity(intent)
}

// ESTILIZADO DINÁMICO DE TEMAS
// Criterio de Rúbrica: Preferencias con DataStore y Experiencia de Usuario (UI/UX)
// Aplica en tiempo real la paleta de colores del tema seleccionado en DataStore:
// 0 -> Modo Oscuro Clásico (#1F1812 Café Oscuro Cuero)
// 1 -> Modo Claro (#F7EFE1 Pergamino Papel)
// 2 -> Doom (#082116 Verde Esmeralda Doom + #D4AF37 Oro Metálico)
fun Activity.aplicarTemaConfigurado() {
    val mainView = findViewById<View>(R.id.main) ?: return
    val tema = SessionManager(this).modoTema()

    // Carga los 7 colores de la paleta según el tema activo
    val (bgCol, txtCol, campoBg, hintCol, btnBg, btnTxt, borderCol) = when (tema) {
        2 -> Tuple7("#082116", "#FFFFFF", "#103625", "#81B098", "#D4AF37", "#051A11", "#D4AF37") // Doom
        1 -> Tuple7("#F7EFE1", "#1C1008", "#FFFFFF", "#755D46", "#7D480D", "#FFFFFF", "#7D480D") // Modo Claro
        else -> Tuple7("#1F1812", "#FFF8EE", "#38291D", "#D0BCA0", "#C9A227", "#190F08", "#C9A227") // Modo Oscuro
    }

    // Cambia el color de fondo de la Activity principal
    mainView.setBackgroundColor(Color.parseColor(bgCol))

    // Recorre de forma recursiva todo el árbol de vistas para personalizar botones, inputs y textos
    aplicarEstiloRecursivo(mainView as? ViewGroup, txtCol, campoBg, hintCol, btnBg, btnTxt, borderCol)
}

// Estructura de datos interna para almacenar la tupla de 7 colores del tema activo
private data class Tuple7(
    val bg: String,
    val txt: String,
    val campoBg: String,
    val hintCol: String,
    val btnBg: String,
    val btnTxt: String,
    val borderCol: String
)

// Función recursiva que inspecciona y aplica estilos visuales a cada control hijo en la pantalla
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
                // Respeta los colores especiales de enlaces de navegación e interactivos
                if (child.id != R.id.tvIrRegistro && child.id != R.id.tvIrLogin && child.id != R.id.tvAjustes && child.id != R.id.tvCancelar) {
                    child.setTextColor(Color.parseColor(txtCol))
                }
            }
            is ViewGroup -> aplicarEstiloRecursivo(child, txtCol, campoBg, hintCol, btnBg, btnTxt, borderCol)
        }
    }
}

// Retorna el par de colores (Fondo y Texto) para pintar individualmente cada tarjeta de la ListView en MainActivity3
fun obtenerEstiloTarjetaTarea(context: Context): Pair<Int, Int> {
    val tema = SessionManager(context).modoTema()
    return when (tema) {
        2 -> Pair(Color.parseColor("#103625"), Color.parseColor("#FFFFFF")) // Doom (Verde Noche + Texto Blanco)
        1 -> Pair(Color.parseColor("#FFFFFF"), Color.parseColor("#1C1008")) // Modo Claro (Blanco + Texto Tinta Oscura)
        else -> Pair(Color.parseColor("#38291D"), Color.parseColor("#FFF8EE")) // Modo Oscuro (Café + Texto Pergamino)
    }
}
