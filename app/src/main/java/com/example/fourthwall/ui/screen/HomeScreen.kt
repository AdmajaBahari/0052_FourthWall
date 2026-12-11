package com.example.fourthwall.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fourthwall.data.model.Progres
import com.example.fourthwall.ui.component.CoverImage
import com.example.fourthwall.ui.theme.GlassFill
import com.example.fourthwall.ui.theme.GlassStroke
import com.example.fourthwall.ui.theme.TextSecondary
import com.example.fourthwall.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    nama: String,
    role: String,
    onOpenManhwa: () -> Unit,
    onOpenGenre: () -> Unit,
    // status null berarti semua progres.
    onOpenProgres: (String?) -> Unit,
    onOpenProgresDetail: (Int) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel()
) {
    val isAdmin = role == "admin"
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Muat ulang setiap Home tampil lagi supaya angka dan streak terbaru.
    if (!isAdmin) {
        LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.load() }
    }

    // Menu dengan aksi null belum dibuat.
    val menus: List<Pair<String, (() -> Unit)?>> = if (isAdmin) {
        listOf("Kelola Manhwa" to onOpenManhwa, "Kelola Genre" to onOpenGenre)
    } else {
        listOf(
            "Daftar Manhwa" to onOpenManhwa,
            "Daftar Genre" to onOpenGenre,
            "Progres Baca" to { onOpenProgres(null) },
            "Catatan" to null,
            "Koleksi" to null
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Halo, $nama", style = MaterialTheme.typography.headlineMedium)
        Text(text = if (isAdmin) "Masuk sebagai Admin" else "Masuk sebagai User")

        if (!isAdmin) {
            val ringkasan = state.ringkasan

            state.error?.let { message ->
                Text(text = message, color = MaterialTheme.colorScheme.error)
                TextButton(onClick = viewModel::load) { Text("Coba lagi") }
            }

            Row(
                modifier = Modifier.height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryCard(
                    label = "Sedang dibaca",
                    value = ringkasan?.reading,
                    detailLabel = "Detail",
                    onDetail = { onOpenProgres("Reading") },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                SummaryCard(
                    label = "Selesai",
                    value = ringkasan?.completed,
                    detailLabel = "Detail",
                    onDetail = { onOpenProgres("Completed") },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }
            Row(
                modifier = Modifier.height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Detail Catatan menyusul di minggu 5.
                SummaryCard(
                    label = "Catatan",
                    value = ringkasan?.catatan,
                    detailLabel = "Detail",
                    onDetail = null,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
                // Kartu streak hanya menampilkan angka.
                SummaryCard(
                    label = "Streak membaca",
                    value = ringkasan?.streak,
                    unit = "hari berturut-turut",
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                )
            }

            Text(
                text = "Lanjut Progres",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
            when {
                state.isLoading && state.reading.isEmpty() -> CircularProgressIndicator()

                state.reading.isEmpty() -> Text(
                    text = "Belum ada progres berstatus Reading",
                    color = TextSecondary
                )

                else -> LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(state.reading, key = { it.id }) { progres ->
                        ReadingCard(
                            progres = progres,
                            onContinue = { onOpenProgresDetail(progres.manhwaId) }
                        )
                    }
                }
            }
        }

        menus.forEach { (label, action) ->
            Card(
                onClick = { action?.invoke() },
                enabled = action != null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = label, modifier = Modifier.padding(16.dp))
            }
        }

        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) {
            Text("Keluar")
        }
    }
}

// detailLabel null berarti kartu tanpa tombol; onDetail null berarti tombol belum aktif.
@Composable
private fun SummaryCard(
    label: String,
    value: Int?,
    modifier: Modifier = Modifier,
    unit: String? = null,
    detailLabel: String? = null,
    onDetail: (() -> Unit)? = null
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(GlassFill)
            .border(1.dp, GlassStroke, shape)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(text = label, fontSize = 12.sp, color = TextSecondary)
        Text(text = value?.toString() ?: "-", fontSize = 32.sp, fontWeight = FontWeight.Bold)
        if (unit != null) {
            Text(text = unit, fontSize = 12.sp, color = TextSecondary)
        }
        if (detailLabel != null) {
            TextButton(onClick = { onDetail?.invoke() }, enabled = onDetail != null) {
                Text(detailLabel)
            }
        }
    }
}

@Composable
private fun ReadingCard(progres: Progres, onContinue: () -> Unit) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .width(170.dp)
            .clip(shape)
            .background(GlassFill)
            .border(1.dp, GlassStroke, shape)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CoverImage(
            coverPath = progres.coverPath,
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        )
        Text(
            text = progres.judul,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "Chapter ${progres.chapterTerakhir} • ${progres.status}",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.primary
        )
        Button(onClick = onContinue, modifier = Modifier.fillMaxWidth()) {
            Text("Lanjut Progres", fontSize = 12.sp)
        }
    }
}