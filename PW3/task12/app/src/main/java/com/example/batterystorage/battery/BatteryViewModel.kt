package com.example.batterystorage.battery

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import retrofit2.HttpException

/**
 * ViewModel просунутого рівня для заняття 12:
 * перевіряє мережу, виконує повторні спроби (retry) при тимчасових збоях і передає помилки у UI.
 */
class BatteryViewModel(private val context: Context) : ViewModel() {

    var batteryStatus by mutableStateOf<BatteryStatusResponse?>(null)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    private val maxRetries = 3
    private val retryDelay = 2000L

    fun fetchBatteryStatusWithRetry() {
        if (!isInternetAvailable(context)) {
            val msg = "Немає підключення до Інтернету"
            errorMessage = msg
            ErrorHandler.logError(context, msg)
            return
        }

        viewModelScope.launch {
            isLoading = true
            var attempt = 0
            while (attempt < maxRetries) {
                try {
                    val response = RetrofitClient.api.getBatteryStatus()
                    batteryStatus = response
                    errorMessage = null
                    isLoading = false
                    return@launch
                } catch (e: Throwable) {
                    attempt++
                    errorMessage = ErrorHandler.handleException(context, e)

                    val isRetryableHttp = e is HttpException && (e.code() == 500 || e.code() == 503)
                    if (isRetryableHttp || e !is HttpException) {
                        if (attempt < maxRetries) {
                            delay(retryDelay)
                            continue
                        }
                    }
                    break
                }
            }
            isLoading = false
        }
    }

    fun fetchError(code: Int) {
        if (!isInternetAvailable(context)) {
            val msg = "Немає підключення до Інтернету"
            errorMessage = msg
            ErrorHandler.logError(context, msg)
            return
        }

        viewModelScope.launch {
            isLoading = true
            try {
                RetrofitClient.api.getError(code)
            } catch (e: Throwable) {
                errorMessage = ErrorHandler.handleException(context, e)
            } finally {
                isLoading = false
            }
        }
    }
}