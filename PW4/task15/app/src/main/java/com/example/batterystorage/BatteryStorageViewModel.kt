package com.example.batterystorage

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.batterystorage.BatteryStorageUnit
import java.time.LocalDate

// ViewModel для реактивної фільтрації, пошуку та сортування об'єктів Battery Storage
class BatteryStorageViewModel : ViewModel() {

    @RequiresApi(Build.VERSION_CODES.O)
    private val _units = mutableStateListOf(
        BatteryStorageUnit(
            id = "bess-1",
            name = "BESS Central",
            type = "LFP",
            power = 1200.0,
            lastUpdate = LocalDate.of(2025, 9, 12),
            status = "Active"
        ),
        BatteryStorageUnit(
            id = "bess-2",
            name = "BESS North",
            type = "Flow",
            power = 850.0,
            lastUpdate = LocalDate.of(2025, 9, 11),
            status = "Charging"
        ),
        BatteryStorageUnit(
            id = "bess-3",
            name = "BESS South",
            type = "LFP",
            power = 1500.0,
            lastUpdate = LocalDate.of(2025, 9, 10),
            status = "Discharging"
        ),
        BatteryStorageUnit(
            id = "bess-4",
            name = "BESS East",
            type = "SolidState",
            power = 600.0,
            lastUpdate = LocalDate.of(2025, 9, 9),
            status = "Maintenance"
        )
    )

    // Пошуковий запит за назвою об'єкта
    var searchQuery by mutableStateOf("")
        private set

    // Фільтр за типом батареї (null = усі типи)
    var filterType by mutableStateOf<String?>(null)
        private set

    // Фільтр за статусом роботи (null = усі статуси)
    var filterStatus by mutableStateOf<String?>(null)
        private set

    // Критерій сортування: Name, Type, Power, Date
    var sortBy by mutableStateOf("Name")
        private set

    // Відфільтрований і відсортований список для LazyColumn
    val filteredUnits: List<BatteryStorageUnit>
        get() {
            var result = _units.toList()

            // Фільтрація за типом накопичувача
            filterType?.let { type ->
                result = result.filter { it.type.equals(type, ignoreCase = true) }
            }

            // Фільтрація за статусом роботи
            filterStatus?.let { status ->
                result = result.filter { it.status.equals(status, ignoreCase = true) }
            }

            // Пошук за назвою без урахування регістру
            if (searchQuery.isNotBlank()) {
                result = result.filter { it.name.contains(searchQuery, ignoreCase = true) }
            }

            // Сортування за обраним параметром
            result = when (sortBy) {
                "Name" -> result.sortedBy { it.name }
                "Type" -> result.sortedBy { it.type }
                "Power" -> result.sortedByDescending { it.power }
                "Date" -> result.sortedByDescending { it.lastUpdate }
                else -> result
            }

            return result
        }

    fun updateSearchQuery(query: String) {
        searchQuery = query
    }

    fun updateFilterType(type: String?) {
        filterType = type
    }

    fun updateFilterStatus(status: String?) {
        filterStatus = status
    }

    fun updateSortBy(criteria: String) {
        sortBy = criteria
    }
}