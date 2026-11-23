package com.example.task8.viewmodel

import com.example.task8.domain.AsyncOperationState
import com.example.task8.domain.BatteryLogEntry
import com.example.task8.domain.EnergyStorageSummary
import com.example.task8.domain.EventFilter
import com.example.task8.domain.EventSortOrder

/**
 * Стан екрана керування системою накопичення енергії.
 */
data class BatteryStorageUiState(
    val summary: EnergyStorageSummary = EnergyStorageSummary(),
    val visibleLogs: List<BatteryLogEntry> = emptyList(),
    val selectedFilter: EventFilter = EventFilter.ALL,
    val sortOrder: EventSortOrder = EventSortOrder.NEWEST_FIRST,
    val searchQuery: String = "",
    val operationState: AsyncOperationState = AsyncOperationState.Idle
)