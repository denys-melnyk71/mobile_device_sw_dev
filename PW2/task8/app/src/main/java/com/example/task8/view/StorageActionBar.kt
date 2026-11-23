package com.example.task8.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp


@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StorageActionBar(
    isLoading: Boolean,
    onRefresh: () -> Unit,
    onSimulateError: () -> Unit,
    onSimulateCharge: () -> Unit,
    onSimulateDischarge: () -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Button(onClick = onSimulateCharge, enabled = !isLoading) {
            Text("+ Заряд")
        }
        Button(onClick = onSimulateDischarge, enabled = !isLoading) {
            Text("- Розряд")
        }
        OutlinedButton(onClick = onRefresh, enabled = !isLoading) {
            Text("Оновити")
        }
        OutlinedButton(onClick = onSimulateError, enabled = !isLoading) {
            Text("Тест збою")
        }
    }
}