package com.example.focusup.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Prueba unitaria pura (corre en la JVM, sin emulador) sobre el hashing de contrasenas. */
class PasswordHasherTest {

    @Test
    fun mismaContrasenaYSal_produceElMismoHash() {
        val salt = PasswordHasher.generateSalt()
        val hash1 = PasswordHasher.hash("miClave123", salt)
        val hash2 = PasswordHasher.hash("miClave123", salt)
        assertEquals(hash1, hash2)
    }

    @Test
    fun contrasenaNuncaSeGuardaEnTextoPlano() {
        val salt = PasswordHasher.generateSalt()
        val hash = PasswordHasher.hash("superSecreta", salt)
        assertNotEquals("superSecreta", hash)
    }

    @Test
    fun matches_devuelveTrueConLaContrasenaCorrecta() {
        val salt = PasswordHasher.generateSalt()
        val hash = PasswordHasher.hash("claveCorrecta", salt)
        assertTrue(PasswordHasher.matches("claveCorrecta", salt, hash))
    }

    @Test
    fun matches_devuelveFalseConLaContrasenaIncorrecta() {
        val salt = PasswordHasher.generateSalt()
        val hash = PasswordHasher.hash("claveCorrecta", salt)
        assertFalse(PasswordHasher.matches("claveIncorrecta", salt, hash))
    }

    @Test
    fun dosSalesDistintas_producenHashesDistintosParaLaMismaContrasena() {
        val salt1 = PasswordHasher.generateSalt()
        val salt2 = PasswordHasher.generateSalt()
        assertNotEquals(salt1, salt2)
        assertNotEquals(PasswordHasher.hash("igual", salt1), PasswordHasher.hash("igual", salt2))
    }
}
