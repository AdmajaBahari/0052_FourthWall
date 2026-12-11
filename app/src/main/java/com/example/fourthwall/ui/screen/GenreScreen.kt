package com.example.fourthwall.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fourthwall.R
import com.example.fourthwall.data.model.Genre
import com.example.fourthwall.ui.component.FigmaSearchField
import com.example.fourthwall.ui.component.FloatingNoticePopup
import com.example.fourthwall.ui.component.GlassGlowBox
import com.example.fourthwall.ui.component.ScreenHeader
import com.example.fourthwall.ui.component.smoothClickable
import com.example.fourthwall.ui.theme.AccentPink
import com.example.fourthwall.ui.theme.GlassFill
import com.example.fourthwall.ui.theme.GlassStroke
import com.example.fourthwall.ui.theme.OnAccent
import com.example.fourthwall.ui.theme.StatusDropped
import com.example.fourthwall.ui.theme.SurfaceDark
import com.example.fourthwall.ui.theme.TextPrimary
import com.example.fourthwall.ui.theme.TextSecondary
import com.example.fourthwall.viewmodel.GenreViewModel

@Composable
fun GenreScreen(
    isAdmin: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: GenreViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ScreenHeader(if (isAdmin) "KELOLA GENRE" else "DAFTAR GENRE", onBack)

            FigmaSearchField(
                value = state.query,
                onValueChange = viewModel::onQueryChange,
                placeholder = "Cari nama genre..."
            )

            val loadError = state.loadError
            when {
                state.isLoading -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = AccentPink)
                }

                loadError != null -> Column {
                    Text(text = loadError, color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = { viewModel.load() }) { Text("Coba lagi") }
                }

                state.genres.isEmpty() -> Text(
                    text = "Genre tidak ditemukan",
                    color = TextSecondary,
                    fontSize = 13.sp
                )

                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 96.dp)
                ) {
                    items(state.genres, key = { it.id }) { genre ->
                        GenreFigmaCard(
                            genre = genre,
                            isAdmin = isAdmin,
                            onEdit = { viewModel.openEdit(genre) },
                            onDelete = { viewModel.askDelete(genre) },
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        }

        if (isAdmin) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(20.dp)
                    .size(56.dp)
                    .shadow(12.dp, CircleShape)
                    .smoothClickable(
                        shape = CircleShape,
                        scaleDown = 0.90f,
                        onClick = viewModel::openCreate
                    )
                    .background(AccentPink),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = OnAccent
                )
            }
        }

        FloatingNoticePopup(
            message = state.notice,
            onDismiss = viewModel::clearNotice,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        )
    }

    state.form?.let { form ->
        AlertDialog(
            onDismissRequest = viewModel::closeForm,
            containerColor = SurfaceDark,
            title = {
                Text(
                    text = if (form.id == null) "Tambah Genre" else "Ubah Genre",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                OutlinedTextField(
                    value = form.nama,
                    onValueChange = viewModel::onNameChange,
                    label = { Text("Nama genre") },
                    singleLine = true,
                    isError = form.error != null,
                    supportingText = form.error?.let { message -> { Text(message) } },
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = GlassFill,
                        unfocusedContainerColor = GlassFill,
                        focusedBorderColor = AccentPink,
                        unfocusedBorderColor = GlassStroke
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = viewModel::save, enabled = !state.isSaving) {
                    Text("Simpan", color = AccentPink, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::closeForm) {
                    Text("Batal", color = TextSecondary)
                }
            }
        )
    }

    state.deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = viewModel::cancelDelete,
            containerColor = SurfaceDark,
            title = { Text("Hapus Genre", fontWeight = FontWeight.Bold) },
            text = { Text("Hapus genre \"${target.nama}\"?") },
            confirmButton = {
                TextButton(onClick = viewModel::confirmDelete) {
                    Text("Hapus", color = StatusDropped, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::cancelDelete) {
                    Text("Batal", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun GenreFigmaCard(
    genre: Genre,
    isAdmin: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val canDelete = genre.jumlahManhwa == 0
    GlassGlowBox(cornerRadius = 20, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = genre.nama,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = if (canDelete && isAdmin) {
                        "0 manhwa (dapat dihapus)"
                    } else {
                        "${genre.jumlahManhwa} manhwa"
                    },
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
            if (isAdmin) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(onClick = onEdit, modifier = Modifier.size(36.dp)) {
                        Icon(
                            painter = painterResource(R.drawable.ic_fw_pen),
                            contentDescription = "Ubah",
                            tint = TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(36.dp)
                            .alpha(if (canDelete) 1f else 0.4f)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_fw_trash),
                            contentDescription = "Hapus",
                            tint = if (canDelete) AccentPink else TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
