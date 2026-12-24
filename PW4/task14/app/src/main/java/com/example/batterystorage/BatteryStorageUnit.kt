package com.example.batterystorage

data class BatteryStorageUnit(
    val id: String,
    val name: String,
    val type: String,
    val status: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val capacityMwh: Double,
    val stateOfChargePercent: Int
)