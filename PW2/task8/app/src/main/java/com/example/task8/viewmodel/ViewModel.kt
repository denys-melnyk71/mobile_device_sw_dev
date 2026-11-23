package com.example.task8.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.task8.data.BatteryRepository
import com.example.task8.domain.AsyncOperationState
import com.example.task8.domain.BatteryLogEntry
import com.example.task8.domain.EnergyStorageSummary
import com.example.task8.domain.EventFilter
import com.example.task8.domain.EventSortOrder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel у патерні MVVM:
 * - Координує асинхронні виклики до BatteryRepository через viewModelScope.
 * - Реактивно перераховує відфільтрований і відсортований список при зміні фільтрів/пошуку/сортування.
 * - Не містить Android/Compose залежностей та ізолює UI від деталей роботи з даними.
 */
class EnergyStorageViewModel(
    private val repository: BatteryRepository = BatteryRepository()
) : ViewModel() {

    private val _rawLogs = MutableStateFlow<List<BatteryLogEntry>>(emptyList())
    private val _summary = MutableStateFlow(EnergyStorageSummary())
    private val _selectedFilter = MutableStateFlow(EventFilter.ALL)
    private val _sortOrder = MutableStateFlow(EventSortOrder.NEWEST_FIRST)
    private val _searchQuery = MutableStateFlow("")
    private val _operationState = MutableStateFlow<AsyncOperationState>(AsyncOperationState.Idle)

    /**
     * Комбінуємо базові стани та параметри фільтрації/сортування в єдиний реактивний StateFlow для UI.
     */
    val uiState: StateFlow<BatteryStorageUiState> = combine(
        _summary,
        _rawLogs,
        _selectedFilter,
        _sortOrder,
        _searchQuery,
        _operationState
    ) { values ->
        val summary = values[0] as EnergyStorageSummary
        val logs = values[1] as List<BatteryLogEntry>
        val filter = values[2] as EventFilter
        val sort = values[3] as EventSortOrder
        val query = values[4] as String
        val opState = values[5] as AsyncOperationState

        val processedLogs = repository.filterAndSortLogs(
            logs = logs,
            filter = filter,
            sortOrder = sort,
            searchQuery = query
        )

        BatteryStorageUiState(
            summary = summary,
            visibleLogs = processedLogs,
            selectedFilter = filter,
            sortOrder = sort,
            searchQuery = query,
            operationState = opState
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BatteryStorageUiState()
    )

    init {
        refreshData(forceRefresh = false)
    }

    fun refreshData(forceRefresh: Boolean = true, simulateError: Boolean = false) {
        viewModelScope.launch {
            _operationState.value = AsyncOperationState.Loading
            repository.loadStorageData(forceRefresh = forceRefresh, simulateError = simulateError)
                .onSuccess { (summary, logs) ->
                    _summary.value = summary
                    _rawLogs.value = logs
                    val sourceLabel = if (summary.isFromCache) " (з кешу)" else ""
                    _operationState.value = AsyncOperationState.Success(
                        "Дані накопичувача оновлено$sourceLabel"
                    )
                }
                .onFailure { error ->
                    _operationState.value = AsyncOperationState.Error(
                        error.message ?: "Помилка отримання даних батареї"
                    )
                }
        }
    }

    fun simulateCycle(isCharge: Boolean) {
        viewModelScope.launch {
            _operationState.value = AsyncOperationState.Loading
            repository.triggerSimulation(isCharge = isCharge)
                .onSuccess { (summary, logs) ->
                    _summary.value = summary
                    _rawLogs.value = logs
                    _operationState.value = AsyncOperationState.Success(
                        if (isCharge) "Додано цикл заряду" else "Зафіксовано віддачу енергії"
                    )
                }
                .onFailure { error ->
                    _operationState.value = AsyncOperationState.Error(
                        error.message ?: "Не вдалося виконати операцію"
                    )
                }
        }
    }

    fun onFilterSelected(filter: EventFilter) {
        _selectedFilter.value = filter
    }

    fun onSortOrderSelected(sortOrder: EventSortOrder) {
        _sortOrder.value = sortOrder
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }
}