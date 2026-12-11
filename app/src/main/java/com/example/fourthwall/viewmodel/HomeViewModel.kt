package com.example.fourthwall.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fourthwall.data.model.Progres
import com.example.fourthwall.data.model.Ringkasan
import com.example.fourthwall.repository.ProgresRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val isLoading: Boolean = true,
    val ringkasan: Ringkasan? = null,
    val reading: List<Progres> = emptyList(),
    val error: String? = null
)

class HomeViewModel : ViewModel() {

    private val repository = ProgresRepository()

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    // Dipanggil setiap Home tampil lagi, supaya angka dan streak selalu terbaru.
    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(error = null) }
            val ringkasan = repository.ringkasan()
            val reading = repository.list("", "Reading")
            val failure = ringkasan.exceptionOrNull() ?: reading.exceptionOrNull()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    ringkasan = ringkasan.getOrNull() ?: it.ringkasan,
                    reading = reading.getOrNull() ?: it.reading,
                    error = failure?.message
                )
            }
        }
    }
}