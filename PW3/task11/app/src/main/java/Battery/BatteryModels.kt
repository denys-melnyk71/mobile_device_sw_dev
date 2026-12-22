package com.example.batterystorage

import com.google.gson.annotations.SerializedName

/**
 * Запит на автентифікацію користувача.
 */
data class LoginRequest(
    @SerializedName("Username") val username: String,
    @SerializedName("Password") val password: String
)

/**
 * Відповідь сервера/mock-сервісу після успішного логіну.
 * Містить токен (у mock-форматі з роллю та строком дії) і роль користувача.
 */
data class LoginResponse(
    val token: String,
    val role: String
)

/**
 * Захищене повідомлення про стан системи накопичення енергії (доступне авторизованим користувачам).
 */
data class ProtectedBatteryMessage(
    val message: String,
    val gridFrequencyHz: Double,
    val overallStateOfChargePercent: Int
)

/**
 * Модель комірки / модуля накопичення енергії (Battery Storage Unit),
 * що відображається у розширеному/адміністративному розділі UI.
 */
data class BatteryStorageUnit(
    val id: Int,
    val name: String,
    val capacityMwh: Double,
    val chargePercent: Int,
    val status: String
)