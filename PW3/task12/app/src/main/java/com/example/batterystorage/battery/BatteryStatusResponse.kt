package com.example.batterystorage.battery

/**
 * Модель даних стану системи накопичення енергії (Battery Storage),
 * що повертається REST API.
 */
data class BatteryStatusResponse(
    val timestamp: String,
    val stateOfChargePercent: Int,
    val availableCapacityMwh: Double,
    val status: String
)