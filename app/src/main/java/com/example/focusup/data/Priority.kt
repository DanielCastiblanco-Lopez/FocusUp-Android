package com.example.focusup.data

import androidx.annotation.ColorRes
import com.example.focusup.R

/**
 * Antes el mapeo "Alta/Media/Baja" -> color estaba repetido, con los mismos
 * valores hex escritos a mano, en TaskAdapter, DashboardActivity y dos
 * lugares de HomeActivity. Si alguien cambiaba un color ahi, era facil que
 * se le olvidara actualizar los otros tres. Este enum es la unica fuente de
 * verdad; los colores en si ya existian en colors.xml (priority_high/medium/low),
 * solo que el codigo Kotlin no los estaba usando.
 *
 * La columna `priority` en Room se sigue guardando como String (ver Task.kt)
 * para no tener que escribir un TypeConverter ni otra migracion de esquema;
 * `label` es exactamente el texto que ya se guarda y se muestra hoy.
 */
enum class Priority(val label: String, @ColorRes val colorRes: Int) {
    ALTA("Alta", R.color.priority_high),
    MEDIA("Media", R.color.priority_medium),
    BAJA("Baja", R.color.priority_low);

    companion object {
        fun fromLabel(label: String): Priority =
            entries.firstOrNull { it.label == label } ?: BAJA
    }
}
