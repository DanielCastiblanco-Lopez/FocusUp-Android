package com.example.focusup.domain

import com.example.focusup.data.PomodoroSession
import java.time.LocalDate
import java.time.ZoneOffset
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Pruebas unitarias (JVM, sin emulador) de las estadisticas de Pomodoro.
 * "Hoy" es el miercoles 11 de marzo de 2026; la semana va del lunes 9 al domingo 15.
 */
class StatsCalculatorTest {

    private val zona = ZoneOffset.UTC
    private val hoy = LocalDate.of(2026, 3, 11)

    private fun sesion(dia: LocalDate, minutos: Int) = PomodoroSession(
        id = 0, taskName = "t", minutes = minutos, dateLabel = "", dayOfWeek = 1,
        timestamp = dia.atTime(10, 0).toInstant(ZoneOffset.UTC).toEpochMilli()
    )

    // lunes 20, miercoles 30+10, domingo anterior 99, febrero 40
    private val sesiones = listOf(
        sesion(LocalDate.of(2026, 3, 9), 20),
        sesion(LocalDate.of(2026, 3, 11), 30),
        sesion(LocalDate.of(2026, 3, 11), 10),
        sesion(LocalDate.of(2026, 3, 8), 99),
        sesion(LocalDate.of(2026, 2, 20), 40)
    )

    @Test
    fun weekStart_devuelveElLunesDeLaSemana() {
        assertEquals(LocalDate.of(2026, 3, 9), StatsCalculator.weekStart(hoy))
        assertEquals(LocalDate.of(2026, 3, 9), StatsCalculator.weekStart(LocalDate.of(2026, 3, 15))) // domingo
        assertEquals(LocalDate.of(2026, 3, 2), StatsCalculator.weekStart(LocalDate.of(2026, 3, 8)))  // domingo anterior
    }

    @Test
    fun filtroSemana_incluyeDesdeElLunes() {
        val semana = StatsCalculator.filterFrom(sesiones, StatsCalculator.weekStart(hoy), zona)
        assertEquals(3, semana.size)
        assertEquals(60, StatsCalculator.totalMinutes(semana))
    }

    @Test
    fun filtroMes_incluyeDesdeElDiaUno() {
        val mes = StatsCalculator.filterFrom(sesiones, StatsCalculator.monthStart(hoy), zona)
        assertEquals(4, mes.size)
        assertEquals(159, StatsCalculator.totalMinutes(mes))
    }

    @Test
    fun filtroTotal_conFromNulo_devuelveTodo() {
        assertEquals(5, StatsCalculator.filterFrom(sesiones, null, zona).size)
    }

    @Test
    fun minutosDeHoy_sumaLasSesionesDelDia() {
        assertEquals(40, StatsCalculator.minutesOn(sesiones, hoy, zona))
    }

    @Test
    fun diasEstudiados_cuentaDiasDistintos() {
        assertEquals(4, StatsCalculator.daysStudied(sesiones, zona))
    }

    @Test
    fun promedioPorDia_esPorDiaConActividad() {
        // 199 minutos / 4 dias = 49
        assertEquals(49, StatsCalculator.averageMinutesPerDay(sesiones, zona))
    }

    @Test
    fun recordEnUnDia_esElMayorTotalDiario() {
        assertEquals(99, StatsCalculator.recordMinutesInADay(sesiones, zona))
    }

    @Test
    fun mejorSemana_eligeLaSemanaConMasMinutos() {
        // semana del 2 mar: 99; semana del 9 mar: 60; semana del 16 feb: 40
        assertEquals(99, StatsCalculator.bestWeekMinutes(sesiones, zona))
    }

    @Test
    fun mejorSemana_unaSemanaQueCruzaElFinDeAnioNoSeParte() {
        val cruzada = listOf(
            sesion(LocalDate.of(2025, 12, 29), 30), // lunes
            sesion(LocalDate.of(2026, 1, 1), 40)    // jueves de la misma semana
        )
        assertEquals(70, StatsCalculator.bestWeekMinutes(cruzada, zona))
    }

    @Test
    fun sinSesiones_todoEsCero() {
        val vacia = emptyList<PomodoroSession>()
        assertEquals(0, StatsCalculator.totalMinutes(vacia))
        assertEquals(0, StatsCalculator.daysStudied(vacia, zona))
        assertEquals(0, StatsCalculator.averageMinutesPerDay(vacia, zona))
        assertEquals(0, StatsCalculator.recordMinutesInADay(vacia, zona))
        assertEquals(0, StatsCalculator.bestWeekMinutes(vacia, zona))
    }
}
