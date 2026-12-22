package com.example.batterystorage

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BatteryChargingFull
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Секція інтерфейсу, що адаптується під роль користувача для роботи з модулями Battery Storage.
 *
 * Для ролі `ADMIN` відображає кнопки завантаження списку модулів та запуску балансування,
 * а також прокручуваний список карток із характеристиками кожного накопичувача.
 * Для інших ролей (зокрема `USER`) приховує елементи керування та виводить інформаційне повідомлення.
 *
 * @param role поточна роль авторизованого користувача (`ADMIN`, `USER` або `null`).
 * @param adminUnits список модулів накопичення енергії для адміністратора або `null`, якщо ще не завантажений.
 * @param onLoadAdminUnits колбек для запиту списку модулів накопичувачів.
 * @param onTriggerRebalance колбек для запуску операції балансування накопичувачів.
 * @param modifier опціональний [Modifier] для зовнішнього оформлення секції.
 */
@Composable
fun AdminBatterySection(
    role: String?,
    adminUnits: List<BatteryStorageUnit>?,
    onLoadAdminUnits: () -> Unit,
    onTriggerRebalance: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (role == "ADMIN") {
        Column(modifier = modifier.fillMaxWidth()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Панель адміністратора Battery Storage",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onLoadAdminUnits) {
                    Text("Load Admin Units")
                }

                Button(onClick = onTriggerRebalance) {
                    Text("Балансувати")
                }
            }

            adminUnits?.let { units ->
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(modifier = Modifier.weight(1f, fill = false)) {
                    items(units) { unit ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.BatteryChargingFull,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(unit.name, style = MaterialTheme.typography.titleSmall)
                                    Text("Ємність: ${unit.capacityMwh} МВт·год | Заряд: ${unit.chargePercent}%")
                                    Text("Статус: ${unit.status}", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    } else {
        Column(modifier = modifier.fillMaxWidth()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Режим користувача (USER): керування модулями та балансування приховані.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}