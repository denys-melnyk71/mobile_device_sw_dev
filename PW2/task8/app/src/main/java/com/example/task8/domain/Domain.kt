package com.example.task8.domain

/**
 * Тип події або режиму роботи системи накопичення енергії.
 */
enum class StorageEventType(val label: String) {
    CHARGE("Заряд"),
    DISCHARGE("Розряд"),
    GRID_SYNC("Синхронізація з мережею")
}

/**
 * Фільтр для списку журналів/подій системи накопичення енергії.
 */
enum class EventFilter(val label: String) {
    ALL("Усі"),
    CHARGE_ONLY("Лише заряд"),
    DISCHARGE_ONLY("Лише розряд"),
    HIGH_IMPACT("Значні (> 5 кВт·год)")
}

/**
 * Критерії сортування записів у UI.
 */
enum class EventSortOrder(val label: String) {
    NEWEST_FIRST("Спочатку нові"),
    ENERGY_DESC("За енергією (спадання)"),
    ENERGY_ASC("За енергією (зростання)")
}

/**
 * Запис телеметрії / операції батарейного накопичувача.
 */
data class BatteryLogEntry(
    val id: String,
    val title: String,
    val type: StorageEventType,
    val energyDeltaKwh: Double, // Додатне для заряду, від'ємне для розряду
    val timestampMinutesAgo: Int,
    val tariffRatePerKwh: Double
)

/**
 * Агрегована доменна модель стану системи накопичення енергії.
 * Об'єднує телеметрію батареї, тарифні дані мережі та обчислені метрики.
 */
data class EnergyStorageSummary(
    val batteryCapacityKwh: Double = 50.0,
    val currentChargePercent: Int = 78,
    val currentEnergyKwh: Double = 39.0,
    val avgLoadKw: Double = 6.5,
    val estimatedAutonomyHours: Double = 6.0,
    val netEnergyBalanceKwh: Double = 0.0,
    val estimatedCostImpactEur: Double = 0.0,
    val isFromCache: Boolean = false
)

/**
 * Стан асинхронних операцій UI.
 */
sealed interface AsyncOperationState {
    data object Idle : AsyncOperationState
    data object Loading : AsyncOperationState
    data class Success(val message: String) : AsyncOperationState
    data class Error(val message: String) : AsyncOperationState
}