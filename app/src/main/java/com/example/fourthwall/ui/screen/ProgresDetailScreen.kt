package com.example.fourthwall.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fourthwall.data.model.PROGRES_STATUS
import com.example.fourthwall.ui.component.CoverImage
import com.example.fourthwall.ui.component.ScreenHeader
import com.example.fourthwall.ui.theme.GlassFill
import com.example.fourthwall.ui.theme.GlassStroke
import com.example.fourthwall.ui.theme.TextSecondary
import com.example.fourthwall.viewmodel.ProgresDetailState
import com.example.fourthwall.viewmodel.ProgresDetailViewModel

@Composable
fun ProgresDetailScreen(
    manhwaId: Int,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProgresDetailViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(manhwaId) { viewModel.load(manhwaId) }
    LaunchedEffect(state.isDeleted) { if (state.isDeleted) onBack() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        ScreenHeader("PROGRES BACA", onBack)

        val manhwa = state.manhwa
        val loadError = state.loadError
        when {
            loadError != null -> Column {
                Text(text = loadError, color = MaterialTheme.colorScheme.error)
                TextButton(onClick = { viewModel.load(manhwaId) }) { Text("Coba lagi") }
            }

            manhwa != null -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    CoverImage(
                        coverPath = manhwa.coverPath,
                        modifier = Modifier
                            .width(90.dp)
                            .height(130.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = manhwa.judul, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${manhwa.author} • ${manhwa.genre}",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                        Text(
                            text = "Chapter terbaru ${manhwa.chapterTerbaru} • ${manhwa.statusTerbit}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                ProgresForm(state = state, viewModel = viewModel)
            }

            else -> CircularProgressIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }

    if (state.showDelete) {
        AlertDialog(
            onDismissRequest = viewModel::cancelDelete,
            title = { Text("Hapus Progres") },
            text = { Text("Hapus progres baca \"${state.manhwa?.judul.orEmpty()}\"?") },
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
private fun ProgresForm(state: ProgresDetailState, viewModel: ProgresDetailViewModel) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(GlassFill)
            .border(1.dp, GlassStroke, shape)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (state.progresId == null) "Tambah ke progres baca" else "Perbarui progres",
            fontWeight = FontWeight.Bold
        )

        Text(text = "Chapter terakhir", fontSize = 12.sp, color = TextSecondary)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(onClick = { viewModel.step(-1) }) { Text("−") }
            OutlinedTextField(
                value = state.chapter,
                onValueChange = viewModel::onChapterChange,
                singleLine = true,
                isError = state.chapterError != null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.weight(1f)
            )
            OutlinedButton(onClick = { viewModel.step(1) }) { Text("+") }
        }
        state.chapterError?.let {
            Text(text = it, fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
        }

        Text(text = "Status baca", fontSize = 12.sp, color = TextSecondary)
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(PROGRES_STATUS) { status ->
                FilterChip(
                    selected = state.status == status,
                    onClick = { viewModel.onStatusChange(status) },
                    label = { Text(status) }
                )
            }
        }

        state.notice?.let { Text(text = it, color = MaterialTheme.colorScheme.primary) }
        state.error?.let { Text(text = it, color = MaterialTheme.colorScheme.error) }

        Button(
            onClick = viewModel::save,
            enabled = !state.isSaving,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (state.isSaving) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
            } else {
                Text("Simpan")
            }
        }

        if (state.progresId != null) {
            OutlinedButton(
                onClick = viewModel::askDelete,
                enabled = !state.isSaving,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Hapus progres")
            }
        }
    }
}