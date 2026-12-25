package com.example.batterystorage

import java.time.LocalDate

// Модель даних для об'єкта системи накопичення енергії (Battery Storage)
data class BatteryStorageUnit(
    val id: String,
    val name: String,
    val type: String, // Наприклад: "LFP", "Flow", "SolidState"
    val power: Double, // Потужність у кВт
    val lastUpdate: LocalDate, // Дата останнього оновлення
    val status: String // Наприклад: "Active", "Charging", "Discharging", "Maintenance"
)