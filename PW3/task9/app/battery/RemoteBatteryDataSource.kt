package com.example.batterystorage.battery

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Віддалене джерело даних (Remote Data Source).
 * Інкапсулює налаштування Retrofit + Gson та перетворює мережеві винятки на Result<T>.
 */
class RemoteBatteryDataSource(
    baseUrl: String = "http://10.0.2.2:5156/"
) {
    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val apiService: BatteryApiService =
        retrofit.create(BatteryApiService::class.java)

    /** Отримує повний перелік записів системи накопичення енергії з сервера. */
    suspend fun fetchAll(): Result<List<BatteryStorageRecord>> = try {
        Result.success(apiService.getRecords())
    } catch (e: Exception) {
        Result.failure(e)
    }

    /** Відправляє новий запис стану/прогнозу накопичувача на сервер. */
    suspend fun addRecord(record: BatteryStorageRecord): Result<BatteryStorageRecord> = try {
        val response = apiService.addRecord(record)
        val body = response.body()
        if (response.isSuccessful && body != null) {
            Result.success(body)
        } else {
            Result.failure(Exception("Add battery record failed: HTTP ${response.code()}"))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    /** Оновлює існуючий запис накопичувача на сервері. */
    suspend fun updateRecord(
        id: Int,
        record: BatteryStorageRecord
    ): Result<BatteryStorageRecord> = try {
        val response = apiService.updateRecord(id, record)
        val body = response.body()
        if (response.isSuccessful && body != null) {
            Result.success(body)
        } else {
            Result.failure(Exception("Update battery record failed: HTTP ${response.code()}"))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    /** Видаляє запис накопичувача за ідентифікатором на сервері. */
    suspend fun deleteRecord(id: Int): Result<Boolean> = try {
        val response = apiService.deleteRecord(id)
        if (response.isSuccessful) {
            Result.success(true)
        } else {
            Result.failure(Exception("Delete battery record failed: HTTP ${response.code()}"))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }
}