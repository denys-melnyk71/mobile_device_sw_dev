package com.example.task8

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.task8.view.BatteryStorageScreen
import com.example.task8.ui.theme.Task8Theme // Заміни на назву теми свого проєкту
import com.example.task8.viewmodel.EnergyStorageViewModel

/**
 * Точка входу застосунку: ініціалізує edge-to-edge, підключає тему Compose
 * та передає [EnergyStorageViewModel] у головний адаптивний екран [BatteryStorageScreen].
 */
class MainActivity : ComponentActivity() {

    private val storageViewModel: EnergyStorageViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Task8Theme {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    BatteryStorageScreen(viewModel = storageViewModel)
                }
            }
        }
    }
}