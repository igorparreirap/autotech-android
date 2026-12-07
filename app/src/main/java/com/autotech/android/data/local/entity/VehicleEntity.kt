package com.autotech.android.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// #TCC tabela / veiculos
@Entity(
    tableName = "vehicles",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("userId"),
        Index(value = ["userId", "plate"], unique = true)
    ]
)
data class VehicleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val plate: String,
    val brand: String,
    val model: String,
    val version: String? = null,
    val year: Int?,
    val modelYear: Int? = null,
    val color: String? = null,
    val fuel: String? = null,
    val currentOdometerKm: Long,
    @ColumnInfo(defaultValue = "0") val archived: Boolean = false,
    val nickname: String? = null
)
