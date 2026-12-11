package com.example.fourthwall.ui.screen

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.fourthwall.R
import com.example.fourthwall.data.model.Genre
import com.example.fourthwall.ui.component.CoverImage
import com.example.fourthwall.ui.component.FigmaFilterChip
import com.example.fourthwall.ui.component.GlassGlowBox
import com.example.fourthwall.ui.component.ScreenHeader
import com.example.fourthwall.ui.component.fourthWallBackground
import com.example.fourthwall.ui.component.smoothClickable
import com.example.fourthwall.ui.theme.AccentPink
import com.example.fourthwall.ui.theme.GlassFill
import com.example.fourthwall.ui.theme.GlassFillStrong
import com.example.fourthwall.ui.theme.GlassStroke
import com.example.fourthwall.ui.theme.OnAccent
import com.example.fourthwall.ui.theme.TextPrimary
import com.example.fourthwall.ui.theme.TextSecondary
import com.example.fourthwall.viewmodel.ManhwaForm
import com.example.fourthwall.viewmodel.ManhwaViewModel

@Composable
fun ManhwaFormDialog(
    form: ManhwaForm,
    genres: List<Genre>,
    isSaving: Boolean,
    viewModel: ManhwaViewModel
) {
    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) viewModel.onCoverPick(uri)
    }
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    Dialog(
        onDismissRequest = viewModel::closeForm,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .fourthWallBackground()
        ) {
            AnimatedVisibility(
                visible = visible,
                enter = slideInVertically(
                    initialOffsetY = { it / 10 },
                    animationSpec = tween(250, easing = FastOutSlowInEasing)
                ) + fadeIn(tween(220))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .imePadding()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
            ScreenHeader(
                title = if (form.id == null) "TAMBAH MANHWA" else "UBAH MANHWA",
                onBack = viewModel::closeForm
            )

            GlassGlowBox(cornerRadius = 22, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    val coverShape = RoundedCornerShape(16.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(133.dp)
                            .clip(coverShape)
                            .background(GlassFill)
                            .border(1.dp, GlassStroke, coverShape)
                            .clickable {
                                picker.launch(
                                    PickVisualMediaRequest(
                                        ActivityResultContracts.PickVisualMedia.ImageOnly
                                    )
                                )
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (form.coverUri != null || !form.coverPath.isNullOrBlank()) {
                            CoverImage(
                                coverPath = form.coverPath,
                                uri = form.coverUri,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .width(76.dp)
                                    .height(108.dp)
                            )
                        } else {
                            Icon(
                                painter = painterResource(R.drawable.ic_fw_image),
                                contentDescription = null,
                                tint = AccentPink,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Text(
                            text = "Pilih Cover dari Penyimpanan Perangkat",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextPrimary
                        )
                    }

                    FigmaFormInput(
                        label = "Judul Manhwa",
                        value = form.judul,
                        placeholder = "Contoh: Shadow Garden",
                        error = form.judulError,
                        onChange = viewModel::onJudulChange
                    )

                    FigmaFormInput(
                        label = "Author / Kreator",
                        value = form.author,
                        placeholder = "Contoh: Sung-Jin",
                        error = form.authorError,
                        onChange = viewModel::onAuthorChange
                    )

                    FigmaFormInput(
                        label = "Chapter Terbaru",
                        value = form.chapterTerbaru,
                        placeholder = "Contoh: 47",
                        error = form.chapterError,
                        onChange = viewModel::onChapterChange,
                        keyboardType = KeyboardType.Number
                    )

                    FigmaFormInput(
                        label = "Sinopsis",
                        value = form.sinopsis,
                        placeholder = "Ringkasan cerita manhwa...",
                        error = form.sinopsisError,
                        onChange = viewModel::onSinopsisChange,
                        singleLine = false
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Genre Utama (pilih satu)",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(genres, key = { it.id }) { genre ->
                                FigmaFilterChip(
                                    label = genre.nama,
                                    selected = form.genreId == genre.id,
                                    onClick = { viewModel.onGenreChange(genre.id) }
                                )
                            }
                        }
                        form.genreError?.let {
                            Text(
                                text = it,
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Status Terbit",
                            fontSize = 12.sp,
                            color = TextSecondary
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Ongoing", "Tamat").forEach { status ->
                                FigmaFilterChip(
                                    label = status,
                                    selected = form.statusTerbit == status,
                                    onClick = { viewModel.onStatusChange(status) }
                                )
                            }
                        }
                    }

                    form.serverError?.let {
                        Text(
                            text = it,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        val ghostShape = RoundedCornerShape(24.dp)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .smoothClickable(
                                    shape = ghostShape,
                                    scaleDown = 0.95f,
                                    onClick = viewModel::closeForm
                                )
                                .background(GlassFillStrong)
                                .border(1.dp, GlassStroke, ghostShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Batal",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .smoothClickable(
                                    shape = RoundedCornerShape(24.dp),
                                    enabled = !isSaving,
                                    scaleDown = 0.95f,
                                    onClick = viewModel::save
                                )
                                .background(AccentPink),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSaving) {
                                CircularProgressIndicator(
                                    color = OnAccent,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Text(
                                    text = "Simpan",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = OnAccent
                                )
                            }
                        }
                    }
                }
            }
                }
            }
        }
    }
}

@Composable
private fun FigmaFormInput(
    label: String,
    value: String,
    placeholder: String,
    error: String?,
    onChange: (String) -> Unit,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = label, fontSize = 12.sp, color = TextSecondary)
        OutlinedTextField(
            value = value,
            onValueChange = onChange,
            placeholder = { Text(placeholder, fontSize = 13.sp, color = TextSecondary) },
            singleLine = singleLine,
            minLines = if (singleLine) 1 else 3,
            maxLines = if (singleLine) 1 else 5,
            isError = error != null,
            supportingText = error?.let { message -> { Text(message) } },
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = GlassFill,
                unfocusedContainerColor = GlassFill,
                errorContainerColor = GlassFill,
                focusedBorderColor = AccentPink,
                unfocusedBorderColor = GlassStroke
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}
