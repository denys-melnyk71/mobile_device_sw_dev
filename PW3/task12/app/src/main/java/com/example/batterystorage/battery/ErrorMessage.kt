package com.example.batterystorage.battery

/**
 * Модель тестового повідомлення про помилку від сервера (для ендпоінту симуляції HTTP-кодів).
 */
data class ErrorMessage(
    val msg: String
)