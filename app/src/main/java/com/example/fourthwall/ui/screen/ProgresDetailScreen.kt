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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fourthwall.data.model.PROGRES_STATUS
import com.example.fourthwall.ui.component.CoverImage
import com.example.fourthwall.ui.component.FigmaFilterChip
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
import com.example.fourthwall.viewmodel.ProgresDetailState
import com.example.fourthwall.viewmodel.ProgresDetailViewModel

@Composable
fun ProgresDetailScreen(
    manhwaId: Int,
    onBack: () -> Unit,
    onDeleted: (String) -> Unit = { onBack() },
    modifier: Modifier = Modifier,
    viewModel: ProgresDetailViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(manhwaId) { viewModel.load(manhwaId) }
    LaunchedEffect(state.isDeleted) {
        if (state.isDeleted) {
            onDeleted(state.notice ?: "Progres berhasil dihapus")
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
            ScreenHeader("PROGRES BACA", onBack)

            val manhwa = state.manhwa
            val loadError = state.loadError
            when {
                loadError != null -> Column {
                    Text(text = loadError, color = MaterialTheme.colorScheme.error)
                    TextButton(onClick = { viewModel.load(manhwaId) }) { Text("Coba lagi") }
                }

                manhwa != null -> {
                    GlassGlowBox(cornerRadius = 22, modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            CoverImage(
                                coverPath = manhwa.coverPath,
                                seed = manhwa.id,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .width(92.dp)
                                    .height(132.dp)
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
                                            color = AccentPink
                                        )
                                    }
                                    FigmaStatusChip(status = manhwa.statusTerbit)
                                }
                            }
                        }
                    }
                    ProgresFormCard(state = state, viewModel = viewModel)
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
            message = state.error ?: state.notice,
            isError = state.error != null,
            onDismiss = viewModel::clearNotice,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(horizontal = 20.dp, vertical = 16.dp)
        )
    }

    if (state.showDelete) {
        AlertDialog(
            onDismissRequest = viewModel::cancelDelete,
            containerColor = SurfaceDark,
            title = { Text("Hapus Progres", fontWeight = FontWeight.Bold) },
            text = { Text("Hapus progres baca \"${state.manhwa?.judul.orEmpty()}\"?") },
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
private fun ProgresFormCard(state: ProgresDetailState, viewModel: ProgresDetailViewModel) {
    GlassGlowBox(cornerRadius = 22, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (state.progresId == null) "Tambah ke Progres Baca" else "Perbarui Progres",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Chapter Terakhir", fontSize = 12.sp, color = TextSecondary)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val stepShape = RoundedCornerShape(16.dp)
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .smoothClickable(
                                shape = stepShape,
                                scaleDown = 0.92f,
                                onClick = { viewModel.step(-1) }
                            )
                            .background(GlassFillStrong)
                            .border(1.dp, GlassStroke, stepShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("−", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    }

                    OutlinedTextField(
                        value = state.chapter,
                        onValueChange = viewModel::onChapterChange,
                        singleLine = true,
                        isError = state.chapterError != null,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = GlassFill,
                            unfocusedContainerColor = GlassFill,
                            focusedBorderColor = AccentPink,
                            unfocusedBorderColor = GlassStroke
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .smoothClickable(
                                shape = stepShape,
                                scaleDown = 0.92f,
                                onClick = { viewModel.step(1) }
                            )
                            .background(GlassFillStrong)
                            .border(1.dp, GlassStroke, stepShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("+", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    }
                }
                state.chapterError?.let {
                    Text(text = it, fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "Status Baca", fontSize = 12.sp, color = TextSecondary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(PROGRES_STATUS) { status ->
                        FigmaFilterChip(
                            label = status,
                            selected = state.status == status,
                            onClick = { viewModel.onStatusChange(status) }
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .smoothClickable(
                        shape = RoundedCornerShape(24.dp),
                        enabled = !state.isSaving,
                        scaleDown = 0.96f,
                        onClick = viewModel::save
                    )
                    .background(AccentPink),
                contentAlignment = Alignment.Center
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(
                        color = OnAccent,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text(
                        text = "Simpan Progres",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnAccent
                    )
                }
            }

            if (state.progresId != null) {
                val dangerShape = RoundedCornerShape(24.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .smoothClickable(
                            shape = dangerShape,
                            enabled = !state.isSaving,
                            scaleDown = 0.96f,
                            onClick = viewModel::askDelete
                        )
                        .background(StatusDroppedBg)
                        .border(1.dp, StatusDropped, dangerShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Hapus Progres",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = StatusDropped
                    )
                }
            }
        }
    }
}
