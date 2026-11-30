package com.example.focusup.domain

import com.example.focusup.data.Task
import org.junit.Assert.assertEquals
import org.junit.Test

/** Pruebas unitarias (JVM, sin emulador) del filtro de tareas y del conteo de completadas. */
class TaskFilterTest {

    private fun tarea(titulo: String, hecha: Boolean, cerradaEn: Long = 0L) = Task(
        title = titulo, deadline = "", priority = "Media", isDone = hecha, completedAtMillis = cerradaEn
    )

    private val tareas = listOf(
        tarea("A", false),
        tarea("B", true, 1_000L),
        tarea("C", true, 5_000L),
        tarea("D", false)
    )

    @Test
    fun filtroTodas_devuelveTodo() {
        assertEquals(4, TaskFilter.apply(tareas, TaskFilter.ALL).size)
    }

    @Test
    fun filtroPendientes_soloLasNoCompletadas() {
        assertEquals(listOf("A", "D"), TaskFilter.apply(tareas, TaskFilter.PENDING).map { it.title })
    }

    @Test
    fun filtroCompletadas_soloLasCompletadas() {
        assertEquals(listOf("B", "C"), TaskFilter.apply(tareas, TaskFilter.COMPLETED).map { it.title })
    }

    @Test
    fun filtroDesconocido_seComportaComoTodas() {
        assertEquals(4, TaskFilter.apply(tareas, "otro").size)
    }

    @Test
    fun completadasDesde_cuentaSoloLasCerradasEnElPeriodo() {
        assertEquals(1, TaskFilter.completedSince(tareas, 2_000L))
        assertEquals(2, TaskFilter.completedSince(tareas, 0L))
    }

    @Test
    fun completadasDesde_ignoraCompletadasSinFechaDeCierre() {
        val sinFecha = listOf(tarea("X", true, 0L))
        assertEquals(0, TaskFilter.completedSince(sinFecha, 0L))
    }
}
