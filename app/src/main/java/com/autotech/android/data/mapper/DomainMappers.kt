package com.autotech.android.data.mapper

import com.autotech.android.data.local.entity.FuelRecordEntity
import com.autotech.android.data.local.entity.MaintenanceCycleEntity
import com.autotech.android.data.local.entity.MaintenanceRecordEntity
import com.autotech.android.domain.CycleInput
import com.autotech.android.domain.Expense
import com.autotech.android.domain.MaintenanceCatalog

// #TCC banco de dados / conversao para as regras
fun toCycleInputs(cycles: List<MaintenanceCycleEntity>, records: List<MaintenanceRecordEntity>): List<CycleInput> {
    val byId = records.associateBy { it.id }
    val inputs = cycles.mapNotNull { c ->
        byId[c.linkedMaintenanceId]?.let { r ->
            CycleInput(c.itemKey, c.intervalKm, c.intervalMonths, r.eventKm, r.eventDateMillis)
        }
    }
    val lastService = records.groupBy { it.itemKey }.mapValues { (_, l) -> l.maxOf { it.eventDateMillis } }
    return com.autotech.android.domain.MaintenanceCycles.dropSuperseded(inputs, lastService)
}

fun MaintenanceRecordEntity.toExpense(): Expense =
    Expense(vehicleId, eventDateMillis, eventKm, amountCents ?: 0L, MaintenanceCatalog.categoryLabel(itemKey), false, 0.0, itemKey)

fun FuelRecordEntity.toExpense(): Expense =
    Expense(vehicleId, dateMillis, eventKm, amountCents ?: 0L, "Combustível", true, liters, null)

fun FuelRecordEntity.toFillUp(): com.autotech.android.domain.FillUp =
    com.autotech.android.domain.FillUp(id, dateMillis, eventKm, liters, ethanolLiters, gasolineLiters, computeConsumption)
