package com.example.fourthwall.repository

import com.example.fourthwall.data.model.LoginRequest
import com.example.fourthwall.data.model.RegisterRequest
import com.example.fourthwall.data.remote.ApiConfig
import com.example.fourthwall.data.remote.AuthApi

class AuthRepository {

    private val authApi = ApiConfig.retrofit.create(AuthApi::class.java)

    suspend fun register(nama: String, email: String, password: String) =
        safeApiCall("Registrasi gagal") {
            authApi.register(RegisterRequest(nama, email, password))
        }

    suspend fun login(email: String, password: String) =
        safeApiCall("Login gagal") { authApi.login(LoginRequest(email, password)) }

    suspend fun getProfile() =
        safeApiCall("Gagal mengambil profil") { authApi.getProfile() }
}