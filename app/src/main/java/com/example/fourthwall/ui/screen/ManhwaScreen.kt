package com.example.fourthwall.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fourthwall.data.model.Genre
import com.example.fourthwall.data.model.Manhwa
import com.example.fourthwall.ui.component.ScreenHeader
import com.example.fourthwall.ui.theme.GlassFill
import com.example.fourthwall.ui.theme.GlassStroke
import com.example.fourthwall.ui.theme.TextSecondary
import com.example.fourthwall.viewmodel.ManhwaForm
import com.example.fourthwall.viewmodel.ManhwaViewModel
import androidx.compose.foundation.clickable

@Composable
fun ManhwaScreen(
    isAdmin: Boolean,
    onBack: () -> Unit,
    onOpenDetail: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ManhwaViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ScreenHeader(if (isAdmin) "KELOLA MANHWA" else "DAFTAR MANHWA", onBack)

            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::onQueryChange,
                placeholder = { Text("Cari judul manhwa...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = state.selectedGenreId == null,
                        onClick = { viewModel.onGenreFilter(null) },
                        label = { Text("Semua") }
                    )
                }
                items(state.genres, key = { it.id }) { genre ->
                    FilterChip(
                        selected = state.selectedGenreId == genre.id,
                        onClick = { viewModel.onGenreFilter(genre.id) },
                        label = { Text(genre.nama) }
                    )
                }
            }

            state.notice?.let { Text(text = it, color = MaterialTheme.colorScheme.primary) }

            val loadError = state.loadError
            when {
                state.isLoading -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                loadError != null -> Column {
                    Text(text = loadError, color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = viewModel::refresh) { Text("Coba lagi") }
                }

                state.manhwa.isEmpty() -> Text(
                    text = if (state.query.isBlank() && state.selectedGenreId == null) {
                        "Belum ada manhwa"
                    } else {
                        "Manhwa tidak ditemukan"
                    },
                    color = TextSecondary
                )

                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    items(state.manhwa, key = { it.id }) { manhwa ->
                        ManhwaItem(
                            manhwa = manhwa,
                            isAdmin = isAdmin,
                            onClick = { onOpenDetail(manhwa.id) },
                            onEdit = { viewModel.openEdit(manhwa) },
                            onDelete = { viewModel.askDelete(manhwa) }
                        )
                    }
                }
            }
        }

        if (isAdmin) {
            FloatingActionButton(
                onClick = viewModel::openCreate,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(20.dp)
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Tambah manhwa")
            }
        }
    }

    state.form?.let { form ->
        ManhwaFormDialog(
            form = form,
            genres = state.genres,
            isSaving = state.isSaving,
            viewModel = viewModel
        )
    }

    state.deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = viewModel::cancelDelete,
            title = { Text("Hapus Manhwa") },
            text = { Text("Hapus manhwa \"${target.judul}\"?") },
            confirmButton = {
                TextButton(onClick = viewModel::confirmDelete) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = viewModel::cancelDelete) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun ManhwaItem(
    manhwa: Manhwa,
    isAdmin: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val shape = RoundedCornerShape(20.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .clickable(onClick = onClick)
            .background(GlassFill)
            .border(1.dp, GlassStroke, shape)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = manhwa.judul, fontWeight = FontWeight.Bold)
            Text(
                text = "${manhwa.author} • ${manhwa.genre}",
                fontSize = 12.sp,
                color = TextSecondary
            )
            Text(
                text = "Chapter ${manhwa.chapterTerbaru} • ${manhwa.statusTerbit}",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.primary
            )
        }
        if (isAdmin) {
            IconButton(onClick = onEdit) {
                Icon(Icons.Filled.Edit, contentDescription = "Ubah")
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, contentDescription = "Hapus")
            }
        }
    }
}

@Composable
private fun ManhwaFormDialog(
    form: ManhwaForm,
    genres: List<Genre>,
    isSaving: Boolean,
    viewModel: ManhwaViewModel
) {
    var genreMenuOpen by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = viewModel::closeForm,
        title = { Text(if (form.id == null) "Tambah Manhwa" else "Ubah Manhwa") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FormField("Judul", form.judul, form.judulError, viewModel::onJudulChange)
                FormField("Author", form.author, form.authorError, viewModel::onAuthorChange)
                FormField(
                    label = "Sinopsis",
                    value = form.sinopsis,
                    error = form.sinopsisError,
                    onChange = viewModel::onSinopsisChange,
                    singleLine = false
                )

                Box {
                    OutlinedButton(
                        onClick = { genreMenuOpen = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(genres.firstOrNull { it.id == form.genreId }?.nama ?: "Pilih genre")
                        Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                    }
                    DropdownMenu(
                        expanded = genreMenuOpen,
                        onDismissRequest = { genreMenuOpen = false }
                    ) {
                        genres.forEach { genre ->
                            DropdownMenuItem(
                                text = { Text(genre.nama) },
                                onClick = {
                                    viewModel.onGenreChange(genre.id)
                                    genreMenuOpen = false
                                }
                            )
                        }
                    }
                }
                form.genreError?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }

                FormField(
                    label = "Chapter terbaru",
                    value = form.chapterTerbaru,
                    error = form.chapterError,
                    onChange = viewModel::onChapterChange,
                    keyboardType = KeyboardType.Number
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Ongoing", "Tamat").forEach { status ->
                        FilterChip(
                            selected = form.statusTerbit == status,
                            onClick = { viewModel.onStatusChange(status) },
                            label = { Text(status) }
                        )
                    }
                }

                form.serverError?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = viewModel::save, enabled = !isSaving) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = viewModel::closeForm) { Text("Batal") }
        }
    )
}

@Composable
private fun FormField(
    label: String,
    value: String,
    error: String?,
    onChange: (String) -> Unit,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 3,
        isError = error != null,
        supportingText = error?.let { message -> { Text(message) } },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier.fillMaxWidth()
    )
}