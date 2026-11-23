package com.example.task8.view

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.task8.domain.AsyncOperationState


@Composable
fun OperationStatusBanner(
    operationState: AsyncOperationState,
    modifier: Modifier = Modifier
) {
    when (operationState) {
        is AsyncOperationState.Idle -> Unit
        is AsyncOperationState.Loading -> {
            Row(
                modifier = modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Асинхронна обробка даних накопичувача...")
            }
        }
        is AsyncOperationState.Success -> {
            Text(
                text = operationState.message,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium,
                modifier = modifier
            )
        }
        is AsyncOperationState.Error -> {
            Text(
                text = operationState.message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = modifier
            )
        }
    }
}