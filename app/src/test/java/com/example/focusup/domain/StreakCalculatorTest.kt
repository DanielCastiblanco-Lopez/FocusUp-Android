package com.example.focusup.domain

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

/** Pruebas unitarias (JVM, sin emulador) de la regla de la racha. */
class StreakCalculatorTest {

    private val hoy = LocalDate.of(2026, 3, 11)

    @Test
    fun primeraActividad_iniciaLaRachaEnUno() {
        assertEquals(1, StreakCalculator.afterMarking(null, 0, hoy))
    }

    @Test
    fun marcarDosVecesElMismoDia_noSumaDeMas() {
        assertEquals(4, StreakCalculator.afterMarking(hoy, 4, hoy))
    }

    @Test
    fun siElUltimoDiaActivoFueAyer_laRachaSube() {
        assertEquals(5, StreakCalculator.afterMarking(hoy.minusDays(1), 4, hoy))
    }

    @Test
    fun siPasoMasDeUnDiaSinActividad_laRachaReiniciaEnUno() {
        assertEquals(1, StreakCalculator.afterMarking(hoy.minusDays(2), 9, hoy))
    }

    @Test
    fun laRachaContinuaAlCruzarElFinDeAnio() {
        val ultimo = LocalDate.of(2025, 12, 31)
        val primeroDeEnero = LocalDate.of(2026, 1, 1)
        assertEquals(6, StreakCalculator.afterMarking(ultimo, 5, primeroDeEnero))
    }

    @Test
    fun rachaVigente_sinActividadPrevia_esCero() {
        assertEquals(0, StreakCalculator.currentValid(null, 0, hoy))
    }

    @Test
    fun rachaVigente_siElUltimoDiaFueHoyOAyer_seConserva() {
        assertEquals(3, StreakCalculator.currentValid(hoy, 3, hoy))
        assertEquals(3, StreakCalculator.currentValid(hoy.minusDays(1), 3, hoy))
    }

    @Test
    fun rachaVigente_siPasaronDosDias_seRompe() {
        assertEquals(0, StreakCalculator.currentValid(hoy.minusDays(2), 3, hoy))
    }
}
