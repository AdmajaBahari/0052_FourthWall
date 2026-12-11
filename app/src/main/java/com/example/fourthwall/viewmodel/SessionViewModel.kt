package com.example.fourthwall.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fourthwall.data.local.TokenManager
import com.example.fourthwall.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

sealed interface SessionState {
    data object Loading : SessionState
    data object LoggedOut : SessionState
    data class LoggedIn(val nama: String, val role: String) : SessionState
    data class Failed(val message: String) : SessionState
}

class SessionViewModel(application: Application) : AndroidViewModel(application) {

    private val authRepository = AuthRepository()
    private val tokenManager = TokenManager(application)

    private val _state = MutableStateFlow<SessionState>(SessionState.Loading)
    val state: StateFlow<SessionState> = _state.asStateFlow()

    init {
        // Pantau token: muncul saat login, hilang saat logout atau sesi habis.
        viewModelScope.launch {
            tokenManager.accessToken
                .map { it != null }
                .distinctUntilChanged()
                .collectLatest { hasToken ->
                    if (hasToken) loadProfile() else _state.value = SessionState.LoggedOut
                }
        }
    }

    private suspend fun loadProfile() {
        _state.value = SessionState.Loading
        authRepository.getProfile()
            .onSuccess { _state.value = SessionState.LoggedIn(it.nama, it.role) }
            .onFailure {
                _state.value = SessionState.Failed("Tidak dapat terhubung ke server")
            }
    }

    fun retry() {
        viewModelScope.launch { loadProfile() }
    }

    fun updateNama(nama: String) {
        val current = _state.value
        if (current is SessionState.LoggedIn) {
            _state.value = current.copy(nama = nama)
        }
    }

    fun logout() {
        viewModelScope.launch { tokenManager.clearSession() }
    }
}