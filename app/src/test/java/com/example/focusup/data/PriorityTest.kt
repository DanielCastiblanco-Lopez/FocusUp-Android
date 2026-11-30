package com.example.focusup.data

import com.example.focusup.R
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Prueba unitaria pura (corre en la JVM, sin emulador) sobre el mapeo
 * prioridad->color que antes estaba duplicado (con los mismos valores hex
 * escritos a mano) en TaskAdapter, DashboardActivity y HomeActivity.
 */
class PriorityTest {

    @Test
    fun fromLabel_reconoceLasTresPrioridadesValidas() {
        assertEquals(Priority.ALTA, Priority.fromLabel("Alta"))
        assertEquals(Priority.MEDIA, Priority.fromLabel("Media"))
        assertEquals(Priority.BAJA, Priority.fromLabel("Baja"))
    }

    @Test
    fun fromLabel_conTextoDesconocido_caeEnBajaPorDefecto() {
        // Antes, un `when` sin la rama "Alta"/"Media" explicita caia en el
        // `else`, que siempre pintaba de color "Baja". Este test deja ese
        // comportamiento por defecto explicito y protegido.
        assertEquals(Priority.BAJA, Priority.fromLabel("texto-que-no-existe"))
        assertEquals(Priority.BAJA, Priority.fromLabel(""))
    }

    @Test
    fun cadaPrioridad_tieneUnColorDeRecursoDistinto() {
        val colores = Priority.entries.map { it.colorRes }
        assertEquals(colores.distinct().size, colores.size)
    }

    @Test
    fun colorResDeAltaEsPriorityHigh() {
        // Regresion puntual: que el mapeo siga apuntando al recurso correcto
        // de colors.xml y no a un hex suelto otra vez.
        assertEquals(R.color.priority_high, Priority.ALTA.colorRes)
        assertEquals(R.color.priority_medium, Priority.MEDIA.colorRes)
        assertEquals(R.color.priority_low, Priority.BAJA.colorRes)
    }
}
