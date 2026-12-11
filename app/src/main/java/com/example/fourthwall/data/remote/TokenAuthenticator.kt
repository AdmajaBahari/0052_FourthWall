package com.example.fourthwall.data.remote

import com.example.fourthwall.data.local.TokenManager
import com.example.fourthwall.data.model.RefreshTokenRequest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import java.io.IOException

class TokenAuthenticator(
    private val tokenManager: TokenManager,
    private val refreshApi: AuthApi
) : Authenticator {

    // Dipanggil OkHttp hanya saat server membalas 401.
    @Synchronized
    override fun authenticate(route: Route?, response: Response): Request? {
        // Request tanpa token (misalnya salah password saat login) tidak perlu refresh.
        val failedHeader = response.request.header("Authorization") ?: return null
        // Sudah pernah diulang dan tetap 401, berhenti.
        if (response.priorResponse != null) return null

        val newToken = runBlocking {
            val current = tokenManager.accessToken.first()
            when {
                current == null -> null
                // Request lain sudah lebih dulu memperbarui token.
                failedHeader != "Bearer $current" -> current
                else -> refreshAccessToken()
            }
        } ?: return null

        return response.request.newBuilder()
            .header("Authorization", "Bearer $newToken")
            .build()
    }

    private suspend fun refreshAccessToken(): String? {
        val refreshToken = tokenManager.refreshToken.first() ?: return null
        return try {
            val result = refreshApi.refreshToken(RefreshTokenRequest(refreshToken))
            val body = result.body()
            if (result.isSuccessful && body != null) {
                tokenManager.saveAccessToken(body.accessToken)
                body.accessToken
            } else {
                if (result.code() == 401) tokenManager.clearSession()
                null
            }
        } catch (e: IOException) {
            // Jaringan putus: sesi jangan dihapus.
            null
        }
    }
}