package com.example.todoapp

import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.example.todoapp.data.TareaEntity
import com.example.todoapp.logic.BiometricAuthHelper
import com.example.todoapp.logic.Etiquetas
import com.example.todoapp.logic.SessionManager
import com.example.todoapp.logic.ShakeDetector
import com.example.todoapp.logic.TareaRepository
import com.example.todoapp.logic.aplicarTemaConfigurado
import com.example.todoapp.logic.irALogin
import com.example.todoapp.logic.obtenerEstiloTarjetaTarea
import kotlinx.coroutines.launch

// PANTALLA PRINCIPAL DE LISTA DE TAREAS
// Criterio de la Rúbrica: CRUD completo de tareas, Sensores (Acelerómetro y Huella) y Asincronía con Corrutinas
class MainActivity3 : AppCompatActivity() {

    private lateinit var tareasRepo: TareaRepository
    private lateinit var adapter: ArrayAdapter<String>
    private lateinit var etBuscar: EditText
    private lateinit var spFiltro: Spinner
    private lateinit var spOrden: Spinner
    private lateinit var tvContador: TextView
    private lateinit var shakeDetector: ShakeDetector
    private var usuarioId = ""
    private var tareas: List<TareaEntity> = emptyList()
    private val textos = mutableListOf<String>()
    private var yaAutenticadoFiltroCritica = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 1. Verificación de sesión: Si no hay usuario autenticado, redirige al Login
        usuarioId = SessionManager(this).usuarioActual()
        if (usuarioId.isEmpty()) {
            irALogin()
            return
        }

        enableEdgeToEdge()
        setContentView(R.layout.activity_main3)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left + 24, bars.top + 16, bars.right + 24, bars.bottom + 16)
            insets
        }

        // 2. SENSOR 1: Acelerómetro (ShakeDetector)
        // ¿Por qué aquí?: Al agitar el celular, despliega el diálogo de confirmación para completar una tarea
        shakeDetector = ShakeDetector(this) {
            showShakeConfirmation()
        }

        tareasRepo = TareaRepository(this)
        tvContador = findViewById(R.id.tvContador)
        etBuscar = findViewById(R.id.etBuscar)
        spFiltro = findViewById(R.id.spFiltro)
        spOrden = findViewById(R.id.spOrden)
        val lvTareas = findViewById<ListView>(R.id.lvTareas)
        val btnNueva = findViewById<Button>(R.id.btnNueva)
        val tvAjustes = findViewById<TextView>(R.id.tvAjustes)

        // Carga los Spinners de Filtro y Orden traduciendo sus nombres
        spFiltro.adapter = ArrayAdapter(
            this, R.layout.spinner_item, Etiquetas.FILTROS.map { Etiquetas.filtro(this, it) }
        )
        spOrden.adapter = ArrayAdapter(
            this, R.layout.spinner_item, Etiquetas.ORDENES.map { Etiquetas.orden(this, it) }
        )

        // Adaptador personalizado para la ListView que aplica el tema y bordes dinámicos a las tarjetas
        adapter = object : ArrayAdapter<String>(this, R.layout.item_tarea, textos) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val v = super.getView(position, convertView, parent) as TextView
                val (cardBg, cardTxt) = obtenerEstiloTarjetaTarea(this@MainActivity3)
                v.setTextColor(cardTxt)
                val shape = GradientDrawable().apply {
                    setColor(cardBg)
                    cornerRadius = 16f
                    setStroke(2, cardTxt)
                }
                v.background = shape
                return v
            }
        }
        lvTareas.adapter = adapter
        lvTareas.emptyView = findViewById(R.id.tvVacio)

        etBuscar.doAfterTextChanged { cargarTareas() }

        // SENSOR 2 / BIOMETRÍA EN FILTRO: Si selecciona el filtro "Crítica", exige huella digital
        spFiltro.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val filtroElegido = Etiquetas.FILTROS[position]
                if (filtroElegido == "Crítica" && !yaAutenticadoFiltroCritica) {
                    BiometricAuthHelper.autenticar(this@MainActivity3) {
                        yaAutenticadoFiltroCritica = true
                        cargarTareas()
                    }
                } else {
                    if (filtroElegido != "Crítica") {
                        yaAutenticadoFiltroCritica = false
                    }
                    cargarTareas()
                }
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        spOrden.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                cargarTareas()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // BIOMETRÍA AL ABRIR TAREA CRÍTICA: Exige huella si la tarea tiene prioridad "Crítica"
        lvTareas.setOnItemClickListener { _, _, position, _ ->
            if (position in tareas.indices) {
                val tarea = tareas[position]
                if (tarea.prioridad == "Crítica") {
                    BiometricAuthHelper.autenticar(this) {
                        mostrarOpciones(tarea)
                    }
                } else {
                    mostrarOpciones(tarea)
                }
            }
        }

        btnNueva.setOnClickListener { startActivity(Intent(this, MainActivity4::class.java)) }
        tvAjustes.setOnClickListener { startActivity(Intent(this, MainActivity5::class.java)) }
    }

    override fun onResume() {
        super.onResume()
        shakeDetector.iniciar() // Activa el sensor de agitar al volver a la pantalla
        aplicarTemaConfigurado()
        if (usuarioId.isNotEmpty()) cargarTareas()
    }

    override fun onPause() {
        super.onPause()
        shakeDetector.detener() // Desactiva el sensor al salir de la pantalla para ahorrar batería
    }

    // Diálogo emergente activado por el movimiento brusco (Sensor 1 Acelerómetro)
    private fun showShakeConfirmation() {
        if (tareas.isEmpty()) {
            Toast.makeText(this, "No hay tareas para completar", Toast.LENGTH_SHORT).show()
            return
        }
        val tareaSeleccionada = tareas.firstOrNull { it.estado != "Completada" } ?: tareas.first()

        AlertDialog.Builder(this)
            .setTitle("¡Movimiento detectado!")
            .setMessage("¿Deseas completar la tarea \"${tareaSeleccionada.titulo}\"?")
            .setPositiveButton("Completar") { _, _ ->
                lifecycleScope.launch {
                    val tareaActualizada = tareaSeleccionada.copy(estado = "Completada")
                    val err = tareasRepo.actualizar(tareaActualizada)
                    if (err != null) {
                        Toast.makeText(this@MainActivity3, err, Toast.LENGTH_SHORT).show()
                    } else {
                        cargarTareas()
                        Toast.makeText(
                            this@MainActivity3,
                            "¡Tarea '${tareaSeleccionada.titulo}' completada!",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    // Carga asíncrona de la lista de tareas comunicándose con la API REST y Room
    private fun cargarTareas() {
        lifecycleScope.launch {
            tareas = tareasRepo.listar(
                usuarioId,
                etBuscar.text.toString(),
                Etiquetas.FILTROS[spFiltro.selectedItemPosition],
                Etiquetas.ORDENES[spOrden.selectedItemPosition]
            )
            textos.clear()
            for (t in tareas) {
                val cat = Etiquetas.categoria(this@MainActivity3, t.categoria)
                val prio = Etiquetas.prioridad(this@MainActivity3, t.prioridad)
                val est = Etiquetas.estado(this@MainActivity3, t.estado)
                textos.add("${t.titulo}\n$cat · $prio · $est")
            }
            adapter.notifyDataSetChanged()
            tvContador.text = resources.getQuantityString(R.plurals.contador_tareas, tareas.size, tareas.size)
        }
    }

    // Diálogo contextual para Cambiar Estado, Editar o Eliminar tareas
    private fun mostrarOpciones(tarea: TareaEntity) {
        val opciones = arrayOf(
            getString(R.string.op_cambiar_estado),
            getString(R.string.op_editar),
            getString(R.string.op_eliminar)
        )
        AlertDialog.Builder(this)
            .setTitle(tarea.titulo)
            .setItems(opciones) { _, cual ->
                when (cual) {
                    0 -> {
                        lifecycleScope.launch {
                            val nuevo = tareasRepo.siguienteEstado(tarea.estado)
                            val err = tareasRepo.actualizar(tarea.copy(estado = nuevo))
                            if (err != null) {
                                Toast.makeText(this@MainActivity3, err, Toast.LENGTH_SHORT).show()
                            } else {
                                cargarTareas()
                                Toast.makeText(
                                    this@MainActivity3,
                                    getString(R.string.toast_estado, Etiquetas.estado(this@MainActivity3, nuevo)),
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                    1 -> {
                        val intent = Intent(this, MainActivity4::class.java)
                        intent.putExtra("tareaId", tarea.id)
                        startActivity(intent)
                    }
                    2 -> confirmarEliminar(tarea)
                }
            }
            .show()
    }

    // Confirmación para eliminar tareas de la API REST y Room
    private fun confirmarEliminar(tarea: TareaEntity) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.eliminar_titulo))
            .setMessage(getString(R.string.eliminar_mensaje, tarea.titulo))
            .setPositiveButton(getString(R.string.op_eliminar)) { _, _ ->
                lifecycleScope.launch {
                    val err = tareasRepo.eliminar(tarea.id, usuarioId)
                    if (err != null) {
                        Toast.makeText(this@MainActivity3, err, Toast.LENGTH_SHORT).show()
                    } else {
                        cargarTareas()
                    }
                }
            }
            .setNegativeButton(getString(R.string.cancelar), null)
            .show()
    }
}
