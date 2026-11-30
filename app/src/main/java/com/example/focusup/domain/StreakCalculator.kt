package com.example.focusup.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Regla de la racha de dias consecutivos con actividad (tarea completada o
 * sesion Pomodoro hecha). Es logica pura: no usa Context ni SharedPreferences,
 * por eso se puede probar con JUnit en la JVM, sin emulador.
 * StreakStorage solo se encarga de guardar y leer los numeros.
 */
object StreakCalculator {

    /**
     * Racha que queda despues de marcar [today] como dia activo.
     * - Ya estaba marcado hoy: no cambia.
     * - El ultimo dia activo fue ayer: la racha sube en 1.
     * - Hubo un salto (o es la primera vez): reinicia en 1.
     */
    fun afterMarking(lastActive: LocalDate?, currentStreak: Int, today: LocalDate): Int = when {
        lastActive == today -> currentStreak
        lastActive != null && ChronoUnit.DAYS.between(lastActive, today) == 1L -> currentStreak + 1
        else -> 1
    }

    /**
     * Racha vigente hoy: la guardada si el ultimo dia activo fue hoy o ayer;
     * 0 si ya paso mas de un dia sin actividad (racha rota) o nunca hubo.
     */
    fun currentValid(lastActive: LocalDate?, storedStreak: Int, today: LocalDate): Int {
        if (lastActive == null) return 0
        val dias = ChronoUnit.DAYS.between(lastActive, today)
        return if (dias == 0L || dias == 1L) storedStreak else 0
    }
}
