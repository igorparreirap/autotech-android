package com.autotech.android.domain

import java.text.Normalizer
import java.util.Locale

// #TCC combustivel / tipos
enum class FuelType(val label: String, val hint: String) {
    FLEX("Flex", "Etanol e gasolina"),
    GASOLINE("Gasolina", "Só gasolina"),
    DIESEL("Diesel", "Diesel S10 ou S500"),
    HYBRID("Híbrido", "Combustão + elétrico");

    companion object {
        fun from(raw: String?): FuelType? {
            if (raw.isNullOrBlank()) return null
            entries.firstOrNull { it.name == raw.trim() }?.let { return it }
            val s = Normalizer.normalize(raw, Normalizer.Form.NFD)
                .replace(Regex("\\p{M}+"), "")
                .uppercase(Locale.ROOT)
            val ethanol = "ALCOOL" in s || "ETANOL" in s
            val gasoline = "GASOLINA" in s
            return when {
                "DIESEL" in s -> DIESEL
                "HIBRID" in s || ("ELETRIC" in s && (gasoline || ethanol || "FLEX" in s)) -> HYBRID
                "FLEX" in s || (ethanol && gasoline) -> FLEX
                gasoline -> GASOLINE
                else -> null
            }
        }
    }
}
