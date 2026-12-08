package com.example.todoapp.logic

import android.annotation.SuppressLint
import android.graphics.Typeface
import android.text.InputType
import android.view.MotionEvent
import android.widget.EditText
import androidx.core.content.ContextCompat
import com.example.todoapp.R

// FUNCIÓN DE EXTENSIÓN PARA EDITTEXT: ojito para mostrar u ocultar contraseñas
// Criterio de Rúbrica: Experiencia de Usuario (UI/UX)
// Permite alternar la visibilidad del texto en los campos de tipo contraseña detectando la pulsación sobre el icono derecho.
@SuppressLint("ClickableViewAccessibility")
fun EditText.activarOjito() {
    var visible = false

    fun actualizar() {
        // Cambia la variación del tipo de entrada entre texto visible y contraseña oculta
        inputType = InputType.TYPE_CLASS_TEXT or
            (if (visible) InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            else InputType.TYPE_TEXT_VARIATION_PASSWORD)
        
        typeface = Typeface.DEFAULT // Mantiene la tipografía por defecto
        
        // Cambia el icono del ojito abierto / tachado
        val icono = ContextCompat.getDrawable(
            context,
            if (visible) R.drawable.ic_visibility_off else R.drawable.ic_visibility
        )
        setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, icono, null)
        setSelection(text.length) // Mantiene la posición del cursor al final del texto ingresado
    }

    actualizar()

    // Escucha el evento táctil sobre el área derecha del EditText
    setOnTouchListener { v, event ->
        if (event.action == MotionEvent.ACTION_UP && event.x >= width - totalPaddingEnd) {
            visible = !visible
            actualizar()
            v.performClick()
            true
        } else {
            false
        }
    }
}
