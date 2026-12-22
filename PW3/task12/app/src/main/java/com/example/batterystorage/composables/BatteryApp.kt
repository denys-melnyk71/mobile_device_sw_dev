package com.example.batterystorage.composables

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.batterystorage.battery.BatteryViewModel

/**
 * Екран просунутого рівня (заняття 12) для «Системи накопичення енергії (Battery Storage)».
 * Відображає стан батареї, кнопки запиту з retry та симуляції помилок, а також сповіщення у Snackbar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BatteryApp() {
    val context = LocalContext.current
    val viewModel = remember { BatteryViewModel(context) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel.errorMessage) {
        viewModel.errorMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(title = { Text("Battery Storage") })
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Button(onClick = { viewModel.fetchBatteryStatusWithRetry() }) {
                Text("Отримати стан батареї (з retry)")
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(onClick = { viewModel.fetchError(500) }) {
                Text("Симулювати помилку 500")
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedButton(onClick = { viewModel.fetchError(404) }) {
                Text("Симулювати помилку 404")
            }

            if (viewModel.isLoading) {
                Spacer(modifier = Modifier.height(16.dp))
                CircularProgressIndicator()
            }

            Spacer(modifier = Modifier.height(20.dp))

            viewModel.batteryStatus?.let { status ->
                Text("Час: ${status.timestamp}")
                Text("Рівень заряду (SoC): ${status.stateOfChargePercent}%")
                Text("Доступна ємність: ${status.availableCapacityMwh} МВт·год")
                Text("Статус: ${status.status}")
            }
        }
    }
}