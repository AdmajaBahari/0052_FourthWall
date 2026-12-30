package com.example.fourthwall.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.fourthwall.data.local.CoverStorage
import com.example.fourthwall.data.model.Genre
import com.example.fourthwall.data.model.Manhwa
import com.example.fourthwall.data.model.ManhwaRequest
import com.example.fourthwall.repository.GenreRepository
import com.example.fourthwall.repository.ManhwaRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// id null berarti tambah baru.
data class ManhwaForm(
    val id: Int? = null,
    val judul: String = "",
    val author: String = "",
    val sinopsis: String = "",
    val genreId: Int? = null,
    val chapterTerbaru: String = "0",
    val statusTerbit: String = "Ongoing",
    val coverPath: String? = null,
    val coverUri: Uri? = null,
    val judulError: String? = null,
    val authorError: String? = null,
    val sinopsisError: String? = null,
    val genreError: String? = null,
    val chapterError: String? = null,
    val serverError: String? = null
) {
    val hasError: Boolean
        get() = listOf(judulError, authorError, sinopsisError, genreError, chapterError)
            .any { it != null }
}

data class ManhwaUiState(
    val isLoading: Boolean = true,
    val manhwa: List<Manhwa> = emptyList(),
    val genres: List<Genre> = emptyList(),
    val query: String = "",
    // null berarti "Semua".
    val selectedGenreId: Int? = null,
    val loadError: String? = null,
    val notice: String? = null,
    val form: ManhwaForm? = null,
    val deleteTarget: Manhwa? = null,
    val isSaving: Boolean = false,
    val detail: Manhwa? = null,
    val isDetailLoading: Boolean = false,
    val detailError: String? = null,
    val isDetailDeleted: Boolean = false
)

class ManhwaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ManhwaRepository()
    private val genreRepository = GenreRepository()
    private val coverStorage = CoverStorage(application)
    private var loadJob: Job? = null

    private val _uiState = MutableStateFlow(ManhwaUiState())
    val uiState: StateFlow<ManhwaUiState> = _uiState.asStateFlow()

    init {
        refresh()
    }

    fun refresh() {
        loadGenres()
        load()
    }

    private fun loadGenres() {
        viewModelScope.launch {
            genreRepository.list("")
                .onSuccess { list -> _uiState.update { it.copy(genres = list) } }
                .onFailure { error -> _uiState.update { it.copy(notice = error.message) } }
        }
    }

    fun load(delayMillis: Long = 0) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            delay(delayMillis)
            _uiState.update { it.copy(isLoading = true, loadError = null) }
            val state = _uiState.value
            repository.list(state.query.trim(), state.selectedGenreId)
                .onSuccess { list ->
                    _uiState.update { it.copy(isLoading = false, manhwa = list) }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, loadError = error.message) }
                }
        }
    }

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query, isLoading = true, loadError = null, notice = null) }
        load(delayMillis = 400)
    }

    fun onGenreFilter(genreId: Int?) {
        _uiState.update { it.copy(selectedGenreId = genreId, notice = null) }
        load()
    }

    fun loadDetail(id: Int) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    detail = null,
                    isDetailLoading = true,
                    detailError = null,
                    isDetailDeleted = false
                )
            }
            repository.detail(id)
                .onSuccess { manhwa ->
                    _uiState.update { it.copy(isDetailLoading = false, detail = manhwa) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(isDetailLoading = false, detailError = error.message)
                    }
                }
        }
    }

    fun openCreate() {
        _uiState.update { it.copy(form = ManhwaForm(), notice = null) }
    }

    fun openEdit(manhwa: Manhwa) {
        _uiState.update {
            it.copy(
                form = ManhwaForm(
                    id = manhwa.id,
                    judul = manhwa.judul,
                    author = manhwa.author,
                    sinopsis = manhwa.sinopsis,
                    genreId = manhwa.genreId,
                    chapterTerbaru = manhwa.chapterTerbaru.toString(),
                    statusTerbit = manhwa.statusTerbit,
                    coverPath = manhwa.coverPath
                ),
                notice = null
            )
        }
    }

    fun closeForm() {
        _uiState.update { it.copy(form = null) }
    }

    fun clearNotice() {
        _uiState.update { it.copy(notice = null) }
    }

    private fun updateForm(change: (ManhwaForm) -> ManhwaForm) {
        _uiState.update { state ->
            state.copy(form = state.form?.let { change(it).copy(serverError = null) })
        }
    }

    fun onJudulChange(value: String) =
        updateForm { it.copy(judul = value, judulError = null) }

    fun onAuthorChange(value: String) =
        updateForm { it.copy(author = value, authorError = null) }

    fun onSinopsisChange(value: String) =
        updateForm { it.copy(sinopsis = value, sinopsisError = null) }

    fun onGenreChange(genreId: Int) =
        updateForm { it.copy(genreId = genreId, genreError = null) }

    fun onChapterChange(value: String) =
        updateForm { it.copy(chapterTerbaru = value.filter(Char::isDigit), chapterError = null) }

    fun onStatusChange(value: String) =
        updateForm { it.copy(statusTerbit = value) }

    fun onCoverPick(uri: Uri) =
        updateForm { it.copy(coverUri = uri) }

    fun save() {
        val form = _uiState.value.form ?: return
        if (_uiState.value.isSaving) return

        val judul = form.judul.trim()
        val author = form.author.trim()
        val sinopsis = form.sinopsis.trim()
        val genreId = form.genreId
        val chapter = form.chapterTerbaru.toIntOrNull()

        val checked = form.copy(
            judulError = if (judul.length !in 1..200) "Judul wajib diisi, maksimal 200 karakter" else null,
            authorError = if (author.length !in 1..150) "Author wajib diisi, maksimal 150 karakter" else null,
            sinopsisError = if (sinopsis.length !in 1..5000) "Sinopsis wajib diisi, maksimal 5000 karakter" else null,
            genreError = if (genreId == null) "Pilih genre" else null,
            chapterError = if (chapter == null || chapter !in 0..100000) "Isi angka 0 sampai 100000" else null,
            serverError = null
        )
        if (checked.hasError || genreId == null || chapter == null) {
            _uiState.update { it.copy(form = checked) }
            return
        }

        _uiState.update { it.copy(form = checked, isSaving = true) }
        viewModelScope.launch {
            val newCover = form.coverUri?.let { coverStorage.save(it) }
            if (form.coverUri != null && newCover == null) {
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        form = it.form?.copy(serverError = "Gagal menyimpan cover")
                    )
                }
                return@launch
            }

            val request = ManhwaRequest(
                genreId = genreId,
                judul = judul,
                author = author,
                sinopsis = sinopsis,
                chapterTerbaru = chapter,
                statusTerbit = form.statusTerbit,
                coverPath = newCover ?: form.coverPath
            )
            val result = if (form.id == null) {
                repository.create(request)
            } else {
                repository.update(form.id, request)
            }
            result
                .onSuccess { saved ->
                    // Hapus file cover lama jika sudah diganti.
                    if (newCover != null) coverStorage.delete(form.coverPath)
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            form = null,
                            notice = "Manhwa disimpan",
                            detail = if (it.detail?.id == saved.id) saved else it.detail
                        )
                    }
                    load()
                }
                .onFailure { error ->
                    coverStorage.delete(newCover)
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            form = it.form?.copy(serverError = error.message)
                        )
                    }
                }
        }
    }

    fun askDelete(manhwa: Manhwa) {
        _uiState.update { it.copy(deleteTarget = manhwa, notice = null) }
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
                    coverStorage.delete(target.coverPath)
                    _uiState.update {
                        it.copy(
                            notice = response.message,
                            isDetailDeleted = it.detail?.id == target.id
                        )
                    }
                    load()
                }
                .onFailure { error ->
                    _uiState.update { it.copy(notice = error.message) }
                }
        }
    }
}