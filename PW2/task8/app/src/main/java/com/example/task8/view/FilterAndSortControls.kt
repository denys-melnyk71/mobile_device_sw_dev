package com.example.task8.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.task8.domain.EventFilter
import com.example.task8.domain.EventSortOrder


/**
 * Компонент фільтрації за типом події, пошуку та сортування списку.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FilterAndSortControls(
    selectedFilter: EventFilter,
    sortOrder: EventSortOrder,
    searchQuery: String,
    onFilterSelected: (EventFilter) -> Unit,
    onSortOrderSelected: (EventSortOrder) -> Unit,
    onSearchQueryChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChanged,
            label = { Text("Пошук події або режиму") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "Фільтр подій:",
            style = MaterialTheme.typography.labelLarge
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            EventFilter.entries.forEach { filter ->
                FilterChip(
                    selected = filter == selectedFilter,
                    onClick = { onFilterSelected(filter) },
                    label = { Text(filter.label) }
                )
            }
        }

        Text(
            text = "Сортування:",
            style = MaterialTheme.typography.labelLarge
        )

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            EventSortOrder.entries.forEach { order ->
                FilterChip(
                    selected = order == sortOrder,
                    onClick = { onSortOrderSelected(order) },
                    label = { Text(order.label) }
                )
            }
        }
    }
}