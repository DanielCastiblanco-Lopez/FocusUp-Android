package com.example.focusup.data

import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Reemplaza el guardado de contrasenas en texto plano.
 *
 * Genera una sal aleatoria por usuario y guarda solo el hash SHA-256 de
 * "sal + contrasena". Nunca se guarda ni se compara la contrasena original.
 *
 * NOTA: para un backend real en produccion se recomendaria BCrypt/Argon2
 * (mas lentos a proposito, resistentes a fuerza bruta). SHA-256 con sal ya
 * es una mejora enorme frente a texto plano y es suficiente para un
 * proyecto academico local sin servidor.
 */
object PasswordHasher {

    fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun hash(password: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest((salt + password).toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    fun matches(password: String, salt: String, expectedHash: String): Boolean =
        hash(password, salt) == expectedHash
}
