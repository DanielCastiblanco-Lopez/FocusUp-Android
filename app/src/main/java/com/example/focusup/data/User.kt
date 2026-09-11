package com.example.focusup.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Representa una cuenta de usuario registrada en la app, guardada en Room.
 *
 * `password` ahora guarda el HASH (SHA-256 + salt), nunca la contrasena en
 * texto plano — ver PasswordHasher. `passwordSalt` es la sal aleatoria
 * generada por cuenta, necesaria para verificar el login.
 */
@Entity(tableName = "users")
data class User(
    @PrimaryKey
    val email: String,
    val nombres: String,
    val apellidos: String,
    val cedula: String,
    val password: String,
    val passwordSalt: String = "",
    val fechaNacimiento: String
)
