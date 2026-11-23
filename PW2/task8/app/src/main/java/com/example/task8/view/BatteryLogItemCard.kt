package com.example.task8.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.task8.domain.BatteryLogEntry
import com.example.task8.domain.StorageEventType


@Composable
fun BatteryLogItemCard(
    entry: BatteryLogEntry,
    modifier: Modifier = Modifier
) {
    val sign = if (entry.energyDeltaKwh > 0) "+" else ""
    val valueColor = when (entry.type) {
        StorageEventType.CHARGE -> MaterialTheme.colorScheme.primary
        StorageEventType.DISCHARGE -> MaterialTheme.colorScheme.error
        StorageEventType.GRID_SYNC -> MaterialTheme.colorScheme.secondary
    }

    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "${entry.type.label} • ${entry.timestampMinutesAgo} хв тому • Тариф ${entry.tariffRatePerKwh} грн/кВт·год",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "$sign${entry.energyDeltaKwh} кВт·год",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = valueColor
            )
        }
    }
}