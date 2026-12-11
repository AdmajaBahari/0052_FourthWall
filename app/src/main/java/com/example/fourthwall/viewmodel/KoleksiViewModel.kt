package com.example.fourthwall.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fourthwall.data.model.Koleksi
import com.example.fourthwall.data.model.KoleksiDetail
import com.example.fourthwall.data.model.KoleksiRequest
import com.example.fourthwall.data.model.Manhwa
import com.example.fourthwall.repository.KoleksiRepository
import com.example.fourthwall.repository.ManhwaRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class KoleksiForm(
    val id: Int? = null,
    val nama: String = "",
    val deskripsi: String = "",
    val error: String? = null
)

data class KoleksiUiState(
    val isLoading: Boolean = true,
    val items: List<Koleksi> = emptyList(),
    val query: String = "",
    val loadError: String? = null,
    val notice: String? = null,
    val form: KoleksiForm? = null,
    val deleteTarget: Koleksi? = null,
    val isSaving: Boolean = false
)

class KoleksiViewModel : ViewModel() {

    private val repository = KoleksiRepository()
    private var loadJob: Job? = null

    private val _uiState = MutableStateFlow(KoleksiUiState())
    val uiState: StateFlow<KoleksiUiState> = _uiState.asStateFlow()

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
                    _uiState.update { it.copy(isLoading = false, items = list) }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, loadError = err.message) }
                }
        }
    }

    fun onQueryChange(query: String) {
        _uiState.update { it.copy(query = query, notice = null) }
        load(delayMillis = 400)
    }

    fun openCreate() {
        _uiState.update { it.copy(form = KoleksiForm(), notice = null) }
    }

    fun openEdit(koleksi: Koleksi) {
        _uiState.update {
            it.copy(
                form = KoleksiForm(
                    id = koleksi.id,
                    nama = koleksi.nama,
                    deskripsi = koleksi.deskripsi
                ),
                notice = null
            )
        }
    }

    fun onNamaChange(nama: String) {
        _uiState.update { it.copy(form = it.form?.copy(nama = nama, error = null)) }
    }

    fun onDeskripsiChange(deskripsi: String) {
        _uiState.update { it.copy(form = it.form?.copy(deskripsi = deskripsi, error = null)) }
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
        val deskripsi = form.deskripsi.trim()

        if (nama.isEmpty() || nama.length > 150) {
            _uiState.update {
                it.copy(form = form.copy(error = "Nama koleksi wajib diisi, maksimal 150 karakter"))
            }
            return
        }
        if (deskripsi.length > 2000) {
            _uiState.update {
                it.copy(form = form.copy(error = "Deskripsi maksimal 2000 karakter"))
            }
            return
        }

        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val request = KoleksiRequest(nama = nama, deskripsi = deskripsi)
            val result = if (form.id == null) {
                repository.create(request)
            } else {
                repository.update(form.id, request)
            }
            result
                .onSuccess {
                    _uiState.update {
                        it.copy(isSaving = false, form = null, notice = "Koleksi disimpan")
                    }
                    load()
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(isSaving = false, form = form.copy(error = err.message))
                    }
                }
        }
    }

    fun askDelete(koleksi: Koleksi) {
        _uiState.update { it.copy(deleteTarget = koleksi, notice = null) }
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
                .onFailure { err ->
                    _uiState.update { it.copy(notice = err.message) }
                }
        }
    }
}

data class KoleksiDetailUiState(
    val isLoading: Boolean = true,
    val detail: KoleksiDetail? = null,
    val allManhwa: List<Manhwa> = emptyList(),
    val loadError: String? = null,
    val notice: String? = null,
    val showAddPicker: Boolean = false,
    val removeTarget: Manhwa? = null
)

class KoleksiDetailViewModel : ViewModel() {

    private val repository = KoleksiRepository()
    private val manhwaRepository = ManhwaRepository()

    private val _uiState = MutableStateFlow(KoleksiDetailUiState())
    val uiState: StateFlow<KoleksiDetailUiState> = _uiState.asStateFlow()

    fun load(koleksiId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, loadError = null) }
            val detailResult = repository.detail(koleksiId)
            val manhwaResult = manhwaRepository.list("", null)
            detailResult
                .onSuccess { detail ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            detail = detail,
                            allManhwa = manhwaResult.getOrNull() ?: it.allManhwa
                        )
                    }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, loadError = err.message) }
                }
        }
    }

    fun openAddPicker() {
        _uiState.update { it.copy(showAddPicker = true, notice = null) }
    }

    fun closeAddPicker() {
        _uiState.update { it.copy(showAddPicker = false) }
    }

    fun clearNotice() {
        _uiState.update { it.copy(notice = null) }
    }

    fun addManhwa(koleksiId: Int, manhwaId: Int) {
        viewModelScope.launch {
            repository.addManhwa(koleksiId, manhwaId)
                .onSuccess { res ->
                    _uiState.update { it.copy(showAddPicker = false, notice = res.message) }
                    load(koleksiId)
                }
                .onFailure { err ->
                    _uiState.update { it.copy(showAddPicker = false, notice = err.message) }
                }
        }
    }

    fun askRemoveManhwa(manhwa: Manhwa) {
        _uiState.update { it.copy(removeTarget = manhwa, notice = null) }
    }

    fun cancelRemoveManhwa() {
        _uiState.update { it.copy(removeTarget = null) }
    }

    fun confirmRemoveManhwa(koleksiId: Int) {
        val target = _uiState.value.removeTarget ?: return
        _uiState.update { it.copy(removeTarget = null) }
        viewModelScope.launch {
            repository.removeManhwa(koleksiId, target.id)
                .onSuccess { res ->
                    _uiState.update { it.copy(notice = res.message) }
                    load(koleksiId)
                }
                .onFailure { err ->
                    _uiState.update { it.copy(notice = err.message) }
                }
        }
    }
}
