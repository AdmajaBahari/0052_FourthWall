package com.example.fourthwall.repository

import com.example.fourthwall.data.model.LoginRequest
import com.example.fourthwall.data.model.RegisterRequest
import com.example.fourthwall.data.model.UpdatePasswordRequest
import com.example.fourthwall.data.model.UpdateProfileRequest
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

    suspend fun updateProfile(nama: String) =
        safeApiCall("Gagal mengubah nama pengguna") {
            authApi.updateProfile(UpdateProfileRequest(nama))
        }

    suspend fun updatePassword(
        passwordLama: String,
        passwordBaru: String,
        konfirmasiPassword: String
    ) = safeApiCall("Gagal mengubah password") {
        authApi.updatePassword(
            UpdatePasswordRequest(passwordLama, passwordBaru, konfirmasiPassword)
        )
    }
}