package com.example.fourthwall.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fourthwall.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val isSavingName: Boolean = false,
    val isSavingPassword: Boolean = false,
    val namaError: String? = null,
    val passwordLamaError: String? = null,
    val passwordBaruError: String? = null,
    val konfirmasiError: String? = null,
    val notice: String? = null,
    val error: String? = null,
    val clearPasswordTick: Int = 0
)

class SettingsViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    fun clearMessages() {
        _uiState.update {
            it.copy(
                namaError = null,
                passwordLamaError = null,
                passwordBaruError = null,
                konfirmasiError = null,
                notice = null,
                error = null
            )
        }
    }

    fun updateName(nama: String, onSuccessNama: (String) -> Unit) {
        val trimmed = nama.trim()
        if (trimmed.length !in 3..100) {
            _uiState.update {
                it.copy(
                    namaError = "Nama pengguna harus 3 sampai 100 karakter",
                    notice = null,
                    error = null
                )
            }
            return
        }

        if (_uiState.value.isSavingName) return
        _uiState.update { it.copy(isSavingName = true, namaError = null, notice = null, error = null) }

        viewModelScope.launch {
            repository.updateProfile(trimmed)
                .onSuccess { profile ->
                    onSuccessNama(profile.nama)
                    _uiState.update {
                        it.copy(
                            isSavingName = false,
                            notice = "Nama pengguna berhasil diperbarui"
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isSavingName = false, error = err.message)
                    }
                }
        }
    }

    fun updatePassword(
        passwordLama: String,
        passwordBaru: String,
        konfirmasi: String
    ) {
        val lamaErr = if (passwordLama.isEmpty()) "Password lama wajib diisi" else null
        val baruErr = if (passwordBaru.length < 8) "Password baru minimal 8 karakter" else null
        val konfErr = if (konfirmasi != passwordBaru) "Konfirmasi password baru tidak sama" else null

        if (lamaErr != null || baruErr != null || konfErr != null) {
            _uiState.update {
                it.copy(
                    passwordLamaError = lamaErr,
                    passwordBaruError = baruErr,
                    konfirmasiError = konfErr,
                    notice = null,
                    error = null
                )
            }
            return
        }

        if (_uiState.value.isSavingPassword) return
        _uiState.update {
            it.copy(
                isSavingPassword = true,
                passwordLamaError = null,
                passwordBaruError = null,
                konfirmasiError = null,
                notice = null,
                error = null
            )
        }

        viewModelScope.launch {
            repository.updatePassword(passwordLama, passwordBaru, konfirmasi)
                .onSuccess { response ->
                    _uiState.update {
                        it.copy(
                            isSavingPassword = false,
                            notice = response.message,
                            clearPasswordTick = it.clearPasswordTick + 1
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isSavingPassword = false, error = err.message)
                    }
                }
        }
    }
}
