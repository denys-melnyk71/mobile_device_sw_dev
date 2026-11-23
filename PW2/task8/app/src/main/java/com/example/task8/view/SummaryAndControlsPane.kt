package com.example.task8.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.task8.domain.AsyncOperationState
import com.example.task8.viewmodel.BatteryStorageUiState


@Composable
fun SummaryAndControlsPane(
    uiState: BatteryStorageUiState,
    onRefresh: () -> Unit,
    onSimulateError: () -> Unit,
    onSimulateCharge: () -> Unit,
    onSimulateDischarge: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SummaryCard(summary = uiState.summary)
        OperationStatusBanner(operationState = uiState.operationState)
        StorageActionBar(
            isLoading = uiState.operationState is AsyncOperationState.Loading,
            onRefresh = onRefresh,
            onSimulateError = onSimulateError,
            onSimulateCharge = onSimulateCharge,
            onSimulateDischarge = onSimulateDischarge
        )
    }
}