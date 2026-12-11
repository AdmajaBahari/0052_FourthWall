package com.example.fourthwall.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fourthwall.data.model.Genre
import com.example.fourthwall.data.model.Manhwa
import com.example.fourthwall.data.model.Progres
import com.example.fourthwall.data.model.Ringkasan
import com.example.fourthwall.repository.GenreRepository
import com.example.fourthwall.repository.ManhwaRepository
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
    val genres: List<Genre> = emptyList(),
    val selectedGenreId: Int? = null,
    val katalog: List<Manhwa> = emptyList(),
    val error: String? = null
)

class HomeViewModel : ViewModel() {

    private val progresRepository = ProgresRepository()
    private val manhwaRepository = ManhwaRepository()
    private val genreRepository = GenreRepository()

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    // Dipanggil setiap Home tampil lagi supaya angka, streak, dan katalog selalu terbaru.
    fun load(isAdmin: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(error = null) }
            val genresResult = genreRepository.list("")
            val manhwaResult = manhwaRepository.list("", _uiState.value.selectedGenreId)

            if (isAdmin) {
                val failure = manhwaResult.exceptionOrNull() ?: genresResult.exceptionOrNull()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        genres = genresResult.getOrNull() ?: it.genres,
                        katalog = manhwaResult.getOrNull() ?: it.katalog,
                        error = failure?.message
                    )
                }
            } else {
                val ringkasan = progresRepository.ringkasan()
                val reading = progresRepository.list("", "Reading")
                val failure = ringkasan.exceptionOrNull()
                    ?: reading.exceptionOrNull()
                    ?: manhwaResult.exceptionOrNull()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        ringkasan = ringkasan.getOrNull() ?: it.ringkasan,
                        reading = reading.getOrNull() ?: it.reading,
                        genres = genresResult.getOrNull() ?: it.genres,
                        katalog = manhwaResult.getOrNull() ?: it.katalog,
                        error = failure?.message
                    )
                }
            }
        }
    }

    fun onGenreFilter(genreId: Int?) {
        _uiState.update { it.copy(selectedGenreId = genreId) }
        viewModelScope.launch {
            manhwaRepository.list("", genreId)
                .onSuccess { list ->
                    _uiState.update { it.copy(katalog = list) }
                }
        }
    }
}
