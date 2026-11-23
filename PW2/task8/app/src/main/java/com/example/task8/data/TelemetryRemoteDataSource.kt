package com.example.task8.data

import com.example.task8.domain.BatteryLogEntry
import com.example.task8.domain.StorageEventType
import kotlinx.coroutines.delay
import java.io.IOException
import kotlin.random.Random

/**
 * Джерело 1: Імітація віддаленого/апаратного телеметричного контролера батареї (BMS).
 */
class TelemetryRemoteDataSource(
    private val random: Random = Random.Default,
    private val simulateFailureRate: Float = 0.15f
) {
    private val entries = mutableListOf(
        BatteryLogEntry("1", "Ранковий заряд від СЕС", StorageEventType.CHARGE, 12.4, 15, 0.18),
        BatteryLogEntry("2", "Пікове живлення цеху", StorageEventType.DISCHARGE, -8.2, 45, 0.34),
        BatteryLogEntry("3", "Балансування комірок BMS", StorageEventType.GRID_SYNC, 1.5, 90, 0.22),
        BatteryLogEntry("4", "Вечірнє пікове навантаження", StorageEventType.DISCHARGE, -11.6, 140, 0.36),
        BatteryLogEntry("5", "Нічний заряд за низьким тарифом", StorageEventType.CHARGE, 15.0, 260, 0.12),
        BatteryLogEntry("6", "Резервна підтримка лінії", StorageEventType.DISCHARGE, -4.8, 340, 0.29)
    )

    suspend fun fetchTelemetry(forceError: Boolean = false): TelemetrySnapshot {
        delay(600L) // Імітація асинхронного мережевого/шинного запиту
        if (forceError || random.nextFloat() < simulateFailureRate) {
            throw IOException("Втрачено зв'язок із контролером телеметрії BMS")
        }

        val currentCharge = entries.sumOf { it.energyDeltaKwh }
            .let { base -> (35.0 + base * 0.4).coerceIn(5.0, 50.0) }
        val avgLoad = (4.5 + random.nextDouble(0.0, 4.5)).roundTo2()

        return TelemetrySnapshot(
            capacityKwh = 50.0,
            currentEnergyKwh = currentCharge.roundTo2(),
            avgLoadKw = avgLoad,
            logs = entries.toList()
        )
    }

    suspend fun appendSimulationEvent(isCharge: Boolean): BatteryLogEntry {
        delay(350L)
        val magnitude = random.nextDouble(2.0, 9.0).roundTo2()
        val newEntry = if (isCharge) {
            BatteryLogEntry(
                id = (entries.size + 1).toString(),
                title = "Ручний цикл заряду накопичувача",
                type = StorageEventType.CHARGE,
                energyDeltaKwh = magnitude,
                timestampMinutesAgo = 0,
                tariffRatePerKwh = 0.15
            )
        } else {
            BatteryLogEntry(
                id = (entries.size + 1).toString(),
                title = "Віддача енергії у навантаження",
                type = StorageEventType.DISCHARGE,
                energyDeltaKwh = -magnitude,
                timestampMinutesAgo = 0,
                tariffRatePerKwh = 0.32
            )
        }
        entries.add(0, newEntry)
        return newEntry
    }
}