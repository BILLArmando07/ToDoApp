package com.example.todoapp.logic

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.sqrt

// SENSOR 1: ACELERÓMETRO FÍSICO (`Sensor.TYPE_ACCELEROMETER`)
// Implementa SensorEventListener para recibir las aceleraciones del hardware del teléfono en los tres ejes (X, Y, Z).
// ¿Por qué se calcula la fuerza G?: Para detectar una sacudida real evitando falsos positivos cuando el usuario sólo camina o mueve despacio el celular.
class ShakeDetector(context: Context, private val onShake: () -> Unit) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val acelerometro: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private var ultimoTiempoShake: Long = 0

    // Registra la escucha del sensor de aceleración
    fun iniciar() {
        acelerometro?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    // Desregistra la escucha del sensor
    // ¿Por qué es crítico desregistrarlo?: Si no se remueve en onPause(), el sensor seguirá consumiendo batería en segundo plano.
    fun detener() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null || event.sensor.type != Sensor.TYPE_ACCELEROMETER) return

        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        // Normalizamos los valores dividiendo entre la constante de gravedad de la Tierra (9.81 m/s²)
        val gX = x / SensorManager.GRAVITY_EARTH
        val gY = y / SensorManager.GRAVITY_EARTH
        val gZ = z / SensorManager.GRAVITY_EARTH

        // Calculamos el vector de la fuerza G tridimensional mediante la raíz cuadrada de la suma de sus cuadrados
        val gForce = sqrt((gX * gX + gY * gY + gZ * gZ).toDouble()).toFloat()

        // Si la fuerza G supera 2.2 y ha transcurrido al menos 1.2 segundos desde la última sacudida, dispara la acción
        if (gForce > 2.2f) {
            val ahora = System.currentTimeMillis()
            if (ahora - ultimoTiempoShake > 1200) {
                ultimoTiempoShake = ahora
                onShake() // Ejecuta el lambda de confirmación de completar tarea
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}
