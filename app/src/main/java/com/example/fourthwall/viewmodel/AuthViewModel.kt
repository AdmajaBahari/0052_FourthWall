package com.example.fourthwall.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fourthwall.data.local.TokenManager
import com.example.fourthwall.data.model.LoginResponse
import com.example.fourthwall.data.model.RegisterResponse
import com.example.fourthwall.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val namaError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val konfirmasiError: String? = null,
    val loginResponse: LoginResponse? = null,
    val registerResponse: RegisterResponse? = null
)

private val EMAIL_REGEX = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val authRepository = AuthRepository()
    private val tokenManager = TokenManager(application)

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        val checked = AuthUiState(
            emailError = validateEmail(email),
            passwordError = if (password.isEmpty()) "Password wajib diisi" else null
        )
        if (checked.emailError != null || checked.passwordError != null) {
            _uiState.value = checked
            return
        }

        _uiState.value = AuthUiState(isLoading = true)
        viewModelScope.launch {
            authRepository.login(email, password)
                .onSuccess { response ->
                    try {
                        tokenManager.saveSession(
                            accessToken = response.accessToken,
                            refreshToken = response.refreshToken,
                            user = response.user
                        )
                        _uiState.value = AuthUiState(loginResponse = response)
                    } catch (e: Exception) {
                        _uiState.value = AuthUiState(errorMessage = "Gagal menyimpan sesi login")
                    }
                }
                .onFailure { _uiState.value = AuthUiState(errorMessage = it.message) }
        }
    }

    fun register(nama: String, email: String, password: String, konfirmasi: String) {
        val checked = AuthUiState(
            namaError = if (nama.length !in 3..100) "Nama harus 3 sampai 100 karakter" else null,
            emailError = validateEmail(email),
            passwordError = if (password.length < 8) "Password minimal 8 karakter" else null,
            konfirmasiError = if (konfirmasi != password) "Konfirmasi password tidak sama" else null
        )
        val hasError = listOf(
            checked.namaError,
            checked.emailError,
            checked.passwordError,
            checked.konfirmasiError
        ).any { it != null }
        if (hasError) {
            _uiState.value = checked
            return
        }

        _uiState.value = AuthUiState(isLoading = true)
        viewModelScope.launch {
            authRepository.register(nama, email, password)
                .onSuccess { _uiState.value = AuthUiState(registerResponse = it) }
                .onFailure { _uiState.value = AuthUiState(errorMessage = it.message) }
        }
    }

    private fun validateEmail(email: String): String? = when {
        email.isBlank() -> "Email wajib diisi"
        !EMAIL_REGEX.matches(email) -> "Format email tidak valid"
        else -> null
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            namaError = null,
            emailError = null,
            passwordError = null,
            konfirmasiError = null
        )
    }

    fun resetState() {
        _uiState.value = AuthUiState()
    }
}