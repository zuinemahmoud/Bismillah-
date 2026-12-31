package com.example.data.remote

import okhttp3.ConnectionPool
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

/**
 * Shared OkHttpClient connection & dispatcher pool for the entire app.
 * Calling `base.newBuilder()` reuses the single underlying ConnectionPool,
 * Dispatcher thread pool, and SSL/socket cache across AI, Quran, Tafsir,
 * Hadith, Shamela, AlAdhan, Overpass, Radio, and Book clients — dramatically
 * cutting RAM, file descriptors, and TLS handshake latency.
 */
object AppHttpClients {

    val sharedBase: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectionPool(ConnectionPool(6, 3, TimeUnit.MINUTES))
            .connectTimeout(12, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    fun newBuilder(): OkHttpClient.Builder = sharedBase.newBuilder()
}
