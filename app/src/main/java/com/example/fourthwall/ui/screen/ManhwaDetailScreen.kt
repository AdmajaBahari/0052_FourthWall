package com.example.fourthwall.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fourthwall.R
import com.example.fourthwall.data.model.Catatan
import com.example.fourthwall.data.model.CatatanRequest
import com.example.fourthwall.data.model.Koleksi
import com.example.fourthwall.data.model.Manhwa
import com.example.fourthwall.data.model.Progres
import com.example.fourthwall.repository.CatatanRepository
import com.example.fourthwall.repository.KoleksiRepository
import com.example.fourthwall.repository.ProgresRepository
import com.example.fourthwall.ui.component.CoverImage
import com.example.fourthwall.ui.component.FigmaStatusChip
import com.example.fourthwall.ui.component.FloatingNoticePopup
import com.example.fourthwall.ui.component.GlassGlowBox
import com.example.fourthwall.ui.component.ScreenHeader
import com.example.fourthwall.ui.component.smoothClickable
import com.example.fourthwall.ui.theme.AccentPink
import com.example.fourthwall.ui.theme.DisplayFontFamily
import com.example.fourthwall.ui.theme.GlassAccentFill
import com.example.fourthwall.ui.theme.GlassFill
import com.example.fourthwall.ui.theme.GlassFillStrong
import com.example.fourthwall.ui.theme.GlassStroke
import com.example.fourthwall.ui.theme.OnAccent
import com.example.fourthwall.ui.theme.StatusDropped
import com.example.fourthwall.ui.theme.StatusDroppedBg
import com.example.fourthwall.ui.theme.SurfaceDark
import com.example.fourthwall.ui.theme.TextPrimary
import com.example.fourthwall.ui.theme.TextSecondary
import com.example.fourthwall.viewmodel.CatatanForm
import com.example.fourthwall.viewmodel.ManhwaViewModel
import kotlinx.coroutines.launch

@Composable
fun ManhwaDetailScreen(
    manhwaId: Int,
    isAdmin: Boolean,
    onBack: () -> Unit,
    onDeleted: (String) -> Unit = { onBack() },
    onOpenProgres: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ManhwaViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    val progresRepository = remember { ProgresRepository() }
    val catatanRepository = remember { CatatanRepository() }
    val koleksiRepository = remember { KoleksiRepository() }

    var myProgres by remember { mutableStateOf<Progres?>(null) }
    var myNotes by remember { mutableStateOf<List<Catatan>>(emptyList()) }
    var myKoleksi by remember { mutableStateOf<List<Koleksi>>(emptyList()) }
    var showKoleksiDialog by remember { mutableStateOf(false) }
    var noteForm by remember { mutableStateOf<CatatanForm?>(null) }
    var isNoteSaving by remember { mutableStateOf(false) }
    var deleteNoteTarget by remember { mutableStateOf<Catatan?>(null) }
    var detailNotice by remember { mutableStateOf<String?>(null) }
    var detailNoticeError by remember { mutableStateOf(false) }

    fun loadUserExtras() {
        if (isAdmin) return
        scope.launch {
            progresRepository.list("", null).onSuccess { list ->
                myProgres = list.firstOrNull { it.manhwaId == manhwaId }
            }
            catatanRepository.list("", manhwaId).onSuccess { list ->
                myNotes = list
            }
            koleksiRepository.list("").onSuccess { list ->
                myKoleksi = list
            }
        }
    }

    LaunchedEffect(manhwaId) {
        viewModel.loadDetail(manhwaId)
        loadUserExtras()
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        loadUserExtras()
    }

    LaunchedEffect(state.isDetailDeleted) {
        if (state.isDetailDeleted) {
            onDeleted(state.notice ?: "Manhwa berhasil dihapus")
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ScreenHeader("DETAIL MANHWA", onBack)

            val manhwa = state.detail
            val error = state.detailError
            when {
                error != null -> Column {
                    Text(text = error, color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = { viewModel.loadDetail(manhwaId) }) { Text("Coba lagi") }
                }

                manhwa != null -> {
                    if (isAdmin) {
                        AdminDetailActions(
                            onEdit = { viewModel.openEdit(manhwa) },
                            onDelete = { viewModel.askDelete(manhwa) }
                        )
                    }

                    ManhwaInfoFigmaCard(manhwa)

                    if (!isAdmin) {
                        ProgresSayaCard(
                            progres = myProgres,
                            onOpenProgres = { onOpenProgres(manhwa.id) },
                            onKoleksiClick = {
                                detailNotice = null
                                showKoleksiDialog = true
                            }
                        )

                        CatatanPribadiCard(
                            notes = myNotes,
                            onAddNote = {
                                noteForm = CatatanForm(
                                    manhwaId = manhwa.id,
                                    manhwaJudul = manhwa.judul
                                )
                            },
                            onEditNote = { catatan ->
                                noteForm = CatatanForm(
                                    id = catatan.id,
                                    manhwaId = catatan.manhwaId,
                                    manhwaJudul = catatan.manhwaJudul,
                                    judul = catatan.judul,
                                    isi = catatan.isi
                                )
                            },
                            onDeleteNote = { deleteNoteTarget = it }
                        )
                    }
                }

                else -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = AccentPink)
                }
            }
        }

        FloatingNoticePopup(
            message = detailNotice ?: state.notice,
            isError = detailNoticeError,
            onDismiss = {
                detailNotice = null
                detailNoticeError = false
                viewModel.clearNotice()
            },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        )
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
            containerColor = SurfaceDark,
            title = { Text("Hapus Manhwa", fontWeight = FontWeight.Bold) },
            text = { Text("Hapus manhwa \"${target.judul}\"?") },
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

    noteForm?.let { form ->
        val currentManhwa = state.detail
        CatatanFormDialog(
            form = form,
            manhwaOptions = listOfNotNull(currentManhwa),
            isSaving = isNoteSaving,
            lockManhwa = true,
            onManhwaSelect = {},
            onJudulChange = { noteForm = form.copy(judul = it, error = null) },
            onIsiChange = { noteForm = form.copy(isi = it, error = null) },
            onDismiss = { noteForm = null },
            onSave = {
                val judul = form.judul.trim()
                val isi = form.isi.trim()
                when {
                    judul.isEmpty() || judul.length > 200 ->
                        noteForm = form.copy(error = "Judul wajib diisi, maksimal 200 karakter")

                    isi.isEmpty() || isi.length > 10000 ->
                        noteForm = form.copy(error = "Isi wajib diisi, maksimal 10000 karakter")

                    else -> {
                        isNoteSaving = true
                        scope.launch {
                            val result = if (form.id == null) {
                                catatanRepository.create(
                                    CatatanRequest(
                                        manhwaId = manhwaId,
                                        judul = judul,
                                        isi = isi
                                    )
                                )
                            } else {
                                catatanRepository.update(
                                    form.id,
                                    CatatanRequest(judul = judul, isi = isi)
                                )
                            }
                            isNoteSaving = false
                            result
                                .onSuccess {
                                    noteForm = null
                                    detailNoticeError = false
                                    detailNotice = if (form.id == null) {
                                        "Catatan disimpan"
                                    } else {
                                        "Catatan diperbarui"
                                    }
                                    loadUserExtras()
                                }
                                .onFailure { err ->
                                    detailNoticeError = true
                                    detailNotice = err.message ?: "Gagal menyimpan catatan"
                                    noteForm = form.copy(error = err.message)
                                }
                        }
                    }
                }
            }
        )
    }

    deleteNoteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteNoteTarget = null },
            containerColor = SurfaceDark,
            title = { Text("Hapus Catatan", fontWeight = FontWeight.Bold) },
            text = { Text("Hapus catatan \"${target.judul}\"?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        val id = target.id
                        deleteNoteTarget = null
                        scope.launch {
                            catatanRepository.delete(id)
                                .onSuccess { res ->
                                    detailNoticeError = false
                                    detailNotice = res.message
                                    loadUserExtras()
                                }
                                .onFailure { err ->
                                    detailNoticeError = true
                                    detailNotice = err.message ?: "Gagal menghapus catatan"
                                }
                        }
                    }
                ) {
                    Text("Hapus", color = StatusDropped, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteNoteTarget = null }) {
                    Text("Batal", color = TextSecondary)
                }
            }
        )
    }

    if (showKoleksiDialog) {
        AlertDialog(
            onDismissRequest = { showKoleksiDialog = false },
            containerColor = SurfaceDark,
            title = { Text("Simpan ke Koleksi", fontWeight = FontWeight.Bold) },
            text = {
                if (myKoleksi.isEmpty()) {
                    Text(
                        text = "Belum ada koleksi. Buat koleksi dulu di menu Library > Koleksi.",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        myKoleksi.forEach { koleksi ->
                            val sudahMasuk = manhwaId in koleksi.manhwaIds
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (sudahMasuk) GlassAccentFill else GlassFill)
                                    .clickable {
                                        showKoleksiDialog = false
                                        scope.launch {
                                            val result = if (sudahMasuk) {
                                                koleksiRepository.removeManhwa(koleksi.id, manhwaId)
                                            } else {
                                                koleksiRepository.addManhwa(koleksi.id, manhwaId)
                                            }
                                            result
                                                .onSuccess { res ->
                                                    detailNoticeError = false
                                                    detailNotice = res.message
                                                    loadUserExtras()
                                                }
                                                .onFailure { err ->
                                                    detailNoticeError = true
                                                    detailNotice = err.message ?: "Gagal memperbarui koleksi"
                                                }
                                        }
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = koleksi.nama,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "${koleksi.jumlahManhwa} manhwa",
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                }
                                Text(
                                    text = if (sudahMasuk) "✓ Tersimpan" else "+ Tambah",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (sudahMasuk) AccentPink else TextSecondary
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showKoleksiDialog = false }) {
                    Text("Tutup", color = AccentPink)
                }
            }
        )
    }
}

@Composable
private fun AdminDetailActions(
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val pillShape = RoundedCornerShape(24.dp)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .height(44.dp)
                .smoothClickable(shape = pillShape, scaleDown = 0.95f, onClick = onEdit)
                .background(GlassFillStrong)
                .border(1.dp, GlassStroke, pillShape),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_fw_pen),
                contentDescription = null,
                tint = TextPrimary,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "Edit Manhwa",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .height(44.dp)
                .smoothClickable(shape = pillShape, scaleDown = 0.95f, onClick = onDelete)
                .background(StatusDroppedBg)
                .border(1.dp, StatusDropped, pillShape),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_fw_trash),
                contentDescription = null,
                tint = StatusDropped,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "Hapus",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = StatusDropped
            )
        }
    }
}

@Composable
private fun ManhwaInfoFigmaCard(manhwa: Manhwa) {
    GlassGlowBox(cornerRadius = 22, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                CoverImage(
                    coverPath = manhwa.coverPath,
                    seed = manhwa.id,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .width(110.dp)
                        .height(152.dp)
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = manhwa.judul,
                        fontFamily = DisplayFontFamily,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Author: ${manhwa.author}",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    Text(
                        text = "Chapter Terbaru: Ch. ${manhwa.chapterTerbaru}",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(GlassAccentFill)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = manhwa.genre,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                color = AccentPink
                            )
                        }
                        FigmaStatusChip(status = manhwa.statusTerbit)
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Sinopsis",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = manhwa.sinopsis,
                    fontSize = 12.sp,
                    lineHeight = 19.sp,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun ProgresSayaCard(
    progres: Progres?,
    onOpenProgres: () -> Unit,
    onKoleksiClick: () -> Unit
) {
    GlassGlowBox(cornerRadius = 22, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Progres Baca Saya",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                if (progres != null) {
                    FigmaStatusChip(status = progres.status)
                }
            }

            Text(
                text = if (progres != null) {
                    "Chapter Terakhir: Chapter ${progres.chapterTerakhir}"
                } else {
                    "Belum tercatat dalam progres baca"
                },
                fontSize = 13.sp,
                color = TextSecondary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .smoothClickable(
                            shape = RoundedCornerShape(24.dp),
                            scaleDown = 0.95f,
                            onClick = onOpenProgres
                        )
                        .background(AccentPink),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (progres == null) "Tambah Progres" else "Perbarui Progres",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnAccent
                    )
                }

                val ghostShape = RoundedCornerShape(24.dp)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .smoothClickable(
                            shape = ghostShape,
                            scaleDown = 0.95f,
                            onClick = onKoleksiClick
                        )
                        .background(GlassFillStrong)
                        .border(1.dp, GlassStroke, ghostShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "+ Koleksi",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun CatatanPribadiCard(
    notes: List<Catatan>,
    onAddNote: () -> Unit,
    onEditNote: (Catatan) -> Unit,
    onDeleteNote: (Catatan) -> Unit
) {
    GlassGlowBox(cornerRadius = 22, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Catatan Pribadi",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            notes.forEach { catatan ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .smoothClickable(
                            shape = RoundedCornerShape(14.dp),
                            scaleDown = 0.98f,
                            onClick = { onEditNote(catatan) }
                        )
                        .background(GlassFill)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = catatan.judul,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Text(
                            text = catatan.isi,
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                    }
                    IconButton(
                        onClick = { onDeleteNote(catatan) },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_fw_trash),
                            contentDescription = "Hapus catatan",
                            tint = StatusDropped,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Tombol garis putus-putus "+ Tambah Catatan" sesuai desain Figma.
            val dashedStroke = remember {
                Stroke(
                    width = 3f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .smoothClickable(
                        shape = RoundedCornerShape(14.dp),
                        scaleDown = 0.96f,
                        onClick = onAddNote
                    )
                    .background(AccentPink.copy(alpha = 0.10f))
                    .drawBehind {
                        drawRoundRect(
                            color = AccentPink.copy(alpha = 0.6f),
                            cornerRadius = CornerRadius(14.dp.toPx()),
                            style = dashedStroke
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "+ Tambah Catatan",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = AccentPink
                )
            }
        }
    }
}
