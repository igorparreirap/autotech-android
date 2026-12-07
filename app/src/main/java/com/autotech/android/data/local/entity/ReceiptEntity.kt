package com.autotech.android.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// #TCC tabela / comprovantes
@Entity(
    tableName = "receipts",
    foreignKeys = [
        ForeignKey(
            entity = MaintenanceRecordEntity::class,
            parentColumns = ["id"],
            childColumns = ["maintenanceRecordId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = FuelRecordEntity::class,
            parentColumns = ["id"],
            childColumns = ["fuelRecordId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("maintenanceRecordId"), Index("fuelRecordId")]
)
data class ReceiptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val maintenanceRecordId: Long?,
    val fuelRecordId: Long?,
    val path: String,
    val position: Int,
    val createdAtMillis: Long
)
