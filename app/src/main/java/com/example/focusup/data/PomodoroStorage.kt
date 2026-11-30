package com.example.focusup.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import com.example.focusup.domain.StatsCalculator
import java.time.LocalDate

/**
 * Guarda y lee las sesiones Pomodoro completadas, en SharedPreferences como JSON.
 * Incluye funciones para filtrar por periodo (semana actual, mes actual, o todo).
 */
object PomodoroStorage {

    private const val PREFS_NAME = "focusup_prefs"
    private const val KEY_SESSIONS = "pomodoro_sessions_json"

    enum class Period { WEEK, MONTH, ALL }

    fun getSessions(context: Context): MutableList<PomodoroSession> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_SESSIONS, null) ?: return mutableListOf()

        val list = mutableListOf<PomodoroSession>()
        val array = JSONArray(json)
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            list.add(
                PomodoroSession(
                    id = obj.getLong("id"),
                    taskName = obj.getString("taskName"),
                    minutes = obj.getInt("minutes"),
                    dateLabel = obj.getString("dateLabel"),
                    dayOfWeek = obj.getInt("dayOfWeek"),
                    timestamp = obj.getLong("timestamp")
                )
            )
        }
        return list
    }

    private fun saveSessions(context: Context, sessions: List<PomodoroSession>) {
        val array = JSONArray()
        for (s in sessions) {
            val obj = JSONObject()
            obj.put("id", s.id)
            obj.put("taskName", s.taskName)
            obj.put("minutes", s.minutes)
            obj.put("dateLabel", s.dateLabel)
            obj.put("dayOfWeek", s.dayOfWeek)
            obj.put("timestamp", s.timestamp)
            array.put(obj)
        }
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_SESSIONS, array.toString()).apply()
    }

    fun addSession(context: Context, session: PomodoroSession) {
        val sessions = getSessions(context)
        sessions.add(0, session)
        saveSessions(context, sessions)
    }

    // ===================== Periodos y metricas =====================
    // Los calculos viven en StatsCalculator (logica pura, probada con JUnit);
    // este objeto solo lee las sesiones guardadas y las pasa al calculador.

    private fun fromOf(period: Period): LocalDate? = when (period) {
        Period.WEEK -> StatsCalculator.weekStart(LocalDate.now())
        Period.MONTH -> StatsCalculator.monthStart(LocalDate.now())
        Period.ALL -> null
    }

    /** Filtra las sesiones segun el periodo solicitado */
    fun getSessionsForPeriod(context: Context, period: Period): List<PomodoroSession> =
        StatsCalculator.filterFrom(getSessions(context), fromOf(period))

    fun getTotalMinutesForPeriod(context: Context, period: Period): Int =
        StatsCalculator.totalMinutes(getSessionsForPeriod(context, period))

    fun getSessionCountForPeriod(context: Context, period: Period): Int =
        getSessionsForPeriod(context, period).size

    fun getTotalMinutes(context: Context): Int = getTotalMinutesForPeriod(context, Period.ALL)

    fun getMinutesToday(context: Context): Int =
        StatsCalculator.minutesOn(getSessions(context), LocalDate.now())

    fun getSessionCount(context: Context): Int = getSessionCountForPeriod(context, Period.ALL)

    /**
     * Minutos estudiados por dia, para la semana actual (Lunes a Domingo).
     * La clave es Calendar.DAY_OF_WEEK (1=Domingo .. 7=Sabado)
     */
    fun getMinutesByDayOfWeek(context: Context): Map<Int, Int> {
        val result = mutableMapOf<Int, Int>()
        for (s in getSessionsForPeriod(context, Period.WEEK)) {
            result[s.dayOfWeek] = (result[s.dayOfWeek] ?: 0) + s.minutes
        }
        return result
    }

    fun getTotalDaysStudied(context: Context): Int = StatsCalculator.daysStudied(getSessions(context))

    fun getAverageMinutesPerDay(context: Context): Int =
        StatsCalculator.averageMinutesPerDay(getSessions(context))

    fun getRecordMinutesInADay(context: Context): Int =
        StatsCalculator.recordMinutesInADay(getSessions(context))

    fun getBestWeekMinutes(context: Context): Int = StatsCalculator.bestWeekMinutes(getSessions(context))
}
