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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fourthwall.data.model.Catatan
import com.example.fourthwall.data.model.Manhwa
import com.example.fourthwall.ui.component.ScreenHeader
import com.example.fourthwall.ui.theme.AccentPink
import com.example.fourthwall.ui.theme.GlassFill
import com.example.fourthwall.ui.theme.GlassStroke
import com.example.fourthwall.ui.theme.OnAccent
import com.example.fourthwall.ui.theme.TextPrimary
import com.example.fourthwall.ui.theme.TextSecondary
import com.example.fourthwall.viewmodel.CatatanForm
import com.example.fourthwall.viewmodel.CatatanViewModel

private val CoverGradient = Brush.linearGradient(
    colors = listOf(Color(0xFFF9B4CE), Color(0xFF8B2F5E))
)

private val TopGlowBrush = Brush.horizontalGradient(
    colors = listOf(
        Color(0x00E87996),
        Color(0xFFF482AA),
        Color(0xFF968CF0),
        Color(0x00968CF0)
    )
)

@Composable
fun CatatanScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CatatanViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.load() }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ScreenHeader("CATATAN", onBack)

            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::onQueryChange,
                placeholder = { Text("Cari judul atau isi catatan...") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            )

            state.notice?.let { Text(text = it, color = MaterialTheme.colorScheme.primary) }

            val loadError = state.loadError
            when {
                loadError != null -> Column {
                    Text(text = loadError, color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = { viewModel.load() }) { Text("Coba lagi") }
                }

                state.isLoading -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                state.items.isEmpty() -> Text(
                    text = if (state.query.isBlank()) {
                        "Belum ada catatan. Tekan + untuk menulis catatan."
                    } else {
                        "Catatan tidak ditemukan"
                    },
                    color = TextSecondary
                )

                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    items(state.items, key = { it.id }) { catatan ->
                        CatatanCard(
                            catatan = catatan,
                            onEdit = { viewModel.openEdit(catatan) },
                            onDelete = { viewModel.askDelete(catatan) }
                        )
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = viewModel::openCreate,
            shape = CircleShape,
            containerColor = AccentPink,
            contentColor = OnAccent,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
        ) {
            Icon(Icons.Filled.Add, contentDescription = "Tambah catatan")
        }
    }

    state.form?.let { form ->
        CatatanFormDialog(
            form = form,
            manhwaOptions = state.manhwaOptions,
            isSaving = state.isSaving,
            onManhwaSelect = viewModel::onManhwaSelect,
            onJudulChange = viewModel::onJudulChange,
            onIsiChange = viewModel::onIsiChange,
            onSave = viewModel::save,
            onDismiss = viewModel::closeForm
        )
    }

    state.deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = viewModel::cancelDelete,
            title = { Text("Hapus Catatan") },
            text = { Text("Hapus catatan \"${target.judul}\"?") },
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
private fun CatatanCard(
    catatan: Catatan,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(GlassFill)
            .border(1.dp, GlassStroke, shape)
            .clickable(onClick = onEdit)
    ) {
        // Garis kilau tipis di tepi atas kartu sesuai desain Figma.
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .height(1.dp)
                .background(TopGlowBrush)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(72.dp)
                    .height(96.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(CoverGradient),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = catatan.judul,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = catatan.manhwaJudul,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = catatan.isi,
                    fontSize = 12.sp,
                    color = AccentPink,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0x2EF27BAA))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(onClick = onEdit) {
                    Icon(Icons.Filled.Edit, contentDescription = "Ubah", tint = TextSecondary)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "Hapus", tint = TextSecondary)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CatatanFormDialog(
    form: CatatanForm,
    manhwaOptions: List<Manhwa>,
    isSaving: Boolean,
    onManhwaSelect: (Manhwa) -> Unit,
    onJudulChange: (String) -> Unit,
    onIsiChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (form.id == null) "Tambah Catatan" else "Ubah Catatan") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (form.id == null) {
                    ExposedDropdownMenuBox(
                        expanded = expanded,
                        onExpandedChange = { expanded = !expanded }
                    ) {
                        OutlinedTextField(
                            value = form.manhwaJudul.ifBlank { "Pilih Manhwa" },
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Manhwa") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                            },
                            modifier = Modifier
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            if (manhwaOptions.isEmpty()) {
                                DropdownMenuItem(
                                    text = { Text("Belum ada manhwa") },
                                    onClick = { expanded = false }
                                )
                            } else {
                                manhwaOptions.forEach { manhwa ->
                                    DropdownMenuItem(
                                        text = { Text(manhwa.judul) },
                                        onClick = {
                                            onManhwaSelect(manhwa)
                                            expanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Text(
                        text = "Manhwa: ${form.manhwaJudul}",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                }

                OutlinedTextField(
                    value = form.judul,
                    onValueChange = onJudulChange,
                    label = { Text("Judul catatan") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = form.isi,
                    onValueChange = onIsiChange,
                    label = { Text("Isi catatan") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )

                form.error?.let { message ->
                    Text(
                        text = message,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onSave, enabled = !isSaving) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
