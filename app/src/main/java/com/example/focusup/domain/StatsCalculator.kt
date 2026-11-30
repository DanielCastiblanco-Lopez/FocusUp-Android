package com.example.focusup.domain

import com.example.focusup.data.PomodoroSession
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

/**
 * Calculos de estadisticas sobre una lista de sesiones Pomodoro.
 * Logica pura (sin Context ni SharedPreferences): se prueba en la JVM.
 *
 * Las semanas empiezan el lunes. Agrupar por "lunes de la semana" evita el
 * error de agrupar por numero de semana del año, que parte en dos la semana
 * que cruza el 31 de diciembre.
 */
object StatsCalculator {

    fun dateOf(timestamp: Long, zone: ZoneId = ZoneId.systemDefault()): LocalDate =
        Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()

    /** Lunes de la semana a la que pertenece [date]. */
    fun weekStart(date: LocalDate): LocalDate =
        date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

    /** Dia 1 del mes de [date]. */
    fun monthStart(date: LocalDate): LocalDate = date.withDayOfMonth(1)

    /** Sesiones desde [from] (inclusive). Si [from] es null, devuelve todas. */
    fun filterFrom(
        sessions: List<PomodoroSession>,
        from: LocalDate?,
        zone: ZoneId = ZoneId.systemDefault()
    ): List<PomodoroSession> =
        if (from == null) sessions
        else sessions.filter { !dateOf(it.timestamp, zone).isBefore(from) }

    fun totalMinutes(sessions: List<PomodoroSession>): Int = sessions.sumOf { it.minutes }

    fun minutesOn(
        sessions: List<PomodoroSession>,
        day: LocalDate,
        zone: ZoneId = ZoneId.systemDefault()
    ): Int = sessions.filter { dateOf(it.timestamp, zone) == day }.sumOf { it.minutes }

    private fun minutesByDate(sessions: List<PomodoroSession>, zone: ZoneId): Map<LocalDate, Int> =
        sessions.groupBy { dateOf(it.timestamp, zone) }
            .mapValues { entry -> entry.value.sumOf { it.minutes } }

    /** Dias distintos con al menos una sesion. */
    fun daysStudied(sessions: List<PomodoroSession>, zone: ZoneId = ZoneId.systemDefault()): Int =
        minutesByDate(sessions, zone).size

    /** Promedio de minutos por dia con actividad (no por dia calendario). */
    fun averageMinutesPerDay(sessions: List<PomodoroSession>, zone: ZoneId = ZoneId.systemDefault()): Int {
        val dias = daysStudied(sessions, zone)
        return if (dias > 0) totalMinutes(sessions) / dias else 0
    }

    /** Record de minutos estudiados en un solo dia. */
    fun recordMinutesInADay(sessions: List<PomodoroSession>, zone: ZoneId = ZoneId.systemDefault()): Int =
        minutesByDate(sessions, zone).values.maxOrNull() ?: 0

    /** Minutos de la semana (lunes a domingo) mas productiva de toda la historia. */
    fun bestWeekMinutes(sessions: List<PomodoroSession>, zone: ZoneId = ZoneId.systemDefault()): Int =
        minutesByDate(sessions, zone).entries
            .groupBy { weekStart(it.key) }
            .values
            .maxOfOrNull { dias -> dias.sumOf { it.value } } ?: 0
}
