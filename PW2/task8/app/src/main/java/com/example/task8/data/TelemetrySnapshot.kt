package com.example.task8.data

import com.example.task8.domain.BatteryLogEntry

data class TelemetrySnapshot(
    val capacityKwh: Double,
    val currentEnergyKwh: Double,
    val avgLoadKw: Double,
    val logs: List<BatteryLogEntry>
)