package com.autotech.android.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// #TCC tabela / cache de placas
@Entity(tableName = "plate_lookup_cache")
data class PlateLookupCacheEntity(
    @PrimaryKey val plate: String,
    val brand: String,
    val model: String,
    val version: String?,
    val year: Int?,
    val modelYear: Int?,
    val color: String?,
    val fuel: String?,
    val fetchedAtMillis: Long
)
