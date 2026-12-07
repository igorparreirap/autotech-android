package com.autotech.android.domain

import java.util.Calendar
import kotlin.math.roundToLong

// #TCC avisos escalonados / 30 15 7 dias / 50% 10% 5% da km / RN-03
object ReminderSchedule {

    val BASE_DAYS = listOf(30L, 15L, 7L)
    const val BASE_INTERVAL_DAYS = 365.0
    val KM_FRACTIONS = listOf(0.50, 0.10, 0.05)

    const val OVERDUE = 0L

    private const val DAY = 86_400_000L

    enum class Track { TIME, KM }

    data class Reminder(
        val itemKey: String,
        val label: String,
        val track: Track,
        val stage: Long,
        val left: Long,
        val dueDateMillis: Long?,
        val dueKm: Long?,
        val cycleKey: String
    ) {
        val overdue: Boolean get() = stage == OVERDUE
    }

    // #TCC avisos escalonados / prazos proporcionais ao ciclo
    fun dayThresholds(intervalDays: Long): List<Long> =
        BASE_DAYS.map { maxOf(1L, (it * intervalDays / BASE_INTERVAL_DAYS).roundToLong()) }
            .filter { it < intervalDays }
            .distinct()

    fun kmThresholds(intervalKm: Long): List<Long> =
        KM_FRACTIONS.map { (intervalKm * it).roundToLong() }
            .filter { it in 1 until intervalKm }
            .distinct()

    fun stageFor(left: Long, thresholds: List<Long>): Long? =
        if (left <= 0) OVERDUE else thresholds.filter { left <= it }.minOrNull()

    // #TCC avisos escalonados / um aviso por etapa
    fun shouldNotify(stage: Long?, lastNotified: Long?): Boolean =
        stage != null && (lastNotified == null || stage < lastNotified)

    // #TCC avisos escalonados / etapa atual / vencido
    fun due(
        currentKm: Long,
        cycles: List<CycleInput>,
        now: Long = System.currentTimeMillis(),
        skipItems: Set<String> = emptySet()
    ): List<Reminder> =
        cycles
            .filter { (it.intervalKm ?: 0) > 0 || (it.intervalMonths ?: 0) > 0 }
            .filter { it.itemKey !in skipItems }
            .groupBy { it.itemKey }
            .mapNotNull { (_, list) -> list.maxByOrNull { it.serviceDateMillis } }
            .flatMap { c ->
                val key = "${c.itemKey}:${c.serviceDateMillis}:${c.serviceKm}"
                val label = MaintenanceCatalog.label(c.itemKey)
                val list = mutableListOf<Reminder>()
                c.intervalMonths?.takeIf { it > 0 }?.let { months ->
                    val due = Calendar.getInstance().apply {
                        timeInMillis = c.serviceDateMillis
                        add(Calendar.MONTH, months)
                    }.timeInMillis
                    val intervalDays = Math.floorDiv(due - c.serviceDateMillis, DAY)
                    val left = Math.floorDiv(due - now, DAY)
                    stageFor(left, dayThresholds(intervalDays))?.let {
                        list += Reminder(c.itemKey, label, Track.TIME, it, left, due, null, key)
                    }
                }
                c.intervalKm?.takeIf { it > 0 }?.let { interval ->
                    val dueKm = c.serviceKm + interval
                    val left = dueKm - currentKm
                    stageFor(left, kmThresholds(interval.toLong()))?.let {
                        list += Reminder(c.itemKey, label, Track.KM, it, left, null, dueKm, key)
                    }
                }
                if (list.any { it.overdue }) list.filter { it.overdue } else list
            }
}
