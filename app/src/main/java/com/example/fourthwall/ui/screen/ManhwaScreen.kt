package com.example.fourthwall.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fourthwall.ui.component.FigmaFilterChip
import com.example.fourthwall.ui.component.FigmaManhwaCard
import com.example.fourthwall.ui.component.FigmaSearchField
import com.example.fourthwall.ui.component.FloatingNavbar
import com.example.fourthwall.ui.component.FloatingNoticePopup
import com.example.fourthwall.ui.component.rememberNavbarCollapseState
import com.example.fourthwall.ui.component.smoothClickable
import com.example.fourthwall.ui.theme.AccentPink
import com.example.fourthwall.ui.theme.GlassAccentFill
import com.example.fourthwall.ui.theme.GlassStroke
import com.example.fourthwall.ui.theme.OnAccent
import com.example.fourthwall.ui.theme.TextSecondary
import com.example.fourthwall.viewmodel.ManhwaViewModel

@Composable
fun ManhwaScreen(
    nama: String,
    role: String,
    focusSearchOnStart: Boolean = false,
    onBackToHome: () -> Unit = {},
    onOpenDetail: (Int) -> Unit,
    onOpenGenre: () -> Unit,
    onOpenSettings: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ManhwaViewModel = viewModel()
) {
    val isAdmin = role == "admin"
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val searchFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val navbarState = rememberNavbarCollapseState()
    var isSearchActive by rememberSaveable(focusSearchOnStart) {
        mutableStateOf(focusSearchOnStart)
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refresh()
    }

    LaunchedEffect(focusSearchOnStart) {
        if (focusSearchOnStart) {
            isSearchActive = true
            runCatching { searchFocusRequester.requestFocus() }
            keyboardController?.show()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(navbarState.nestedScrollConnection)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 20.dp, end = 20.dp, top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            FloatingNavbar(
                userName = nama,
                userRole = role,
                collapsed = navbarState.collapsed,
                onExpand = navbarState::expand,
                onSearchClick = {
                    if (!isSearchActive) {
                        isSearchActive = true
                        runCatching { searchFocusRequester.requestFocus() }
                        keyboardController?.show()
                    } else {
                        onBackToHome()
                    }
                },
                onOpenSettings = onOpenSettings,
                onOpenGenre = onOpenGenre,
                onLogout = onLogout
            )

            FigmaSearchField(
                value = state.query,
                onValueChange = viewModel::onQueryChange,
                placeholder = "Cari judul manhwa...",
                focusRequester = searchFocusRequester,
                onFocusChange = { focused ->
                    if (focused) isSearchActive = true
                }
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FigmaFilterChip(
                        label = "Semua",
                        selected = state.selectedGenreId == null,
                        onClick = { viewModel.onGenreFilter(null) }
                    )
                }
                items(state.genres, key = { it.id }) { genre ->
                    FigmaFilterChip(
                        label = genre.nama,
                        selected = state.selectedGenreId == genre.id,
                        onClick = { viewModel.onGenreFilter(genre.id) }
                    )
                }
                item {
                    val shape = RoundedCornerShape(16.dp)
                    Box(
                        modifier = Modifier
                            .height(32.dp)
                            .smoothClickable(
                                shape = shape,
                                scaleDown = 0.94f,
                                onClick = onOpenGenre
                            )
                            .background(GlassAccentFill)
                            .border(1.dp, GlassStroke, shape)
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isAdmin) "⚙ Kelola Genre" else "Daftar Genre",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentPink
                        )
                    }
                }
            }

            val loadError = state.loadError
            when {
                state.isLoading -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = AccentPink)
                }

                loadError != null -> Column {
                    Text(text = loadError, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                    TextButton(onClick = viewModel::refresh) { Text("Coba lagi") }
                }

                state.manhwa.isEmpty() -> Text(
                    text = if (state.query.isBlank() && state.selectedGenreId == null) {
                        "Belum ada manhwa di katalog."
                    } else {
                        "Manhwa tidak ditemukan."
                    },
                    color = TextSecondary,
                    fontSize = 13.sp
                )

                else -> {
                    val rows = remember(state.manhwa) { state.manhwa.chunked(2) }
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(bottom = 176.dp)
                    ) {
                        items(
                            items = rows,
                            key = { row -> row.first().id }
                        ) { rowItems ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .animateItem(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                rowItems.forEach { manhwa ->
                                    FigmaManhwaCard(
                                        manhwa = manhwa,
                                        badgeLabel = manhwa.genre,
                                        onClick = { onOpenDetail(manhwa.id) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (rowItems.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }

        if (isAdmin) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, bottom = 96.dp)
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
        }

        FloatingNoticePopup(
            message = state.notice,
            onDismiss = viewModel::clearNotice,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(horizontal = 20.dp, vertical = 78.dp)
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
}
