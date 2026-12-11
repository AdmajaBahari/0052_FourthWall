package com.example.fourthwall.repository

import com.example.fourthwall.data.model.*
import com.example.fourthwall.data.remote.ApiConfig
import com.example.fourthwall.data.remote.AuthApi
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Response
import java.io.IOException

class AuthRepository {

    private val authApi = ApiConfig.retrofit.create(AuthApi::class.java)

    suspend fun register(nama: String, email: String, password: String): Result<RegisterResponse> {
        return safeCall("Registrasi gagal") {
            authApi.register(RegisterRequest(nama, email, password))
        }
    }

    suspend fun login(email: String, password: String): Result<LoginResponse> {
        return safeCall("Login gagal") {
            authApi.login(LoginRequest(email, password))
        }
    }

    suspend fun refreshToken(refreshToken: String): Result<RefreshTokenResponse> {
        return safeCall("Refresh token gagal") {
            authApi.refreshToken(RefreshTokenRequest(refreshToken))
        }
    }

    suspend fun getProfile(): Result<ProfileResponse> {
        return safeCall("Gagal mengambil profil") {
            authApi.getProfile()
        }
    }

    // Satu tempat untuk semua pemanggilan API: sukses -> body, gagal -> pesan yang rapi.
    private suspend fun <T> safeCall(
        defaultError: String,
        call: suspend () -> Response<T>
    ): Result<T> {
        return withContext(Dispatchers.IO) {
            try {
                val response = call()
                val body = response.body()
                if (response.isSuccessful && body != null) {
                    Result.success(body)
                } else {
                    Result.failure(Exception(parseError(response, defaultError)))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                Result.failure(Exception("Tidak dapat terhubung ke server"))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    // Ambil field "message" dari body error backend; kalau gagal dibaca, pakai pesan default.
    private fun <T> parseError(response: Response<T>, defaultError: String): String {
        return try {
            val raw = response.errorBody()?.string()
            if (raw.isNullOrBlank()) {
                defaultError
            } else {
                Gson().fromJson(raw, ErrorResponse::class.java)?.message ?: defaultError
            }
        } catch (e: Exception) {
            defaultError
        }
    }
}
