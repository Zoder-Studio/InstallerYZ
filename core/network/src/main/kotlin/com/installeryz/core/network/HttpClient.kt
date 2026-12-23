package com.installeryz.core.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import java.util.concurrent.TimeUnit

/** Provides a shared, configured OkHttpClient instance. */
object HttpClient {
    private val client: OkHttpClient = OkHttpClient.Builder()
        .addInterceptor(
            HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BASIC)
        )
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    val instance: OkHttpClient get() = client
}

/** Preference: HTTPS is preferred; HTTP only allowed as fallback with warning. */
object UrlPolicy {
    fun isHttps(url: String): Boolean = url.lowercase().startsWith("https://")
    fun toHttps(url: String): String = if (isHttps(url)) url else url.replaceFirst("http://", "https://")
}
