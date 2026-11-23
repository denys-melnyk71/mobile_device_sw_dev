package com.example.task7.model

import kotlinx.coroutines.delay
import kotlin.random.Random

/**
 * Стани асинхронної операції в UI та бізнес-логіці (MVVM):
 * початковий/нейтральний стан, завантаження, успіх або помилка.
 */
sealed interface BatteryUiStatus {
    data object Idle : BatteryUiStatus
    data object Loading : BatteryUiStatus
    data class Success(val message: String) : BatteryUiStatus
    data class Error(val message: String) : BatteryUiStatus
}

/**
 * Незмінна (immutable) модель стану системи накопичення енергії.
 * Зберігає поточний заряд у відсотках (0..100) та статус останньої операції.
 */
data class BatteryState(
    val chargePercent: Int = 100,
    val status: BatteryUiStatus = BatteryUiStatus.Idle
)

/**
 * Шар бізнес-логіки (Domain / UseCase-симулятор).
 * Інкапсулює правила зміни заряду батареї та імітує асинхронну роботу апаратного модуля/сервісу.
 * Не залежить від Android UI і Compose.
 */
class BatteryStorageService(
    private val random: Random = Random.Default
) {
    /**
     * Асинхронно зменшує заряд на випадкову величину (1..9%) з перевіркою нижньої межі 0%.
     */
    suspend fun consumeCharge(currentPercent: Int): Result<Int> {
        delay(500L) // Імітація асинхронного запиту до контролера системи
        if (currentPercent <= 0) {
            return Result.failure(IllegalStateException("Батарея вже розряджена (0%)"))
        }
        val delta = random.nextInt(1, 10)
        val updated = (currentPercent - delta).coerceAtLeast(0)
        return Result.success(updated)
    }

    /**
     * Асинхронно збільшує заряд на випадкову величину (1..9%) з перевіркою верхньої межі 100%.
     */
    suspend fun chargeBattery(currentPercent: Int): Result<Int> {
        delay(500L) // Імітація асинхронного запиту до інвертора/зарядного модуля
        if (currentPercent >= 100) {
            return Result.failure(IllegalStateException("Батарея вже повністю заряджена (100%)"))
        }
        val delta = random.nextInt(1, 10)
        val updated = (currentPercent + delta).coerceAtMost(100)
        return Result.success(updated)
    }
}