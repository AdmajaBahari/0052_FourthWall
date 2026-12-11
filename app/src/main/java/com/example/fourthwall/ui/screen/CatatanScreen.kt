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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fourthwall.R
import com.example.fourthwall.data.model.Catatan
import com.example.fourthwall.data.model.Manhwa
import com.example.fourthwall.ui.component.CoverImage
import com.example.fourthwall.ui.component.FloatingNoticePopup
import com.example.fourthwall.ui.component.GlassGlowBox
import com.example.fourthwall.ui.component.smoothClickable
import com.example.fourthwall.ui.theme.AccentPink
import com.example.fourthwall.ui.theme.GlassFill
import com.example.fourthwall.ui.theme.GlassStroke
import com.example.fourthwall.ui.theme.OnAccent
import com.example.fourthwall.ui.theme.StatusDropped
import com.example.fourthwall.ui.theme.StatusReading
import com.example.fourthwall.ui.theme.StatusReadingBg
import com.example.fourthwall.ui.theme.SurfaceDark
import com.example.fourthwall.ui.theme.TextPrimary
import com.example.fourthwall.ui.theme.TextSecondary
import com.example.fourthwall.viewmodel.CatatanForm
import com.example.fourthwall.viewmodel.CatatanViewModel

@Composable
fun CatatanTabContent(
    modifier: Modifier = Modifier,
    viewModel: CatatanViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val coverByManhwaId = remember(state.manhwaOptions) {
        state.manhwaOptions.associate { it.id to it.coverPath }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.load() }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val loadError = state.loadError
            when {
                loadError != null -> Column {
                    Text(text = loadError, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                    TextButton(onClick = { viewModel.load() }) { Text("Coba lagi") }
                }

                state.isLoading -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = AccentPink)
                }

                state.items.isEmpty() -> Text(
                    text = if (state.query.isBlank()) {
                        "Belum ada catatan pribadi. Tekan tombol + untuk menambah catatan."
                    } else {
                        "Catatan tidak ditemukan."
                    },
                    color = TextSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )

                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 176.dp)
                ) {
                    items(state.items, key = { it.id }) { catatan ->
                        CatatanFigmaCard(
                            catatan = catatan,
                            coverPath = coverByManhwaId[catatan.manhwaId],
                            onEdit = { viewModel.openEdit(catatan) },
                            onDelete = { viewModel.askDelete(catatan) },
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        }

        // Tombol Tambah (+) bulat melayang di atas Bottom Bar sesuai desain Figma.
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 96.dp)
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

        FloatingNoticePopup(
            message = state.notice,
            onDismiss = viewModel::clearNotice,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 8.dp)
        )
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
            containerColor = SurfaceDark,
            title = { Text("Hapus Catatan", fontWeight = FontWeight.Bold) },
            text = { Text("Hapus catatan \"${target.judul}\"?") },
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
private fun CatatanFigmaCard(
    catatan: Catatan,
    coverPath: String?,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassGlowBox(
        cornerRadius = 24,
        onClick = onEdit,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            CoverImage(
                coverPath = coverPath,
                seed = catatan.manhwaId,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .width(72.dp)
                    .height(96.dp)
            )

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
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(StatusReadingBg)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(StatusReading)
                    )
                    Text(
                        text = catatan.isi,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = StatusReading,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(onClick = onEdit, modifier = Modifier.size(34.dp)) {
                    Icon(
                        painter = painterResource(R.drawable.ic_fw_pen),
                        contentDescription = "Ubah catatan",
                        tint = TextPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                    Icon(
                        painter = painterResource(R.drawable.ic_fw_trash),
                        contentDescription = "Hapus catatan",
                        tint = StatusDropped,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatatanFormDialog(
    form: CatatanForm,
    manhwaOptions: List<Manhwa>,
    isSaving: Boolean,
    onManhwaSelect: (Manhwa) -> Unit,
    onJudulChange: (String) -> Unit,
    onIsiChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
    lockManhwa: Boolean = false
) {
    var expanded by remember { mutableStateOf(false) }
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = GlassFill,
        unfocusedContainerColor = GlassFill,
        focusedBorderColor = AccentPink,
        unfocusedBorderColor = GlassStroke
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = {
            Text(
                text = if (form.id == null) "Tambah Catatan" else "Ubah Catatan",
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (form.id == null && !lockManhwa) {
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
                            shape = RoundedCornerShape(16.dp),
                            colors = fieldColors,
                            modifier = Modifier
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                                .fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = expanded,
                            containerColor = SurfaceDark,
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
                                        text = { Text(manhwa.judul, color = TextPrimary) },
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
                    label = { Text("Judul Catatan") },
                    placeholder = { Text("Contoh: Teori ending", fontSize = 13.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = form.isi,
                    onValueChange = onIsiChange,
                    label = { Text("Isi Catatan") },
                    placeholder = { Text("Tulis catatan pribadimu...", fontSize = 13.sp) },
                    minLines = 3,
                    maxLines = 6,
                    shape = RoundedCornerShape(16.dp),
                    colors = fieldColors,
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
                Text("Simpan", color = AccentPink, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = TextSecondary)
            }
        }
    )
}
