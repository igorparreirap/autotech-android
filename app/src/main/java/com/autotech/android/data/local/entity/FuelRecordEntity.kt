package com.autotech.android.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// #TCC tabela / abastecimentos
@Entity(
    tableName = "fuel_records",
    foreignKeys = [
        ForeignKey(
            entity = VehicleEntity::class,
            parentColumns = ["id"],
            childColumns = ["vehicleId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("vehicleId")]
)
data class FuelRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vehicleId: Long,
    val dateMillis: Long,
    val eventKm: Long,
    val vehicleKm: Long,
    val liters: Double,
    val amountCents: Long?,
    @ColumnInfo(defaultValue = "0") val registeredAtMillis: Long = 0,
    val ethanolLiters: Double? = null,
    val gasolineLiters: Double? = null,
    @ColumnInfo(defaultValue = "0") val computeConsumption: Boolean = false
)
