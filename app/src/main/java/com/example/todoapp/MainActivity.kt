package com.example.todoapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.todoapp.logic.SessionManager
import com.example.todoapp.logic.UserRepository
import com.example.todoapp.logic.Validador
import com.example.todoapp.logic.activarOjito
import com.example.todoapp.logic.aplicarTemaConfigurado

// PANTALLA PRINCIPAL DE INICIO DE SESIÓN (LOGIN)
// Criterio de la Rúbrica: Separación de Componentes, Estados y Manejo de Errores
class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Verificación de sesión previa con DataStore
        // ¿Por qué se hace antes de setContentView?: Si el usuario ya está autenticado,
        // nos brincamos el dibujo del formulario de login e íbamos directo a MainActivity3.
        val sesion = SessionManager(this)
        val usuarios = UserRepository(this)

        if (sesion.haySesion()) {
            if (usuarios.obtener(sesion.usuarioActual()) != null) {
                startActivity(Intent(this, MainActivity3::class.java))
                finish() // finish() cierra esta Activity para que al presionar 'Atrás' no regrese al login
                return
            } else {
                sesion.cerrar() // Si el usuario guardado ya no existe en Room, borramos la sesión vieja
            }
        }

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Ajuste de márgenes del sistema (Edge-to-Edge) para evitar que la barra de estado solape los controles
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left + 24, bars.top, bars.right + 24, bars.bottom)
            insets
        }

        val etCorreo = findViewById<EditText>(R.id.etCorreo)
        val etPassword = findViewById<EditText>(R.id.etPassword)
        val btnLogin = findViewById<Button>(R.id.btnLogin)
        val tvIrRegistro = findViewById<TextView>(R.id.tvIrRegistro)

        // Muestra u oculta la contraseña al presionar el icono del ojito en el campo
        etPassword.activarOjito()

        // 2. Validación de campos e inicio de sesión local con Room
        btnLogin.setOnClickListener {
            val correo = etCorreo.text.toString().trim()
            val password = etPassword.text.toString()

            // Validaciones locales antes de procesar
            if (!Validador.correoValido(correo)) {
                etCorreo.error = getString(R.string.err_correo_login)
                return@setOnClickListener
            }
            if (password.isEmpty()) {
                etPassword.error = getString(R.string.err_password_vacia)
                return@setOnClickListener
            }

            // Compara las credenciales ingresadas con el hash SHA-256 + salt guardado en Room
            val usuario = usuarios.login(correo, password)
            if (usuario == null) {
                Toast.makeText(this, getString(R.string.err_login), Toast.LENGTH_SHORT).show()
            } else {
                // Guarda el UUID del usuario autenticado en DataStore de forma asíncrona
                sesion.iniciar(usuario.id)
                startActivity(Intent(this, MainActivity3::class.java))
                finish()
            }
        }

        tvIrRegistro.setOnClickListener {
            startActivity(Intent(this, MainActivity2::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        // Aplica el tema visual activo (Modo Oscuro, Claro o Doom) al reanudar la pantalla
        aplicarTemaConfigurado()
    }
}
