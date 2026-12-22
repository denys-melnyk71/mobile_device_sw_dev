package com.example.batterystorage.battery

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/**
 * Контракт REST API для взаємодії із сервером моніторингу та прогнозування
 * системи накопичення енергії (Battery Storage).
 */
interface BatteryApiService {

    @GET("battery-storage/records")
    suspend fun getRecords(): List<BatteryStorageRecord>

    @POST("battery-storage/records")
    suspend fun addRecord(@Body record: BatteryStorageRecord): Response<BatteryStorageRecord>

    @PUT("battery-storage/records/{id}")
    suspend fun updateRecord(
        @Path("id") id: Int,
        @Body record: BatteryStorageRecord
    ): Response<BatteryStorageRecord>

    @DELETE("battery-storage/records/{id}")
    suspend fun deleteRecord(@Path("id") id: Int): Response<Unit>
}