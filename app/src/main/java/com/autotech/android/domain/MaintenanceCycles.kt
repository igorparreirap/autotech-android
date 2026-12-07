package com.autotech.android.domain

import java.util.Calendar

data class CycleInput(
    val itemKey: String,
    val intervalKm: Int?,
    val intervalMonths: Int?,
    val serviceKm: Long,
    val serviceDateMillis: Long
)

data class CycleStatus(
    val itemKey: String,
    val label: String,
    val usedFraction: Float,
    val kmLeft: Long?,
    val daysLeft: Long?,
    val startKm: Long,
    val endKm: Long?,
    val trigger: Trigger
) {
    enum class Trigger { KM, TIME }

    val overdue: Boolean get() = usedFraction >= 1f

    val soon: Boolean get() = usedFraction >= SOON_FRACTION

    companion object {
        const val SOON_FRACTION = 0.8f
    }
}

// #TCC motor de alertas / ciclo de manutencao / RF-06
object MaintenanceCycles {

    fun evaluate(currentKm: Long, cycles: List<CycleInput>, now: Long = System.currentTimeMillis()): List<CycleStatus> =
        cycles
            .filter { (it.intervalKm ?: 0) > 0 || (it.intervalMonths ?: 0) > 0 }
            .groupBy { it.itemKey }
            .mapNotNull { (_, list) -> list.maxByOrNull { it.serviceDateMillis } }
            .map { c -> evaluateOne(currentKm, c, now) }
            .sortedByDescending { it.usedFraction }

    // #TCC ciclo / novo servico reinicia
    fun dropSuperseded(cycles: List<CycleInput>, lastServiceByItem: Map<String, Long>): List<CycleInput> =
        cycles.filter { c -> c.serviceDateMillis >= (lastServiceByItem[c.itemKey] ?: c.serviceDateMillis) }

    // #TCC motor de alertas / o que vencer primeiro / tempo ou km / RN-01 / RN-04
    private fun evaluateOne(currentKm: Long, c: CycleInput, now: Long): CycleStatus {
        var kmFrac: Float? = null
        var kmLeft: Long? = null
        var endKm: Long? = null
        c.intervalKm?.takeIf { it > 0 }?.let { interval ->
            val used = currentKm - c.serviceKm
            kmFrac = used.toFloat() / interval
            kmLeft = interval - used
            endKm = c.serviceKm + interval
        }
        var timeFrac: Float? = null
        var daysLeft: Long? = null
        c.intervalMonths?.takeIf { it > 0 }?.let { months ->
            val due = Calendar.getInstance().apply {
                timeInMillis = c.serviceDateMillis
                add(Calendar.MONTH, months)
            }.timeInMillis
            val total = (due - c.serviceDateMillis).coerceAtLeast(1L)
            timeFrac = (now - c.serviceDateMillis).toFloat() / total
            daysLeft = Math.floorDiv(due - now, 86_400_000L)
        }
        val k = kmFrac ?: Float.NEGATIVE_INFINITY
        val t = timeFrac ?: Float.NEGATIVE_INFINITY
        return CycleStatus(
            itemKey = c.itemKey,
            label = MaintenanceCatalog.label(c.itemKey),
            usedFraction = maxOf(k, t).coerceAtLeast(0f),
            kmLeft = kmLeft,
            daysLeft = daysLeft,
            startKm = c.serviceKm,
            endKm = endKm,
            trigger = if (k >= t) CycleStatus.Trigger.KM else CycleStatus.Trigger.TIME
        )
    }
}
