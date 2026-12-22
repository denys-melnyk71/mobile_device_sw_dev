package com.example.batterystorage.battery

import android.content.Context
import android.util.Log
import retrofit2.HttpException
import java.io.File
import java.io.FileOutputStream

/**
 * Централізований обробник помилок просунутого рівня:
 * формує зрозумілі повідомлення за HTTP-кодами, пише в Logcat та зберігає у `battery_error_log.txt`.
 */
object ErrorHandler {

    fun logError(context: Context, message: String) {
        try {
            val file = File(context.filesDir, "battery_error_log.txt")
            FileOutputStream(file, true).bufferedWriter().use { writer ->
                writer.write("${System.currentTimeMillis()}: $message\n")
            }
        } catch (e: Exception) {
            Log.e("BatteryErrorHandler", "Cannot log error: ${e.localizedMessage}")
        }
    }

    fun handleException(context: Context, e: Throwable): String {
        val message = when (e) {
            is HttpException -> when (e.code()) {
                400 -> "Некоректний запит до контролера Battery Storage"
                403 -> "Недостатньо прав для доступу до накопичувача"
                404 -> "Дані накопичувача не знайдено"
                500 -> "Внутрішня помилка сервера, спробуйте пізніше"
                503 -> "Сервіс Battery Storage тимчасово недоступний"
                else -> "Помилка сервера: ${e.code()}"
            }
            else -> "Помилка мережі: ${e.localizedMessage ?: "невідомий збій"}"
        }

        Log.e("BatteryErrorHandler", message)
        logError(context, message)
        return message
    }
}