package com.example.fourthwall.data.remote

import com.example.fourthwall.data.local.TokenManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val tokenManager: TokenManager) : Interceptor {

    private val publicPaths = listOf("/auth/login", "/auth/register", "/auth/refresh")

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val isPublic = publicPaths.any { request.url.encodedPath.endsWith(it) }
        if (isPublic) return chain.proceed(request)

        val token = runBlocking { tokenManager.accessToken.first() }
            ?: return chain.proceed(request)

        val authorized = request.newBuilder()
            .header("Authorization", "Bearer $token")
            .build()
        return chain.proceed(authorized)
    }
}