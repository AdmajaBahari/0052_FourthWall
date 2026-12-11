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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import com.example.fourthwall.data.model.Koleksi
import com.example.fourthwall.data.model.Manhwa
import com.example.fourthwall.ui.component.CoverImage
import com.example.fourthwall.ui.component.FigmaStatusChip
import com.example.fourthwall.ui.component.FloatingNoticePopup
import com.example.fourthwall.ui.component.GlassGlowBox
import com.example.fourthwall.ui.component.ScreenHeader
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
import com.example.fourthwall.viewmodel.KoleksiDetailViewModel
import com.example.fourthwall.viewmodel.KoleksiForm
import com.example.fourthwall.viewmodel.KoleksiViewModel

@Composable
fun KoleksiTabContent(
    onOpenDetail: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: KoleksiViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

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
                        "Belum ada koleksi. Tekan tombol + untuk membuat koleksi baru."
                    } else {
                        "Koleksi tidak ditemukan."
                    },
                    color = TextSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )

                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 176.dp)
                ) {
                    items(state.items, key = { it.id }) { koleksi ->
                        KoleksiFigmaCard(
                            koleksi = koleksi,
                            onClick = { onOpenDetail(koleksi.id) },
                            onEdit = { viewModel.openEdit(koleksi) },
                            onDelete = { viewModel.askDelete(koleksi) },
                            modifier = Modifier.animateItem()
                        )
                    }
                }
            }
        }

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
        KoleksiFormDialog(
            form = form,
            isSaving = state.isSaving,
            onNamaChange = viewModel::onNamaChange,
            onDeskripsiChange = viewModel::onDeskripsiChange,
            onSave = viewModel::save,
            onDismiss = viewModel::closeForm
        )
    }

    state.deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = viewModel::cancelDelete,
            containerColor = SurfaceDark,
            title = { Text("Hapus Koleksi", fontWeight = FontWeight.Bold) },
            text = { Text("Hapus koleksi \"${target.nama}\"?") },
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
private fun KoleksiFigmaCard(
    koleksi: Koleksi,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassGlowBox(
        cornerRadius = 24,
        onClick = onClick,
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
                coverPath = koleksi.coverPath,
                seed = koleksi.id,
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
                    text = koleksi.nama,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${koleksi.jumlahManhwa} manhwa",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextSecondary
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
                        text = "Pribadi",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = StatusReading
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                IconButton(onClick = onEdit, modifier = Modifier.size(34.dp)) {
                    Icon(
                        painter = painterResource(R.drawable.ic_fw_pen),
                        contentDescription = "Ubah koleksi",
                        tint = TextPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
                IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                    Icon(
                        painter = painterResource(R.drawable.ic_fw_trash),
                        contentDescription = "Hapus koleksi",
                        tint = StatusDropped,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun KoleksiFormDialog(
    form: KoleksiForm,
    isSaving: Boolean,
    onNamaChange: (String) -> Unit,
    onDeskripsiChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
) {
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
                text = if (form.id == null) "Buat Koleksi" else "Ubah Koleksi",
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = form.nama,
                    onValueChange = onNamaChange,
                    label = { Text("Nama Koleksi") },
                    placeholder = { Text("Contoh: Favorit", fontSize = 13.sp) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = form.deskripsi,
                    onValueChange = onDeskripsiChange,
                    label = { Text("Deskripsi (opsional)") },
                    placeholder = { Text("Catatan singkat tentang koleksi ini...", fontSize = 13.sp) },
                    minLines = 2,
                    maxLines = 4,
                    shape = RoundedCornerShape(16.dp),
                    colors = fieldColors,
                    modifier = Modifier.fillMaxWidth()
                )
                form.error?.let {
                    Text(text = it, fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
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

@Composable
fun KoleksiDetailScreen(
    koleksiId: Int,
    onBack: () -> Unit,
    onOpenManhwaDetail: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: KoleksiDetailViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(koleksiId) { viewModel.load(koleksiId) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ScreenHeader(state.detail?.nama ?: "KOLEKSI", onBack)

            val loadError = state.loadError
            val detail = state.detail
            when {
                loadError != null -> Column {
                    Text(text = loadError, color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = { viewModel.load(koleksiId) }) { Text("Coba lagi") }
                }

                state.isLoading && detail == null -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = AccentPink)
                }

                detail != null -> {
                    if (detail.deskripsi.isNotBlank()) {
                        GlassGlowBox(cornerRadius = 18, modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = detail.deskripsi,
                                fontSize = 13.sp,
                                color = TextSecondary,
                                modifier = Modifier.padding(14.dp)
                            )
                        }
                    }

                    if (detail.manhwa.isEmpty()) {
                        Text(
                            text = "Belum ada manhwa di koleksi ini. Tekan + untuk menambahkan.",
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 96.dp)
                        ) {
                            items(detail.manhwa, key = { it.id }) { manhwa ->
                                KoleksiManhwaRow(
                                    manhwa = manhwa,
                                    onOpen = { onOpenManhwaDetail(manhwa.id) },
                                    onRemove = { viewModel.askRemoveManhwa(manhwa) },
                                    modifier = Modifier.animateItem()
                                )
                            }
                        }
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .size(56.dp)
                .shadow(12.dp, CircleShape)
                .smoothClickable(
                    shape = CircleShape,
                    scaleDown = 0.90f,
                    onClick = viewModel::openAddPicker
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
                .padding(horizontal = 20.dp, vertical = 16.dp)
        )
    }

    if (state.showAddPicker) {
        val existingIds = state.detail?.manhwa?.map { it.id }?.toSet().orEmpty()
        val available = state.allManhwa.filterNot { it.id in existingIds }

        AlertDialog(
            onDismissRequest = viewModel::closeAddPicker,
            containerColor = SurfaceDark,
            title = { Text("Tambah ke Koleksi", fontWeight = FontWeight.Bold) },
            text = {
                if (available.isEmpty()) {
                    Text(
                        text = "Semua manhwa di katalog sudah ada dalam koleksi ini.",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.height(260.dp)
                    ) {
                        items(available, key = { it.id }) { manhwa ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(GlassFill)
                                    .clickable { viewModel.addManhwa(koleksiId, manhwa.id) }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                CoverImage(
                                    coverPath = manhwa.coverPath,
                                    seed = manhwa.id,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .width(40.dp)
                                        .height(54.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = manhwa.judul,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "${manhwa.genre} • Ch. ${manhwa.chapterTerbaru}",
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = viewModel::closeAddPicker) {
                    Text("Tutup", color = AccentPink)
                }
            }
        )
    }

    state.removeTarget?.let { target ->
        AlertDialog(
            onDismissRequest = viewModel::cancelRemoveManhwa,
            containerColor = SurfaceDark,
            title = { Text("Keluarkan Manhwa", fontWeight = FontWeight.Bold) },
            text = { Text("Keluarkan \"${target.judul}\" dari koleksi ini?") },
            confirmButton = {
                TextButton(onClick = { viewModel.confirmRemoveManhwa(koleksiId) }) {
                    Text("Keluarkan", color = StatusDropped, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::cancelRemoveManhwa) {
                    Text("Batal", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun KoleksiManhwaRow(
    manhwa: Manhwa,
    onOpen: () -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassGlowBox(
        cornerRadius = 20,
        onClick = onOpen,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CoverImage(
                coverPath = manhwa.coverPath,
                seed = manhwa.id,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .width(60.dp)
                    .height(84.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = manhwa.judul,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${manhwa.genre} • Ch. ${manhwa.chapterTerbaru}",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
                FigmaStatusChip(status = manhwa.statusTerbit)
            }
            IconButton(onClick = onRemove, modifier = Modifier.size(36.dp)) {
                Icon(
                    painter = painterResource(R.drawable.ic_fw_trash),
                    contentDescription = "Keluarkan dari koleksi",
                    tint = StatusDropped,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
