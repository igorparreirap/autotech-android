package com.autotech.android.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// #TCC tabela / servicos pendentes
@Entity(
    tableName = "pending_maintenance",
    foreignKeys = [
        ForeignKey(
            entity = VehicleEntity::class,
            parentColumns = ["id"],
            childColumns = ["vehicleId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("vehicleId"), Index(value = ["vehicleId", "itemKey"], unique = true)]
)
data class PendingMaintenanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vehicleId: Long,
    val itemKey: String,
    val doneDateMillis: Long,
    val createdAtMillis: Long
)
