package com.example.batterystorage

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun BatteryStorageMap(
    units: List<BatteryStorageUnit>,
    selectedUnit: BatteryStorageUnit?,
    onUnitSelected: (BatteryStorageUnit) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFECEFF1))
            .border(1.dp, Color(0xFFB0BEC5), RoundedCornerShape(12.dp))
            .padding(12.dp)
    ) {
        Text(
            text = "Мапа об'єктів Battery Storage",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        selectedUnit?.let { focused ->
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Фокус: ${focused.name} (${focused.latitude}, ${focused.longitude})",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF006064),
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFFDDE8EC))
                .padding(8.dp)
        ) {
            val markerWidth = 76.dp
            val markerHeight = 64.dp
            val maxX = (maxWidth - markerWidth).coerceAtLeast(0.dp)
            val maxY = (maxHeight - markerHeight).coerceAtLeast(0.dp)

            val minLat = units.minOf { it.latitude }
            val maxLat = units.maxOf { it.latitude }
            val minLon = units.minOf { it.longitude }
            val maxLon = units.maxOf { it.longitude }

            val latSpan = (maxLat - minLat).takeIf { it > 0.0 } ?: 1.0
            val lonSpan = (maxLon - minLon).takeIf { it > 0.0 } ?: 1.0

            units.forEachIndexed { idx, unit ->
                val isSelected = unit.id == selectedUnit?.id
                // Нормалізовані координати (0f..1f) у межах мапи
                val xFrac = ((unit.longitude - minLon) / lonSpan).toFloat().coerceIn(0f, 1f)
                val yFrac = (1.0 - (unit.latitude - minLat) / latSpan).toFloat().coerceIn(0f, 1f)

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .widthIn(max = markerWidth)
                        .offset(x = maxX * xFrac, y = maxY * yFrac)
                        .clickable {
                            // Натискання на маркер відкриває/виділяє пов'язану картку у списку
                            onUnitSelected(unit)
                        }
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (isSelected) 34.dp else 26.dp)
                            .clip(CircleShape)
                            .background(if (isSelected) Color(0xFFD32F2F) else Color(0xFF1565C0))
                            .border(
                                width = if (isSelected) 3.dp else 1.5.dp,
                                color = Color.White,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${idx + 1}",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = unit.name.removePrefix("BESS "),
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) Color(0xFFB71C1C) else Color(0xFF263238),
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color.White.copy(alpha = 0.85f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}