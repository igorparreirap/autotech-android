package com.autotech.android.domain

import kotlin.math.abs

// #TCC comparador de combustivel / etanol ou gasolina / regra dos 70% / RN-06
object FuelComparison {

    const val ETHANOL_LIMIT = 0.70

    enum class Verdict { ETHANOL, GASOLINE, EQUIVALENT }

    data class Result(
        val verdict: Verdict,
        val ratio: Double,
        val maxEthanolPrice: Double
    )

    fun compare(gasolinePrice: Double?, ethanolPrice: Double?): Result? {
        val g = gasolinePrice?.takeIf { it > 0 } ?: return null
        val e = ethanolPrice?.takeIf { it > 0 } ?: return null
        val ratio = e / g
        val verdict = when {
            abs(ratio - ETHANOL_LIMIT) < 0.0005 -> Verdict.EQUIVALENT
            ratio < ETHANOL_LIMIT -> Verdict.ETHANOL
            else -> Verdict.GASOLINE
        }
        return Result(verdict, ratio, g * ETHANOL_LIMIT)
    }
}
