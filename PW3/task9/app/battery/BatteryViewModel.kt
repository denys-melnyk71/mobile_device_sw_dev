package com.example.batterystorage.battery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel для системи накопичення енергії (Battery Storage).
 * Зберігає стан даних, статистики, індикатора завантаження та причини помилок для UI.
 */
class BatteryViewModel(
    private val repository: BatteryRepository = BatteryRepository(
        local = LocalBatteryDataSource(),
        remote = RemoteBatteryDataSource()
    )
) : ViewModel() {

    private val _records = MutableStateFlow<List<BatteryStorageRecord>>(emptyList())
    val records: StateFlow<List<BatteryStorageRecord>> = _records.asStateFlow()

    private val _summary = MutableStateFlow(BatterySummary())
    val summary: StateFlow<BatterySummary> = _summary.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadRecords()
    }

    /** Дозволяє вивести на екран причину помилки (наприклад, помилку валідації форми). */
    fun reportError(message: String) {
        _errorMessage.value = message
    }

    /** Очищає поточне повідомлення про помилку. */
    fun clearError() {
        _errorMessage.value = null
    }

    private fun updateRecordsAndSummary(newList: List<BatteryStorageRecord>) {
        _records.value = newList
        _summary.value = repository.calculateSummary(newList)
    }

    /** Завантажує записи накопичувачів та у разі збою формує зрозумілу причину помилки. */
    fun loadRecords(forceRefresh: Boolean = false) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            _errorMessage.value = null
            repository.getAll(forceRefresh)
                .onSuccess { list ->
                    updateRecordsAndSummary(list)
                }
                .onFailure { throwable ->
                    val reason = throwable.localizedMessage ?: throwable.message ?: "невідома помилка з'єднання"
                    _errorMessage.value = "Помилка завантаження даних: $reason"
                }
            _isLoading.value = false
        }
    }

    /** Додає новий запис та показує причину помилки, якщо операція не вдалася. */
    fun addRecord(record: BatteryStorageRecord) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            _errorMessage.value = null
            repository.add(record)
                .onSuccess {
                    repository.getAll(forceRefresh = false).onSuccess { list ->
                        updateRecordsAndSummary(list)
                    }
                }
                .onFailure { throwable ->
                    val reason = throwable.localizedMessage ?: throwable.message ?: "невідома помилка збереження"
                    _errorMessage.value = "Не вдалося додати запис '${record.unitName}': $reason"
                }
            _isLoading.value = false
        }
    }

    /** Видаляє запис за id та показує причину помилки, якщо видалення не відбулося. */
    fun deleteRecord(id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            _isLoading.value = true
            _errorMessage.value = null
            repository.delete(id)
                .onSuccess {
                    updateRecordsAndSummary(repository.filterByQuery(""))
                }
                .onFailure { throwable ->
                    val reason = throwable.localizedMessage ?: throwable.message ?: "невідома помилка видалення"
                    _errorMessage.value = "Не вдалося видалити запис #$id: $reason"
                }
            _isLoading.value = false
        }
    }

    /** Фільтрує записи за назвою блоку або режимом роботи. */
    fun filterRecords(query: String) {
        _errorMessage.value = null
        val filtered = repository.filterByQuery(query)
        updateRecordsAndSummary(filtered)
    }

    /** Сортує записи за накопиченою енергією (кВт·год). */
    fun sortByEnergy(descending: Boolean = false) {
        _errorMessage.value = null
        val sorted = repository.sortByEnergy(descending)
        updateRecordsAndSummary(sorted)
    }
}