package com.autotech.android.domain

data class PlateVehicleData(
    val plate: String,
    val brand: String,
    val model: String,
    val version: String?,
    val year: Int?,
    val modelYear: Int?,
    val color: String?,
    val fuel: String?
)
