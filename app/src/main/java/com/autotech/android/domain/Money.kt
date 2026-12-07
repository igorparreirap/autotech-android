package com.autotech.android.domain

import java.math.BigDecimal
import java.math.RoundingMode

// #TCC dinheiro / centavos / arredondamento
object Money {

    fun parseCents(raw: String?): Long? {
        var s = raw?.trim()?.removePrefix("R$")?.trim()?.replace(" ", "") ?: return null
        if (s.isEmpty()) return null
        s = when {
            s.contains(',') -> s.replace(".", "").replace(',', '.')
            s.count { it == '.' } == 1 && s.substringAfter('.').length == 3 -> s.replace(".", "")
            s.count { it == '.' } > 1 -> s.replace(".", "")
            else -> s
        }
        val value = s.toBigDecimalOrNull() ?: return null
        if (value.signum() < 0) return null
        return value.setScale(2, RoundingMode.HALF_UP).movePointRight(2).longValueExact()
    }

    fun toReais(cents: Long): BigDecimal = BigDecimal.valueOf(cents, 2)

    fun fromReais(reais: Double): Long = BigDecimal.valueOf(reais).setScale(2, RoundingMode.HALF_UP).movePointRight(2).toLong()
}
