package com.example.fourthwall.data.remote

import android.content.Context
import com.example.fourthwall.BuildConfig
import com.example.fourthwall.data.local.TokenManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object ApiConfig {

    // Diatur per build type di app/build.gradle.kts:
    // debug (emulator) -> http://10.0.2.2:3000/api/
    // release (HP)     -> http://IP_LAPTOP:3000/api/
    // Wajib diakhiri "/" agar path relatif Retrofit tersambung benar.
    val BASE_URL: String = BuildConfig.BASE_URL

    private lateinit var tokenManager: TokenManager

    // Dipanggil sekali saat aplikasi dibuka.
    fun init(context: Context) {
        tokenManager = TokenManager(context)
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private fun clientBuilder() = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)

    private fun buildRetrofit(client: OkHttpClient) = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    // Khusus refresh, tanpa authenticator supaya tidak berputar tanpa henti.
    private val refreshApi: AuthApi by lazy {
        val client = clientBuilder().addInterceptor(loggingInterceptor).build()
        buildRetrofit(client).create(AuthApi::class.java)
    }

    val retrofit: Retrofit by lazy {
        val client = clientBuilder()
            .addInterceptor(AuthInterceptor(tokenManager))
            .addInterceptor(loggingInterceptor)
            .authenticator(TokenAuthenticator(tokenManager, refreshApi))
            .build()
        buildRetrofit(client)
    }
}