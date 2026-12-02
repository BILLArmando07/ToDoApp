package com.example.todoapp.logic

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.sqrt

// Detector de movimiento al agitar el celular utilizando el sensor de Acelerómetro.
// Cuando detecta un movimiento brusco (fuerza G > 2.2), ejecuta el bloque lambda "onShake".
class ShakeDetector(context: Context, private val onShake: () -> Unit) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val acelerometro: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private var ultimoTiempoShake: Long = 0

    fun iniciar() {
        acelerometro?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    fun detener() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null || event.sensor.type != Sensor.TYPE_ACCELEROMETER) return

        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]

        // Normalizamos los valores según la gravedad terrestre (9.81 m/s²)
        val gX = x / SensorManager.GRAVITY_EARTH
        val gY = y / SensorManager.GRAVITY_EARTH
        val gZ = z / SensorManager.GRAVITY_EARTH

        // Fuerza G total resultante
        val gForce = sqrt((gX * gX + gY * gY + gZ * gZ).toDouble()).toFloat()

        // Umbral de movimiento: Si supera 2.2 Gs y pasó al menos 1.2 segundos desde la última sacudida
        if (gForce > 2.2f) {
            val ahora = System.currentTimeMillis()
            if (ahora - ultimoTiempoShake > 1200) {
                ultimoTiempoShake = ahora
                onShake()
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}
