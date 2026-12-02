package com.example.todoapp

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.todoapp.data.TareaEntity
import com.example.todoapp.logic.BiometricAuthHelper
import com.example.todoapp.logic.Etiquetas
import com.example.todoapp.logic.NotificacionesHelper
import com.example.todoapp.logic.SessionManager
import com.example.todoapp.logic.TareaRepository
import com.example.todoapp.logic.Validador
import com.example.todoapp.logic.aplicarTemaConfigurado
import com.example.todoapp.logic.irALogin
import kotlinx.coroutines.launch

class MainActivity4 : AppCompatActivity() {

    private var tareaEditar: TareaEntity? = null
    private lateinit var repo: TareaRepository
    private lateinit var btnGuardar: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val usuarioId = SessionManager(this).usuarioActual()
        if (usuarioId.isEmpty()) {
            irALogin()
            return
        }

        enableEdgeToEdge()
        setContentView(R.layout.activity_main4)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left + 24, bars.top + 16, bars.right + 24, bars.bottom + 16)
            insets
        }

        val tvTituloPantalla = findViewById<TextView>(R.id.tvTituloPantalla)
        val etTitulo = findViewById<EditText>(R.id.etTitulo)
        val spPrioridad = findViewById<Spinner>(R.id.spPrioridad)
        val spCategoria = findViewById<Spinner>(R.id.spCategoria)
        val spEstado = findViewById<Spinner>(R.id.spEstado)
        btnGuardar = findViewById(R.id.btnGuardar)
        val tvCancelar = findViewById<TextView>(R.id.tvCancelar)

        repo = TareaRepository(this)

        spPrioridad.adapter = ArrayAdapter(
            this, R.layout.spinner_item, Etiquetas.PRIORIDADES.map { Etiquetas.prioridad(this, it) }
        )
        spCategoria.adapter = ArrayAdapter(
            this, R.layout.spinner_item, Etiquetas.CATEGORIAS.map { Etiquetas.categoria(this, it) }
        )
        spEstado.adapter = ArrayAdapter(
            this, R.layout.spinner_item, Etiquetas.ESTADOS.map { Etiquetas.estado(this, it) }
        )

        val tareaId = intent.getStringExtra("tareaId") ?: ""

        if (tareaId.isNotEmpty()) {
            lifecycleScope.launch {
                tareaEditar = repo.obtener(tareaId, usuarioId)
                if (tareaEditar == null) {
                    Toast.makeText(this@MainActivity4, getString(R.string.msg_tarea_no_encontrada), Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    tvTituloPantalla.text = getString(R.string.editar_tarea_titulo)
                    btnGuardar.text = getString(R.string.btn_guardar_cambios)
                    etTitulo.setText(tareaEditar!!.titulo)
                    spPrioridad.setSelection(Etiquetas.PRIORIDADES.indexOf(tareaEditar!!.prioridad).coerceAtLeast(0))
                    spCategoria.setSelection(Etiquetas.CATEGORIAS.indexOf(tareaEditar!!.categoria).coerceAtLeast(0))
                    spEstado.setSelection(Etiquetas.ESTADOS.indexOf(tareaEditar!!.estado).coerceAtLeast(0))
                }
            }
        }

        btnGuardar.setOnClickListener {
            val titulo = etTitulo.text.toString()
            val error = Validador.validarTarea(this, titulo)
            if (error != null) {
                etTitulo.error = error
                return@setOnClickListener
            }

            val prioridad = Etiquetas.PRIORIDADES[spPrioridad.selectedItemPosition]
            val categoria = Etiquetas.CATEGORIAS[spCategoria.selectedItemPosition]
            val estado = Etiquetas.ESTADOS[spEstado.selectedItemPosition]

            // Si la tarea seleccionada es "Crítica", exige huella digital para poder guardar
            if (prioridad == "Crítica" || tareaEditar?.prioridad == "Crítica") {
                BiometricAuthHelper.autenticar(this) {
                    ejecutarGuardado(usuarioId, titulo, prioridad, categoria, estado)
                }
            } else {
                ejecutarGuardado(usuarioId, titulo, prioridad, categoria, estado)
            }
        }

        tvCancelar.setOnClickListener { finish() }
    }

    private fun ejecutarGuardado(usuarioId: String, titulo: String, prioridad: String, categoria: String, estado: String) {
        lifecycleScope.launch {
            btnGuardar.isEnabled = false
            if (tareaEditar == null) {
                val errCrear = repo.crear(usuarioId, titulo, prioridad, categoria, estado)
                if (errCrear != null) {
                    Toast.makeText(this@MainActivity4, errCrear, Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@MainActivity4, getString(R.string.msg_tarea_guardada), Toast.LENGTH_SHORT).show()
                    NotificacionesHelper.mostrarNotificacion(
                        this@MainActivity4,
                        titulo.trim(),
                        "${Etiquetas.categoria(this@MainActivity4, categoria)} · ${Etiquetas.prioridad(this@MainActivity4, prioridad)}"
                    )
                    finish()
                }
            } else {
                val errActualizar = repo.actualizar(
                    tareaEditar!!.copy(
                        titulo = titulo.trim(),
                        prioridad = prioridad,
                        categoria = categoria,
                        estado = estado
                    )
                )
                if (errActualizar != null) {
                    Toast.makeText(this@MainActivity4, errActualizar, Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this@MainActivity4, getString(R.string.msg_cambios_guardados), Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
            btnGuardar.isEnabled = true
        }
    }

    override fun onResume() {
        super.onResume()
        aplicarTemaConfigurado()
    }
}
