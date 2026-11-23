package com.example.task8.data

import com.example.task8.domain.BatteryLogEntry
import com.example.task8.domain.EnergyStorageSummary
import com.example.task8.domain.EventFilter
import com.example.task8.domain.EventSortOrder
import com.example.task8.domain.StorageEventType
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.math.abs
import kotlin.math.roundToInt


/**
 * Джерело 2: Локальне джерело тарифних коефіцієнтів та правил енергоменеджменту.
 */
class GridTariffLocalDataSource {
    suspend fun getTariffMultiplier(): Double {
        delay(150L)
        return 1.05 // Коефіцієнт втрат інвертора та локальних правил обліку
    }
}

/**
 * Repository з кешуванням, агрегацією кількох джерел даних, бізнес-обчисленнями
 * та фільтрацією/сортуванням даних.
 *
 * Архітектурне рішення: інкапсулює джерела даних і бізнес-обчислення, щоб ViewModel
 * отримувала вже підготовлені доменні дані та стабільно працювала при збоях мережі
 * завдяки кешуванню.
 */
class BatteryRepository(
    private val remoteDataSource: TelemetryRemoteDataSource = TelemetryRemoteDataSource(),
    private val tariffDataSource: GridTariffLocalDataSource = GridTariffLocalDataSource(),
    private val cacheTtlMs: Long = 30_000L
) {
    private val mutex = Mutex()

    private var cachedSummary: EnergyStorageSummary? = null
    private var cachedLogs: List<BatteryLogEntry> = emptyList()
    private var lastCacheTimestampMs: Long = 0L

    /**
     * Завантажує та агрегує дані з телеметрії й тарифного джерела.
     * Використовує кеш, якщо він актуальний (або як fallback при помилці запиту).
     */
    suspend fun loadStorageData(
        forceRefresh: Boolean = false,
        simulateError: Boolean = false
    ): Result<Pair<EnergyStorageSummary, List<BatteryLogEntry>>> {
        val now = System.currentTimeMillis()
        val isCacheValid = !forceRefresh &&
                cachedSummary != null &&
                (now - lastCacheTimestampMs) < cacheTtlMs

        if (isCacheValid) {
            return Result.success(cachedSummary!!.copy(isFromCache = true) to cachedLogs)
        }

        return try {
            val snapshot = remoteDataSource.fetchTelemetry(forceError = simulateError)
            val multiplier = tariffDataSource.getTariffMultiplier()

            val aggregated = aggregateSummary(
                snapshot = snapshot,
                multiplier = multiplier,
                isFromCache = false
            )

            mutex.withLock {
                cachedSummary = aggregated
                cachedLogs = snapshot.logs
                lastCacheTimestampMs = System.currentTimeMillis()
            }

            Result.success(aggregated to snapshot.logs)
        } catch (ex: Exception) {
            // Стратегія стійкості (Resilience): якщо є кешовані дані, віддаємо їх з позначкою кешу
            val fallbackSummary = cachedSummary
            if (fallbackSummary != null) {
                Result.success(fallbackSummary.copy(isFromCache = true) to cachedLogs)
            } else {
                Result.failure(ex)
            }
        }
    }

    /**
     * Виконує симуляцію нової події заряду/розряду, інвалідує кеш і перераховує агрегати.
     */
    suspend fun triggerSimulation(isCharge: Boolean): Result<Pair<EnergyStorageSummary, List<BatteryLogEntry>>> {
        return try {
            remoteDataSource.appendSimulationEvent(isCharge = isCharge)
            // Примусово оновлюємо дані після зміни стану накопичувача
            loadStorageData(forceRefresh = true, simulateError = false)
        } catch (ex: Exception) {
            Result.failure(ex)
        }
    }

    /**
     * Бізнес-логіка агрегації та обчислення ключових показників системи накопичення.
     */
    private fun aggregateSummary(
        snapshot: TelemetrySnapshot,
        multiplier: Double,
        isFromCache: Boolean
    ): EnergyStorageSummary {
        val chargePercent = ((snapshot.currentEnergyKwh / snapshot.capacityKwh) * 100.0)
            .roundToInt()
            .coerceIn(0, 100)

        val autonomyHours = if (snapshot.avgLoadKw > 0.0) {
            (snapshot.currentEnergyKwh / snapshot.avgLoadKw).roundTo2()
        } else {
            0.0
        }

        val netBalance = snapshot.logs.sumOf { it.energyDeltaKwh }.roundTo2()

        // Вартісний ефект: заряд за нижчим тарифом дає економію/витрату з урахуванням коефіцієнта
        val costImpact = snapshot.logs.sumOf { entry ->
            entry.energyDeltaKwh * entry.tariffRatePerKwh * multiplier
        }.roundTo2()

        return EnergyStorageSummary(
            batteryCapacityKwh = snapshot.capacityKwh,
            currentChargePercent = chargePercent,
            currentEnergyKwh = snapshot.currentEnergyKwh,
            avgLoadKw = snapshot.avgLoadKw,
            estimatedAutonomyHours = autonomyHours,
            netEnergyBalanceKwh = netBalance,
            estimatedCostImpactEur = costImpact,
            isFromCache = isFromCache
        )
    }

    /**
     * Фільтрує та сортує список подій накопичувача.
     */
    fun filterAndSortLogs(
        logs: List<BatteryLogEntry>,
        filter: EventFilter,
        sortOrder: EventSortOrder,
        searchQuery: String = ""
    ): List<BatteryLogEntry> {
        val normalizedQuery = searchQuery.trim().lowercase()

        val filtered = logs.filter { entry ->
            val matchesFilter = when (filter) {
                EventFilter.ALL -> true
                EventFilter.CHARGE_ONLY -> entry.type == StorageEventType.CHARGE
                EventFilter.DISCHARGE_ONLY -> entry.type == StorageEventType.DISCHARGE
                EventFilter.HIGH_IMPACT -> abs(entry.energyDeltaKwh) > 5.0
            }

            val matchesSearch = normalizedQuery.isEmpty() ||
                    entry.title.lowercase().contains(normalizedQuery) ||
                    entry.type.label.lowercase().contains(normalizedQuery)

            matchesFilter && matchesSearch
        }

        return when (sortOrder) {
            EventSortOrder.NEWEST_FIRST -> filtered.sortedBy { it.timestampMinutesAgo }
            EventSortOrder.ENERGY_DESC -> filtered.sortedByDescending { abs(it.energyDeltaKwh) }
            EventSortOrder.ENERGY_ASC -> filtered.sortedBy { abs(it.energyDeltaKwh) }
        }
    }
}