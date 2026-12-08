package com.example.todoapp.logic

import android.widget.Toast
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.example.todoapp.R

// SENSOR 2: BIOMETRÍA / HUELLA DIGITAL (`BiometricPrompt`)
// Maneja la autenticación por huella digital o PIN del sistema operativo para proteger el acceso a tareas con prioridad "Crítica".
object BiometricAuthHelper {

    fun autenticar(
        activity: FragmentActivity,
        titulo: String = activity.getString(R.string.bio_titulo),
        subtitulo: String = activity.getString(R.string.bio_subtitulo),
        onExito: () -> Unit
    ) {
        // 1. Verificación de disponibilidad de hardware o huellas registradas
        val biometricManager = BiometricManager.from(activity)
        val canAuthenticate = biometricManager.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
        )

        // ¿Por qué esta validación?: Si el celular no tiene lector de huella o el usuario no tiene ninguna registrada,
        // permite el acceso directo (fallback seguro) para evitar que la aplicación quede bloqueada para siempre.
        if (canAuthenticate != BiometricManager.BIOMETRIC_SUCCESS) {
            onExito()
            return
        }

        // 2. Creación del prompt nativo de autenticación
        val executor = ContextCompat.getMainExecutor(activity)
        val biometricPrompt = BiometricPrompt(
            activity,
            executor,
            object : BiometricPrompt.AuthenticationCallback() {
                // Se invoca únicamente si el usuario coloca la huella registrada correctamente
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    onExito()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    Toast.makeText(
                        activity,
                        "${activity.getString(R.string.msg_biometria_cancelada)}: $errString",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                    Toast.makeText(
                        activity,
                        activity.getString(R.string.msg_biometria_cancelada),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )

        // Configuración de la ventana emergente que le pide la huella o PIN al usuario
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(titulo)
            .setSubtitle(subtitulo)
            .setAllowedAuthenticators(
                BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
            )
            .build()

        biometricPrompt.authenticate(promptInfo)
    }
}
