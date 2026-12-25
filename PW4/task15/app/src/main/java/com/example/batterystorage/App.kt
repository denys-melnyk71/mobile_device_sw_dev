package com.example.batterystorage

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.batterystorage.BatteryStorageUnit
import com.example.batterystorage.BatteryStorageViewModel

@Composable
fun App(viewModel: BatteryStorageViewModel = viewModel()) {
    // Вибраний користувачем об'єкт Battery Storage для перегляду детальної картки
    var selectedUnit by remember { mutableStateOf<BatteryStorageUnit?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Пошук за назвою
        OutlinedTextField(
            value = viewModel.searchQuery,
            onValueChange = { viewModel.updateSearchQuery(it) },
            label = { Text("Пошук по назві") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Рівень фільтрації 1: тип накопичувача
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("All", "LFP", "Flow", "SolidState").forEach { type ->
                val isSelected = if (type == "All") viewModel.filterType == null else viewModel.filterType == type
                Button(
                    onClick = { viewModel.updateFilterType(if (type == "All") null else type) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Text(type)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Рівень фільтрації 2: статус роботи
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("All", "Active", "Charging", "Discharging", "Maintenance").forEach { status ->
                val isSelected = if (status == "All") viewModel.filterStatus == null else viewModel.filterStatus == status
                Button(
                    onClick = { viewModel.updateFilterStatus(if (status == "All") null else status) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Text(status)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Сортування за різними параметрами
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Name", "Type", "Power", "Date").forEach { criteria ->
                val isSelected = viewModel.sortBy == criteria
                Button(
                    onClick = { viewModel.updateSortBy(criteria) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Text(criteria)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Інтерактивний список об'єктів у LazyColumn
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(viewModel.filteredUnits, key = { it.id }) { unit ->
                val isSelected = unit.id == selectedUnit?.id
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedUnit = unit },
                    border = if (isSelected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) Color(0xFFE0F7FA) else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "Назва: ${unit.name}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text("Тип: ${unit.type}")
                        Text("Потужність: ${unit.power} кВт")
                        Text("Останнє оновлення: ${unit.lastUpdate}")
                        Text("Статус: ${unit.status}")
                    }
                }
            }
        }

        // Панель вибраного об'єкта з додатковими параметрами
        selectedUnit?.let { unit ->
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Вибрана система: ${unit.name}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Тип: ${unit.type}")
                    Text("Потужність: ${unit.power} кВт")
                    Text("Останнє оновлення: ${unit.lastUpdate}")
                    Text("Статус: ${unit.status}")
                }
            }
        }
    }
}