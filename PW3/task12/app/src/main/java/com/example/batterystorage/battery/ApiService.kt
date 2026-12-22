package com.example.batterystorage.battery

import retrofit2.http.GET
import retrofit2.http.Path

/**
 * Retrofit API-сервіс для отримання стану Battery Storage та симуляції помилок сервера.
 */
interface ApiService {

    @GET("battery/status")
    suspend fun getBatteryStatus(): BatteryStatusResponse

    @GET("battery/error/{code}")
    suspend fun getError(@Path("code") code: Int): ErrorMessage
}