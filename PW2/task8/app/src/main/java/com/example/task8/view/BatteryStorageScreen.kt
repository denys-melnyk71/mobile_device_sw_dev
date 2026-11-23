package com.example.task8.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.task8.domain.AsyncOperationState
import com.example.task8.domain.BatteryLogEntry
import com.example.task8.domain.EnergyStorageSummary
import com.example.task8.domain.EventFilter
import com.example.task8.domain.EventSortOrder
import com.example.task8.domain.StorageEventType
import com.example.task8.viewmodel.EnergyStorageViewModel

/**
 * Головний адаптивний екран системи накопичення енергії.
 * Використовує BoxWithConstraints для перемикання між одноколонковим (мобільним)
 * та двоколонковим (широкоформатним / планшетним) макетом без порушення MVVM.
 */
@Composable
fun BatteryStorageScreen(
    viewModel: EnergyStorageViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        val isWideLayout = maxWidth >= 720.dp

        if (isWideLayout) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                SummaryAndControlsPane(
                    uiState = uiState,
                    onRefresh = { viewModel.refreshData(forceRefresh = true) },
                    onSimulateError = { viewModel.refreshData(forceRefresh = true, simulateError = true) },
                    onSimulateCharge = { viewModel.simulateCycle(isCharge = true) },
                    onSimulateDischarge = { viewModel.simulateCycle(isCharge = false) },
                    modifier = Modifier.weight(0.45f)
                )

                LogsPane(
                    uiState = uiState,
                    onFilterSelected = viewModel::onFilterSelected,
                    onSortOrderSelected = viewModel::onSortOrderSelected,
                    onSearchQueryChanged = viewModel::onSearchQueryChanged,
                    modifier = Modifier.weight(0.55f)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                item {
                    SummaryCard(summary = uiState.summary)
                }

                item {
                    OperationStatusBanner(operationState = uiState.operationState)
                }

                item {
                    StorageActionBar(
                        isLoading = uiState.operationState is AsyncOperationState.Loading,
                        onRefresh = { viewModel.refreshData(forceRefresh = true) },
                        onSimulateError = { viewModel.refreshData(forceRefresh = true, simulateError = true) },
                        onSimulateCharge = { viewModel.simulateCycle(isCharge = true) },
                        onSimulateDischarge = { viewModel.simulateCycle(isCharge = false) }
                    )
                }

                item {
                    FilterAndSortControls(
                        selectedFilter = uiState.selectedFilter,
                        sortOrder = uiState.sortOrder,
                        searchQuery = uiState.searchQuery,
                        onFilterSelected = viewModel::onFilterSelected,
                        onSortOrderSelected = viewModel::onSortOrderSelected,
                        onSearchQueryChanged = viewModel::onSearchQueryChanged
                    )
                }

                if (uiState.visibleLogs.isEmpty()) {
                    item {
                        Text(
                            text = "Немає записів, що відповідають обраному фільтру або пошуку.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                } else {
                    items(uiState.visibleLogs, key = { it.id }) { entry ->
                        BatteryLogItemCard(entry = entry)
                    }
                }
            }
        }
    }
}
