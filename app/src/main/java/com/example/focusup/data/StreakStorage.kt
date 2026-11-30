package com.example.focusup.data

import android.content.Context
import com.example.focusup.domain.StreakCalculator
import java.time.LocalDate

/**
 * Calcula y guarda la racha de dias consecutivos con actividad
 * (al menos una tarea completada o una sesion Pomodoro hecha ese dia).
 */
object StreakStorage {

    private const val PREFS_NAME = "focusup_prefs"
    private const val KEY_LAST_ACTIVE_DAY = "streak_last_active_day"   // dia del año (1-366)
    private const val KEY_LAST_ACTIVE_YEAR = "streak_last_active_year"
    private const val KEY_CURRENT_STREAK = "streak_current_count"
    private const val KEY_MAX_STREAK = "streak_max_count"

    /** Ultimo dia activo guardado, o null si nunca se ha marcado. */
    private fun lastActive(prefs: android.content.SharedPreferences): LocalDate? {
        val day = prefs.getInt(KEY_LAST_ACTIVE_DAY, -1)
        val year = prefs.getInt(KEY_LAST_ACTIVE_YEAR, -1)
        return if (day == -1 || year == -1) null else LocalDate.ofYearDay(year, day)
    }

    /**
     * Marca el dia de hoy como activo. La regla (sigue, se mantiene o se
     * reinicia) vive en StreakCalculator; aqui solo se lee y se guarda.
     * Llamar esto cada vez que se completa una tarea o una sesion Pomodoro.
     */
    fun markActiveToday(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val today = LocalDate.now()
        val last = lastActive(prefs)
        if (last == today) return // ya se marco hoy

        val nuevaRacha = StreakCalculator.afterMarking(last, prefs.getInt(KEY_CURRENT_STREAK, 0), today)
        val rachaMaxima = maxOf(prefs.getInt(KEY_MAX_STREAK, 0), nuevaRacha)

        prefs.edit()
            .putInt(KEY_LAST_ACTIVE_DAY, today.dayOfYear)
            .putInt(KEY_LAST_ACTIVE_YEAR, today.year)
            .putInt(KEY_CURRENT_STREAK, nuevaRacha)
            .putInt(KEY_MAX_STREAK, rachaMaxima)
            .apply()
    }

    /** Devuelve la racha mas larga que el usuario ha logrado alguna vez */
    fun getMaxStreak(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return maxOf(prefs.getInt(KEY_MAX_STREAK, 0), getCurrentStreak(context))
    }

    /** Racha vigente hoy (0 si se rompio). */
    fun getCurrentStreak(context: Context): Int {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return StreakCalculator.currentValid(
            lastActive(prefs), prefs.getInt(KEY_CURRENT_STREAK, 0), LocalDate.now()
        )
    }
}
