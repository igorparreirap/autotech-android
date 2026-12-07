package com.autotech.android.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// #TCC tabela / manutencoes
@Entity(
    tableName = "maintenance_records",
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
data class MaintenanceRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val vehicleId: Long,
    val itemKey: String,
    val eventDateMillis: Long,
    val eventKm: Long,
    val vehicleKmAtRecord: Long,
    val amountCents: Long?,
    val description: String?,
    @ColumnInfo(defaultValue = "0") val registeredAtMillis: Long = 0,
    val laborCents: Long? = null
)
