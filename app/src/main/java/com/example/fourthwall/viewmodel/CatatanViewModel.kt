package com.example.fourthwall.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fourthwall.data.model.Catatan
import com.example.fourthwall.data.model.CatatanRequest
import com.example.fourthwall.data.model.Manhwa
import com.example.fourthwall.repository.CatatanRepository
import com.example.fourthwall.repository.ManhwaRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// id null berarti tambah baru.
data class CatatanForm(
    val id: Int? = null,
    val manhwaId: Int? = null,
    val manhwaJudul: String = "",
    val judul: String = "",
    val isi: String = "",
    val error: String? = null
)

data class CatatanUiState(
    val isLoading: Boolean = true,
    val items: List<Catatan> = emptyList(),
    val manhwaOptions: List<Manhwa> = emptyList(),
    val query: String = "",
    val loadError: String? = null,
    val notice: String? = null,
    val form: CatatanForm? = null,
    val deleteTarget: Catatan? = null,
    val isSaving: Boolean = false
)

class CatatanViewModel : ViewModel() {

    private val repository = CatatanRepository()
    private val manhwaRepository = ManhwaRepository()
    private var loadJob: Job? = null

    private val _uiState = MutableStateFlow(CatatanUiState())
    val uiState: StateFlow<CatatanUiState> = _uiState.asStateFlow()

    init {
        load()
        loadManhwaOptions()
    }

    fun load(delayMillis: Long = 0) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            delay(delayMillis)
            _uiState.update { it.copy(isLoading = true, loadError = null) }
            repository.list(_uiState.value.query.trim())
                .onSuccess { list ->
                    _uiState.update { it.copy(isLoading = false, items = list) }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, loadError = error.message) }
                }
        }
    }

    private fun loadManhwaOptions() {
        viewModelScope.launch {
            manhwaRepository.list("", null)
                .onSuccess { list ->
                    _uiState.update { it.copy(manhwaOptions = list) }
                }
        }
    }

    // Tunggu sebentar supaya tidak memanggil server di setiap huruf.
    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query, notice = null) }
        load(delayMillis = 400)
    }

    fun openCreate() {
        if (_uiState.value.manhwaOptions.isEmpty()) {
            loadManhwaOptions()
        }
        val defaultManhwa = _uiState.value.manhwaOptions.firstOrNull()
        _uiState.update {
            it.copy(
                form = CatatanForm(
                    manhwaId = defaultManhwa?.id,
                    manhwaJudul = defaultManhwa?.judul.orEmpty()
                ),
                notice = null
            )
        }
    }

    fun openEdit(catatan: Catatan) {
        _uiState.update {
            it.copy(
                form = CatatanForm(
                    id = catatan.id,
                    manhwaId = catatan.manhwaId,
                    manhwaJudul = catatan.manhwaJudul,
                    judul = catatan.judul,
                    isi = catatan.isi
                ),
                notice = null
            )
        }
    }

    fun onManhwaSelect(manhwa: Manhwa) {
        _uiState.update {
            it.copy(
                form = it.form?.copy(
                    manhwaId = manhwa.id,
                    manhwaJudul = manhwa.judul,
                    error = null
                )
            )
        }
    }

    fun onJudulChange(judul: String) {
        _uiState.update { it.copy(form = it.form?.copy(judul = judul, error = null)) }
    }

    fun onIsiChange(isi: String) {
        _uiState.update { it.copy(form = it.form?.copy(isi = isi, error = null)) }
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

        val judul = form.judul.trim()
        val isi = form.isi.trim()

        if (form.id == null && form.manhwaId == null) {
            _uiState.update {
                it.copy(form = form.copy(error = "Pilih manhwa terlebih dahulu"))
            }
            return
        }
        if (judul.isEmpty() || judul.length > 200) {
            _uiState.update {
                it.copy(form = form.copy(error = "Judul wajib diisi, maksimal 200 karakter"))
            }
            return
        }
        if (isi.isEmpty() || isi.length > 10000) {
            _uiState.update {
                it.copy(form = form.copy(error = "Isi catatan wajib diisi, maksimal 10000 karakter"))
            }
            return
        }

        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val result = if (form.id == null) {
                repository.create(
                    CatatanRequest(
                        manhwaId = form.manhwaId,
                        judul = judul,
                        isi = isi
                    )
                )
            } else {
                repository.update(
                    form.id,
                    CatatanRequest(
                        judul = judul,
                        isi = isi
                    )
                )
            }
            result
                .onSuccess {
                    _uiState.update {
                        it.copy(isSaving = false, form = null, notice = "Catatan disimpan")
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

    fun askDelete(catatan: Catatan) {
        _uiState.update { it.copy(deleteTarget = catatan, notice = null) }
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
