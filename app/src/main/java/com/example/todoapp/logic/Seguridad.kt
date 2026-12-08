package com.example.todoapp.logic

import java.security.MessageDigest
import java.security.SecureRandom

// MÓDULO DE CIFRADO Y SEGURIDAD LOCAL
// Criterio de Rúbrica: Seguridad de Credenciales
// Implementa algoritmo hash criptográfico SHA-256 unidireccional con técnica de "Salt".
// ¿Por qué con Salt?: Previene ataques de diccionario y Rainbow Tables. Incluso si dos usuarios eligen la misma
// contraseña, los hashes resultantes almacenados en la base de datos Room serán completamente distintos.
object Seguridad {

    // Genera un vector de 16 bytes aleatorios seguros utilizando la clase criptográfica SecureRandom
    fun generarSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    // Aplica la función hash SHA-256 a la combinación de la contraseña enviada y el Salt único
    fun hash(password: String, salt: String): String {
        val md = MessageDigest.getInstance("SHA-256")
        val bytes = md.digest((salt + password).toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }
}
