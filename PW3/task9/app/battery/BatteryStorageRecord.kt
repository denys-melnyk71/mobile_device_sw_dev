package com.example.batterystorage.battery

/**
 * Модель даних запису стану/прогнозу системи накопичення енергії (Battery Storage).
 * Використовується для серіалізації/десеріалізації JSON у Retrofit та зберігання у локальному кеші.
 */
data class BatteryStorageRecord(
    val id: Int,                      // Унікальний ідентифікатор запису або комірки/кластера
    val unitName: String,             // Назва / мітка блоку накопичення або часовий слот (наприклад, "BESS-01" або "2026-11-30")
    val storedEnergyKwh: Double,      // Накопичена / прогнозована енергія в кВт·год
    val stateOfChargePercent: Double, // Рівень заряду батареї (SoC, %)
    val mode: String = "STANDBY",     // Режим роботи: CHARGE, DISCHARGE, STANDBY
    val notes: String? = null         // Додаткові технічні примітки (наприклад, температура BMS)
)

/**
 * Агреговані показники роботи системи накопичення енергії,
 * які обчислює шар бізнес-логіки (Repository).
 */
data class BatterySummary(
    val totalRecords: Int = 0,
    val averageEnergyKwh: Double = 0.0,
    val averageSocPercent: Double = 0.0
)