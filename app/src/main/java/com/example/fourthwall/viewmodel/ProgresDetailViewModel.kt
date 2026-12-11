package com.example.fourthwall.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fourthwall.data.model.Manhwa
import com.example.fourthwall.data.model.ProgresRequest
import com.example.fourthwall.repository.ManhwaRepository
import com.example.fourthwall.repository.ProgresRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val MAX_CHAPTER = 100000

data class ProgresDetailState(
    val isLoading: Boolean = true,
    val manhwa: Manhwa? = null,
    // null berarti progres belum ada (mode tambah).
    val progresId: Int? = null,
    val chapter: String = "0",
    val status: String = "Reading",
    val chapterError: String? = null,
    val loadError: String? = null,
    val notice: String? = null,
    val error: String? = null,
    val isSaving: Boolean = false,
    val showDelete: Boolean = false,
    val isDeleted: Boolean = false
)

class ProgresDetailViewModel : ViewModel() {

    private val progresRepository = ProgresRepository()
    private val manhwaRepository = ManhwaRepository()
    private var manhwaId = 0

    private val _uiState = MutableStateFlow(ProgresDetailState())
    val uiState: StateFlow<ProgresDetailState> = _uiState.asStateFlow()

    fun load(id: Int) {
        manhwaId = id
        viewModelScope.launch {
            _uiState.value = ProgresDetailState()
            val manhwa = manhwaRepository.detail(id)
            val daftar = progresRepository.list("", null)
            val failure = manhwa.exceptionOrNull() ?: daftar.exceptionOrNull()
            if (failure != null) {
                _uiState.update { it.copy(isLoading = false, loadError = failure.message) }
                return@launch
            }
            val progres = daftar.getOrNull()?.firstOrNull { it.manhwaId == id }
            _uiState.update {
                it.copy(
                    isLoading = false,
                    manhwa = manhwa.getOrNull(),
                    progresId = progres?.id,
                    chapter = (progres?.chapterTerakhir ?: 0).toString(),
                    status = progres?.status ?: "Reading"
                )
            }
        }
    }

    fun onChapterChange(value: String) {
        val digits = value.filter { it.isDigit() }.take(6)
        _uiState.update {
            it.copy(chapter = digits, chapterError = null, notice = null, error = null)
        }
    }

    fun step(delta: Int) {
        val current = _uiState.value.chapter.toIntOrNull() ?: 0
        val next = (current + delta).coerceIn(0, MAX_CHAPTER)
        _uiState.update {
            it.copy(chapter = next.toString(), chapterError = null, notice = null, error = null)
        }
    }

    fun onStatusChange(status: String) {
        _uiState.update { it.copy(status = status, notice = null, error = null) }
    }

    fun save() {
        val state = _uiState.value
        if (state.isSaving) return

        val chapter = state.chapter.toIntOrNull()
        if (chapter == null || chapter > MAX_CHAPTER) {
            _uiState.update { it.copy(chapterError = "Chapter harus angka 0 sampai $MAX_CHAPTER") }
            return
        }

        val progresId = state.progresId
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, error = null, notice = null) }
            val result = if (progresId == null) {
                progresRepository.create(ProgresRequest(chapter, state.status, manhwaId))
            } else {
                progresRepository.update(progresId, ProgresRequest(chapter, state.status))
            }
            result
                .onSuccess { progres ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            progresId = progres.id,
                            chapter = progres.chapterTerakhir.toString(),
                            status = progres.status,
                            notice = "Progres tersimpan"
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isSaving = false, error = error.message) }
                }
        }
    }

    fun askDelete() {
        _uiState.update { it.copy(showDelete = true) }
    }

    fun cancelDelete() {
        _uiState.update { it.copy(showDelete = false) }
    }

    fun clearNotice() {
        _uiState.update { it.copy(notice = null, error = null) }
    }

    fun confirmDelete() {
        val id = _uiState.value.progresId ?: return
        viewModelScope.launch {
            _uiState.update {
                it.copy(showDelete = false, isSaving = true, error = null, notice = null)
            }
            progresRepository.delete(id)
                .onSuccess { response ->
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            isDeleted = true,
                            notice = response.message
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isSaving = false, error = error.message) }
                }
        }
    }
}