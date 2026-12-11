package com.example.fourthwall.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fourthwall.data.model.PROGRES_STATUS
import com.example.fourthwall.data.model.Progres
import com.example.fourthwall.repository.ProgresRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProgresListState(
    val isLoading: Boolean = true,
    val items: List<Progres> = emptyList(),
    val query: String = "",
    // null berarti "Semua".
    val status: String? = null,
    val error: String? = null
)

// savedStateHandle berisi argumen navigasi "status" (filter awal dari Home).
class ProgresViewModel(savedStateHandle: SavedStateHandle) : ViewModel() {

    private val repository = ProgresRepository()
    private var loadJob: Job? = null

    private val _uiState = MutableStateFlow(
        ProgresListState(
            status = savedStateHandle.get<String>("status")?.takeIf { it in PROGRES_STATUS }
        )
    )
    val uiState: StateFlow<ProgresListState> = _uiState.asStateFlow()

    fun load(delayMillis: Long = 0) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            delay(delayMillis)
            _uiState.update { it.copy(error = null) }
            val state = _uiState.value
            repository.list(state.query.trim(), state.status)
                .onSuccess { list ->
                    _uiState.update { it.copy(isLoading = false, items = list) }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, error = error.message) }
                }
        }
    }

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query) }
        load(delayMillis = 400)
    }

    fun onStatusFilter(status: String?) {
        _uiState.update { it.copy(status = status) }
        load()
    }
}