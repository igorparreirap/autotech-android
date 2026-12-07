package com.autotech.android.domain

import java.util.Locale

// #TCC placa / validar / mercosul
object PlateRules {

    private val PLATE_REGEX = Regex("^[A-Z]{3}[0-9][A-Z0-9][0-9]{2}$")

    fun normalize(raw: String): String =
        raw.uppercase(Locale.ROOT).filter { it in 'A'..'Z' || it in '0'..'9' }

    fun isValid(raw: String): Boolean = PLATE_REGEX.matches(normalize(raw))
}
