package com.smamove.rentmate.data.remote

import android.util.Log
import com.smamove.rentmate.data.local.TokenManager
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiClient {
    private const val TAG = "ApiClient"

    // Default base URL for real Android device connecting over Wi-Fi to laptop IPv4 address
    const val DEFAULT_BASE_URL = "http://172.23.54.51:8000/api/"

    private var currentBaseUrl: String = DEFAULT_BASE_URL
    private var retrofitInstance: Retrofit? = null
    private var apiServiceInstance: ApiService? = null

    fun getBaseUrl(): String {
        return TokenManager.getCustomBaseUrl() ?: currentBaseUrl
    }

    fun setBaseUrl(newUrl: String) {
        val sanitized = if (newUrl.endsWith("/")) newUrl else "$newUrl/"
        currentBaseUrl = sanitized
        TokenManager.setCustomBaseUrl(sanitized)
        // Reset retrofit instance to re-initialize with new URL
        retrofitInstance = null
        apiServiceInstance = null
    }

    private val authInterceptor = Interceptor { chain ->
        val originalRequest = chain.request()
        val token = TokenManager.getToken()?.trim()

        val requestBuilder = originalRequest.newBuilder()
            .header("Accept", "application/json")

        if (!token.isNullOrBlank()) {
            requestBuilder.header("Authorization", "Bearer $token")
            requestBuilder.header("X-Authorization", "Bearer $token")
            requestBuilder.header("X-Bearer-Token", token)
            Log.d(TAG, "Request [${originalRequest.method}] ${originalRequest.url} with Bearer token (${token.take(8)}...)")
        } else {
            Log.w(TAG, "Request [${originalRequest.method}] ${originalRequest.url} without Bearer token")
        }

        val response = chain.proceed(requestBuilder.build())

        // Check for 401 Unauthorized / Token expiration
        if (response.code == 401) {
            Log.w(TAG, "Server returned 401 Unauthorized on [${originalRequest.method}] ${originalRequest.url}")
        }

        response
    }

    private val loggingInterceptor = HttpLoggingInterceptor { message ->
        Log.d(TAG, message)
    }.apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    val apiService: ApiService
        get() {
            if (apiServiceInstance == null) {
                val url = getBaseUrl()
                val retrofit = Retrofit.Builder()
                    .baseUrl(url)
                    .client(okHttpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()

                retrofitInstance = retrofit
                apiServiceInstance = retrofit.create(ApiService::class.java)
            }
            return apiServiceInstance!!
        }
}

