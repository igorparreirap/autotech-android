package com.autotech.android.domain

data class ItemEntry(val key: String, val value: Long?, val note: String?)

data class ItemRecord(val key: String, val amount: Long?, val labor: Long?, val description: String?)

// #TCC manutencao / valor por item / mao de obra
object MaintenanceSplit {

    fun records(items: List<ItemEntry>, labor: Long?, general: String?, sameServiceNote: String?): List<ItemRecord> {
        val distinct = items.distinctBy { it.key }
        return distinct.mapIndexed { i, item ->
            if (i == 0) {
                ItemRecord(
                    key = item.key,
                    amount = MaintenanceCost.total(item.value, labor),
                    labor = labor,
                    description = join(item.note, general)
                )
            } else {
                ItemRecord(
                    key = item.key,
                    amount = item.value,
                    labor = null,
                    description = join(item.note, sameServiceNote)
                )
            }
        }
    }

    fun total(items: List<ItemEntry>, labor: Long?): Long? {
        val values = items.distinctBy { it.key }.mapNotNull { it.value }
        val parts = if (values.isEmpty()) null else values.sum()
        return MaintenanceCost.total(parts, labor)
    }

    fun join(first: String?, second: String?): String? =
        listOfNotNull(first?.trim()?.ifBlank { null }, second?.trim()?.ifBlank { null })
            .joinToString("\n")
            .ifBlank { null }
}
