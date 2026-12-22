package com.example.batterystorage.battery

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Клієнт Retrofit для Battery Storage з опціональним локальним мок-інтерсептором.
 */
object RetrofitClient {
    private const val BASE_URL = "http://10.0.2.2:5156/"
    private const val USE_MOCK_INTERCEPTOR = true

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .apply {
                if (USE_MOCK_INTERCEPTOR) {
                    addInterceptor(MockInterceptor(failFirstStatusAttempts = 2))
                }
            }
            .build()
    }

    val api: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}