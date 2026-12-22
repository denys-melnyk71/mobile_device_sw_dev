package com.example.batterystorage.battery

import kotlin.math.roundToInt

/**
 * Репозиторій Варіанту 10 («Система накопичення енергії (Battery Storage)»).
 * Працює з локальним джерелом даних як основним джерелом без зовнішнього сервера,
 * але зберігає можливість підключення віддаленого API та обчислення метрик.
 */
class BatteryRepository(
    private val local: LocalBatteryDataSource,
    private val remote: RemoteBatteryDataSource? = null,
    private val cacheTTLMillis: Long = 5 * 60 * 1000L
) {
    private var lastFetchTimeMillis: Long = 0L

    init {
        // Стартові тестові дані, щоб інтерфейс був наповнений навіть без сервера
        if (local.getAll().isEmpty()) {
            seedDefaultRecords()
        }
    }

    private fun seedDefaultRecords() {
        val sampleRecords = listOf(
            BatteryStorageRecord(
                id = 1,
                unitName = "BESS-Rack-01",
                storedEnergyKwh = 420.0,
                stateOfChargePercent = 78.5,
                mode = "STANDBY",
                notes = "Температура комірок 24°C"
            ),
            BatteryStorageRecord(
                id = 2,
                unitName = "BESS-Rack-02",
                storedEnergyKwh = 185.0,
                stateOfChargePercent = 24.0,
                mode = "CHARGE",
                notes = "Дозаряд від мережі"
            ),
            BatteryStorageRecord(
                id = 3,
                unitName = "BESS-Rack-03",
                storedEnergyKwh = 590.0,
                stateOfChargePercent = 91.0,
                mode = "DISCHARGE",
                notes = "Віддача в пікове навантаження"
            )
        )
        sampleRecords.forEach { local.insert(it) }
    }

    suspend fun getAll(forceRefresh: Boolean = false): Result<List<BatteryStorageRecord>> {
        val now = System.currentTimeMillis()
        val cachedRecords = local.getAll()

        // Якщо віддалене джерело не задане — працюємо виключно з локальними даними
        val remoteSource = remote ?: return Result.success(cachedRecords)

        val isCacheValid = !forceRefresh &&
                cachedRecords.isNotEmpty() &&
                (now - lastFetchTimeMillis) < cacheTTLMillis

        if (isCacheValid) {
            return Result.success(cachedRecords)
        }

        return remoteSource.fetchAll().fold(
            onSuccess = { remoteRecords ->
                local.clear()
                remoteRecords.forEach { local.insert(it) }
                lastFetchTimeMillis = now
                Result.success(local.getAll())
            },
            onFailure = { exception ->
                // Якщо сервер не запущено, повертаємо локальні записи, щоб застосунок залишався придатним до роботи
                if (cachedRecords.isNotEmpty()) {
                    Result.success(cachedRecords)
                } else {
                    Result.failure(exception)
                }
            }
        )
    }

    suspend fun add(record: BatteryStorageRecord): Result<BatteryStorageRecord> {
        // Якщо віддалений сервер не запущено, зберігаємо запис локально
        val remoteSource = remote
        if (remoteSource == null) {
            local.insert(record)
            return Result.success(record)
        }

        return remoteSource.addRecord(record).fold(
            onSuccess = { added ->
                local.insert(added)
                Result.success(added)
            },
            onFailure = {
                local.insert(record)
                Result.success(record)
            }
        )
    }

    suspend fun update(record: BatteryStorageRecord): Result<BatteryStorageRecord> {
        val remoteSource = remote
        if (remoteSource == null) {
            local.update(record)
            return Result.success(record)
        }

        return remoteSource.updateRecord(record.id, record).fold(
            onSuccess = { updated ->
                local.update(updated)
                Result.success(updated)
            },
            onFailure = {
                local.update(record)
                Result.success(record)
            }
        )
    }

    suspend fun delete(id: Int): Result<Boolean> {
        val remoteSource = remote
        if (remoteSource == null) {
            local.delete(id)
            return Result.success(true)
        }

        return remoteSource.deleteRecord(id).fold(
            onSuccess = { deleted ->
                if (deleted) local.delete(id)
                Result.success(deleted)
            },
            onFailure = {
                local.delete(id)
                Result.success(true)
            }
        )
    }

    fun filterByQuery(query: String): List<BatteryStorageRecord> =
        local.filterByQuery(query)

    fun sortByEnergy(descending: Boolean = false): List<BatteryStorageRecord> =
        local.sortByEnergy(descending)

    fun calculateSummary(records: List<BatteryStorageRecord>): BatterySummary {
        if (records.isEmpty()) return BatterySummary()

        val avgEnergy = records.map { it.storedEnergyKwh }.average()
        val avgSoc = records.map { it.stateOfChargePercent }.average()

        return BatterySummary(
            totalRecords = records.size,
            averageEnergyKwh = (avgEnergy * 100.0).roundToInt() / 100.0,
            averageSocPercent = (avgSoc * 100.0).roundToInt() / 100.0
        )
    }
}