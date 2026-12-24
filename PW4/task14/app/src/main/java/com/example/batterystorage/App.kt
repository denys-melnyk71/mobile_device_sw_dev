package com.example.batterystorage

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun App() {
    val units = remember {
        listOf(
            BatteryStorageUnit(
                id = "bess-1",
                name = "BESS Західний",
                type = "Battery Storage",
                status = "Активний",
                description = "Накопичувач резерву частоти та балансування",
                latitude = 50.4501,
                longitude = 30.5234,
                capacityMwh = 120.0,
                stateOfChargePercent = 84
            ),
            BatteryStorageUnit(
                id = "bess-2",
                name = "BESS Північний",
                type = "Battery Storage",
                status = "Заряджання",
                description = "Модульний комплекс накопичення енергії",
                latitude = 50.4850,
                longitude = 30.5100,
                capacityMwh = 85.0,
                stateOfChargePercent = 62
            ),
            BatteryStorageUnit(
                id = "bess-3",
                name = "BESS Південний",
                type = "Battery Storage",
                status = "Розряджання",
                description = "Пікове покриття навантаження мережі",
                latitude = 50.4150,
                longitude = 30.5400,
                capacityMwh = 150.0,
                stateOfChargePercent = 41
            ),
            BatteryStorageUnit(
                id = "bess-4",
                name = "BESS Східний",
                type = "Battery Storage",
                status = "Обслуговування",
                description = "Планова діагностика комірок BMS",
                latitude = 50.4680,
                longitude = 30.6150,
                capacityMwh = 60.0,
                stateOfChargePercent = 90
            )
        )
    }

    var selectedUnit by remember { mutableStateOf<BatteryStorageUnit?>(units.first()) }
    val listState = rememberLazyListState()

    // Автоматична прокрутка списку до картки, яку обрали натисканням маркера на мапі
    LaunchedEffect(selectedUnit) {
        val targetIndex = selectedUnit?.let { current ->
            units.indexOfFirst { it.id == current.id }
        } ?: -1
        if (targetIndex >= 0) {
            listState.animateScrollToItem(targetIndex)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Battery Storage: інтерактивний список та мапа",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Ліва частина: список систем накопичення енергії (LazyColumn)
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(0.48f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(units, key = { _, unit -> unit.id }) { index, unit ->
                    val isSelected = unit.id == selectedUnit?.id
                    val cardColor by animateColorAsState(
                        targetValue = if (isSelected) Color(0xFFE0F7FA) else Color.White,
                        label = "cardColor"
                    )

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                // Вибір елемента у списку переводить фокус мапи на об'єкт
                                selectedUnit = unit
                            },
                        colors = CardDefaults.cardColors(containerColor = cardColor),
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) Color(0xFF00838F) else Color(0xFFD0D7DE)
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 6.dp else 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "${index + 1}. ${unit.name}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${unit.type} • ${unit.status}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Text(
                                text = "Ємність: ${unit.capacityMwh} МВт·год | SoC: ${unit.stateOfChargePercent}%",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = unit.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF455A64)
                            )
                        }
                    }
                }
            }

            // Права частина: мапа з маркерами
            BatteryStorageMap(
                units = units,
                selectedUnit = selectedUnit,
                onUnitSelected = { selectedUnit = it },
                modifier = Modifier.weight(0.52f)
            )
        }
    }
}