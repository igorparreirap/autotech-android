package com.autotech.android.domain

// #TCC manutencao / valor total
object MaintenanceCost {

    fun total(parts: Long?, labor: Long?): Long? =
        if (parts == null && labor == null) null else (parts ?: 0L) + (labor ?: 0L)

    fun parts(total: Long?, labor: Long?): Long? =
        if (total == null || labor == null) null else (total - labor).coerceAtLeast(0L)
}
