package com.example.batterystorage

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Основний екран авторизованого користувача для перегляду захищених даних Battery Storage.
 *
 * Показує поточну роль та токен, дозволяє завантажити захищену телеметрію або протестувати
 * поведінку при невалідному/відсутньому токені, вбудовує [AdminBatterySection] та містить
 * елементи керування сесією (`Logout` і скидання токена).
 *
 * @param role поточна роль користувача.
 * @param token поточний токен авторизації або `null`, якщо він відсутній.
 * @param protectedData захищені показники системи накопичення енергії або `null`.
 * @param adminUnits список модулів накопичувачів для адміністратора або `null`.
 * @param onLoadProtectedData колбек для завантаження захищених даних.
 * @param onSimulateInvalidToken колбек для перевірки реакції системи на невалідний токен.
 * @param onLoadAdminUnits колбек для завантаження адміністративних модулів.
 * @param onTriggerRebalance колбек для запуску балансування накопичувачів.
 * @param onLogout колбек для повного виходу із сесії.
 * @param onClearTokenForTest колбек для очищення токена з метою тестування запитів без токена.
 * @param modifier опціональний [Modifier] для зовнішнього оформлення блоку.
 */
@Composable
fun ProtectedBatterySection(
    role: String?,
    token: String?,
    protectedData: ProtectedBatteryMessage?,
    adminUnits: List<BatteryStorageUnit>?,
    onLoadProtectedData: () -> Unit,
    onSimulateInvalidToken: () -> Unit,
    onLoadAdminUnits: () -> Unit,
    onTriggerRebalance: () -> Unit,
    onLogout: () -> Unit,
    onClearTokenForTest: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "Авторизовано як: ${role ?: "UNKNOWN"}",
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = "Токен: ${token ?: "відсутній"}",
            style = MaterialTheme.typography.bodySmall
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onLoadProtectedData,
                modifier = Modifier.weight(1f)
            ) {
                Text("Load Protected Data")
            }

            OutlinedButton(onClick = onSimulateInvalidToken) {
                Text("Тест невалідного токена")
            }
        }

        protectedData?.let { info ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(info.message, style = MaterialTheme.typography.bodyMedium)
                    Text("Частота мережі: ${info.gridFrequencyHz} Гц")
                    Text("Загальний рівень заряду (SoC): ${info.overallStateOfChargePercent}%")
                }
            }
        }

        AdminBatterySection(
            role = role,
            adminUnits = adminUnits,
            onLoadAdminUnits = onLoadAdminUnits,
            onTriggerRebalance = onTriggerRebalance
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onLogout) {
                Text("Logout")
            }
            OutlinedButton(onClick = onClearTokenForTest) {
                Text("Скинути токен (без токена)")
            }
        }
    }
}