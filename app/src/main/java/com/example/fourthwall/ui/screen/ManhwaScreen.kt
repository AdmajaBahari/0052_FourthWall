package com.example.fourthwall.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fourthwall.data.model.Manhwa
import com.example.fourthwall.ui.component.CoverImage
import com.example.fourthwall.ui.component.ScreenHeader
import com.example.fourthwall.ui.theme.GlassFill
import com.example.fourthwall.ui.theme.GlassStroke
import com.example.fourthwall.ui.theme.TextSecondary
import com.example.fourthwall.viewmodel.ManhwaViewModel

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
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CoverImage(
            coverPath = manhwa.coverPath,
            modifier = Modifier
                .width(56.dp)
                .height(80.dp)
        )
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
            Column {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Filled.Edit, contentDescription = "Ubah")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "Hapus")
                }
            }
        }
    }
}