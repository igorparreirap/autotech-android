package com.autotech.android.domain

// #TCC tela inicial / proxima troca em destaque
object HomeHighlights {

    fun nearestByKm(statuses: List<CycleStatus>): CycleStatus? =
        statuses.filter { it.kmLeft != null }.minByOrNull { it.kmLeft!! }

    fun review(statuses: List<CycleStatus>): CycleStatus? =
        statuses.filter { it.itemKey in MaintenanceCatalog.REVIEW_KEYS }.maxByOrNull { it.usedFraction }

    fun reminderKeys(
        currentKm: Long,
        cycles: List<CycleInput>,
        now: Long = System.currentTimeMillis(),
        skipItems: Set<String> = emptySet()
    ): Set<String> =
        ReminderSchedule.due(currentKm, cycles, now, skipItems).map { it.itemKey }.toSet()
}

// #TCC ciclo / intervalo em meses ou anos
object IntervalUnits {

    fun toMonths(value: Int?, inYears: Boolean): Int? = value?.let { if (inYears) it * 12 else it }

    fun fromMonths(months: Int?): Pair<Int?, Boolean> =
        if (months != null && months >= 12 && months % 12 == 0) (months / 12) to true else months to false
}
