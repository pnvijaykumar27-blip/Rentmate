package com.smamove.rentmate.data.remote

import android.os.Build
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

    // Default base URLs
    const val EMULATOR_BASE_URL = "http://10.0.2.2:8000/api/"
    const val DEVICE_BASE_URL = "http://172.23.54.51:8000/api/"
    const val DEFAULT_BASE_URL = DEVICE_BASE_URL

    private var currentBaseUrl: String? = null
    private var retrofitInstance: Retrofit? = null
    private var apiServiceInstance: ApiService? = null

    private fun isEmulator(): Boolean {
        val fingerprint = Build.FINGERPRINT ?: ""
        val model = Build.MODEL ?: ""
        val manufacturer = Build.MANUFACTURER ?: ""
        val brand = Build.BRAND ?: ""
        val device = Build.DEVICE ?: ""
        val product = Build.PRODUCT ?: ""
        return (fingerprint.startsWith("generic")
                || fingerprint.startsWith("unknown")
                || model.contains("google_sdk")
                || model.contains("Emulator")
                || model.contains("Android SDK built for x86")
                || manufacturer.contains("Genymotion")
                || (brand.startsWith("generic") && device.startsWith("generic"))
                || "google_sdk" == product)
    }

    fun getBaseUrl(): String {
        val custom = runCatching { TokenManager.getCustomBaseUrl() }.getOrNull()
        if (!custom.isNullOrBlank()) {
            return custom
        }
        if (currentBaseUrl != null) {
            return currentBaseUrl!!
        }
        val defaultUrl = if (isEmulator()) EMULATOR_BASE_URL else DEVICE_BASE_URL
        currentBaseUrl = defaultUrl
        return defaultUrl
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
        val explicitAuth = originalRequest.header("Authorization")?.trim()
        val token = TokenManager.getToken()?.trim()

        val requestBuilder = originalRequest.newBuilder()
            .header("Accept", "application/json")

        if (!explicitAuth.isNullOrBlank()) {
            val rawExplicit = explicitAuth.removePrefix("Bearer ").trim()
            requestBuilder.header("Authorization", "Bearer $rawExplicit")
            requestBuilder.header("X-Authorization", "Bearer $rawExplicit")
            requestBuilder.header("X-Bearer-Token", rawExplicit)
            Log.d(TAG, "Request [${originalRequest.method}] ${originalRequest.url} with explicit Bearer token (${rawExplicit.take(8)}...)")
        } else if (!token.isNullOrBlank()) {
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
