package com.example.task8.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.task8.domain.EventFilter
import com.example.task8.domain.EventSortOrder
import com.example.task8.viewmodel.BatteryStorageUiState


@Composable
fun LogsPane(
    uiState: BatteryStorageUiState,
    onFilterSelected: (EventFilter) -> Unit,
    onSortOrderSelected: (EventSortOrder) -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        FilterAndSortControls(
            selectedFilter = uiState.selectedFilter,
            sortOrder = uiState.sortOrder,
            searchQuery = uiState.searchQuery,
            onFilterSelected = onFilterSelected,
            onSortOrderSelected = onSortOrderSelected,
            onSearchQueryChanged = onSearchQueryChanged
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(uiState.visibleLogs, key = { it.id }) { entry ->
                BatteryLogItemCard(entry = entry)
            }
        }
    }
}