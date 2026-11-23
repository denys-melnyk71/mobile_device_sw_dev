package com.example.task8.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.task8.domain.EnergyStorageSummary


/**
 * Картка агрегованих показників системи накопичення енергії.
 */
@Composable
fun SummaryCard(
    summary: EnergyStorageSummary,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Система накопичення (${summary.currentChargePercent}%)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                if (summary.isFromCache) {
                    Text(
                        text = "Кеш",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }

            Text("Запас енергії: ${summary.currentEnergyKwh} / ${summary.batteryCapacityKwh} кВт·год")
            Text("Середнє навантаження: ${summary.avgLoadKw} кВт")
            Text("Прогноз автономності: ${summary.estimatedAutonomyHours} год")
            Text("Чистий баланс подій: ${summary.netEnergyBalanceKwh} кВт·год")
            Text("Тарифний ефект: ${summary.estimatedCostImpactEur} грн")
        }
    }
}