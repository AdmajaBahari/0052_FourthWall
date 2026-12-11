package com.example.fourthwall.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fourthwall.data.model.Genre
import com.example.fourthwall.repository.GenreRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// id null berarti tambah baru.
data class GenreForm(
    val id: Int? = null,
    val nama: String = "",
    val error: String? = null
)

data class GenreUiState(
    val isLoading: Boolean = true,
    val genres: List<Genre> = emptyList(),
    val query: String = "",
    val loadError: String? = null,
    val notice: String? = null,
    val form: GenreForm? = null,
    val deleteTarget: Genre? = null,
    val isSaving: Boolean = false
)

class GenreViewModel : ViewModel() {

    private val repository = GenreRepository()
    private var loadJob: Job? = null

    private val _uiState = MutableStateFlow(GenreUiState())
    val uiState: StateFlow<GenreUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load(delayMillis: Long = 0) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            delay(delayMillis)
            _uiState.update { it.copy(isLoading = true, loadError = null) }
            repository.list(_uiState.value.query.trim())
                .onSuccess { list ->
                    _uiState.update { it.copy(isLoading = false, genres = list) }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, loadError = error.message) }
                }
        }
    }

    // Tunggu sebentar supaya tidak memanggil server di setiap huruf.
    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query, notice = null) }
        load(delayMillis = 400)
    }

    fun openCreate() {
        _uiState.update { it.copy(form = GenreForm(), notice = null) }
    }

    fun openEdit(genre: Genre) {
        _uiState.update { it.copy(form = GenreForm(genre.id, genre.nama), notice = null) }
    }

    fun onNameChange(nama: String) {
        _uiState.update { it.copy(form = it.form?.copy(nama = nama, error = null)) }
    }

    fun closeForm() {
        _uiState.update { it.copy(form = null) }
    }

    fun clearNotice() {
        _uiState.update { it.copy(notice = null) }
    }

    fun save() {
        val form = _uiState.value.form ?: return
        if (_uiState.value.isSaving) return

        val nama = form.nama.trim()
        if (nama.length !in 2..100) {
            _uiState.update {
                it.copy(form = form.copy(error = "Nama genre harus 2 sampai 100 karakter"))
            }
            return
        }

        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val result = if (form.id == null) {
                repository.create(nama)
            } else {
                repository.update(form.id, nama)
            }
            result
                .onSuccess {
                    _uiState.update {
                        it.copy(isSaving = false, form = null, notice = "Genre disimpan")
                    }
                    load()
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(isSaving = false, form = form.copy(error = error.message))
                    }
                }
        }
    }

    fun askDelete(genre: Genre) {
        _uiState.update { it.copy(deleteTarget = genre, notice = null) }
    }

    fun cancelDelete() {
        _uiState.update { it.copy(deleteTarget = null) }
    }

    fun confirmDelete() {
        val target = _uiState.value.deleteTarget ?: return
        _uiState.update { it.copy(deleteTarget = null) }
        viewModelScope.launch {
            repository.delete(target.id)
                .onSuccess { response ->
                    _uiState.update { it.copy(notice = response.message) }
                    load()
                }
                .onFailure { error ->
                    _uiState.update { it.copy(notice = error.message) }
                }
        }
    }
}