package com.example.fourthwall.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
fun ManhwaDetailScreen(
    manhwaId: Int,
    isAdmin: Boolean,
    onBack: () -> Unit,
    onOpenProgres: (Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ManhwaViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(manhwaId) { viewModel.loadDetail(manhwaId) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp),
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
                CoverImage(
                    coverPath = manhwa.coverPath,
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(180.dp)
                        .height(260.dp)
                )
                DetailContent(manhwa)
                // Progres baca hanya untuk User.
                if (!isAdmin) {
                    Button(
                        onClick = { onOpenProgres(manhwa.id) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Progres Baca")
                    }
                }
            }

            else -> CircularProgressIndicator(
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
    }
}

@Composable
private fun DetailContent(manhwa: Manhwa) {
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
        Text(text = manhwa.judul, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        InfoRow("Author", manhwa.author)
        InfoRow("Genre", manhwa.genre)
        InfoRow("Chapter terbaru", manhwa.chapterTerbaru.toString())
        InfoRow("Status terbit", manhwa.statusTerbit)
        InfoRow("Sinopsis", manhwa.sinopsis)
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Column {
        Text(text = label, fontSize = 12.sp, color = TextSecondary)
        Text(text = value)
    }
}
