package com.example.fourthwall.ui.screen

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fourthwall.data.model.Genre
import com.example.fourthwall.ui.component.CoverImage
import com.example.fourthwall.viewmodel.ManhwaForm
import com.example.fourthwall.viewmodel.ManhwaViewModel

@Composable
fun ManhwaFormDialog(
    form: ManhwaForm,
    genres: List<Genre>,
    isSaving: Boolean,
    viewModel: ManhwaViewModel
) {
    var genreMenuOpen by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) viewModel.onCoverPick(uri)
    }

    AlertDialog(
        onDismissRequest = viewModel::closeForm,
        title = { Text(if (form.id == null) "Tambah Manhwa" else "Ubah Manhwa") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CoverImage(
                        coverPath = form.coverPath,
                        uri = form.coverUri,
                        modifier = Modifier
                            .width(72.dp)
                            .height(104.dp)
                    )
                    OutlinedButton(
                        onClick = {
                            picker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                    ) {
                        Text("Pilih cover")
                    }
                }

                FormField("Judul", form.judul, form.judulError, viewModel::onJudulChange)
                FormField("Author", form.author, form.authorError, viewModel::onAuthorChange)
                FormField(
                    label = "Sinopsis",
                    value = form.sinopsis,
                    error = form.sinopsisError,
                    onChange = viewModel::onSinopsisChange,
                    singleLine = false
                )

                Box {
                    OutlinedButton(
                        onClick = { genreMenuOpen = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(genres.firstOrNull { it.id == form.genreId }?.nama ?: "Pilih genre")
                        Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
                    }
                    DropdownMenu(
                        expanded = genreMenuOpen,
                        onDismissRequest = { genreMenuOpen = false }
                    ) {
                        genres.forEach { genre ->
                            DropdownMenuItem(
                                text = { Text(genre.nama) },
                                onClick = {
                                    viewModel.onGenreChange(genre.id)
                                    genreMenuOpen = false
                                }
                            )
                        }
                    }
                }
                form.genreError?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
                }

                FormField(
                    label = "Chapter terbaru",
                    value = form.chapterTerbaru,
                    error = form.chapterError,
                    onChange = viewModel::onChapterChange,
                    keyboardType = KeyboardType.Number
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Ongoing", "Tamat").forEach { status ->
                        FilterChip(
                            selected = form.statusTerbit == status,
                            onClick = { viewModel.onStatusChange(status) },
                            label = { Text(status) }
                        )
                    }
                }

                form.serverError?.let {
                    Text(text = it, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = viewModel::save, enabled = !isSaving) { Text("Simpan") }
        },
        dismissButton = {
            TextButton(onClick = viewModel::closeForm) { Text("Batal") }
        }
    )
}

@Composable
private fun FormField(
    label: String,
    value: String,
    error: String?,
    onChange: (String) -> Unit,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 3,
        isError = error != null,
        supportingText = error?.let { message -> { Text(message) } },
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        modifier = Modifier.fillMaxWidth()
    )
}