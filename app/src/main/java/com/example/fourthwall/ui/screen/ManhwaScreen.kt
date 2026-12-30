package com.example.fourthwall.ui.screen

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import com.example.fourthwall.R
import com.example.fourthwall.data.model.Manhwa
import com.example.fourthwall.ui.component.CoverImage
import com.example.fourthwall.ui.component.FigmaFilterChip
import com.example.fourthwall.ui.component.FigmaSearchField
import com.example.fourthwall.ui.component.FigmaStatusChip
import com.example.fourthwall.ui.component.FloatingNavbar
import com.example.fourthwall.ui.component.FloatingNoticePopup
import com.example.fourthwall.ui.component.GlassGlowBox
import com.example.fourthwall.ui.component.rememberNavbarCollapseState
import com.example.fourthwall.ui.component.smoothClickable
import com.example.fourthwall.ui.theme.AccentPink
import com.example.fourthwall.ui.theme.AccentPinkSoft
import com.example.fourthwall.ui.theme.GlassAccentFill
import com.example.fourthwall.ui.theme.GlassBarSurface
import com.example.fourthwall.ui.theme.GlassFill
import com.example.fourthwall.ui.theme.GlassFillStrong
import com.example.fourthwall.ui.theme.GlassStroke
import com.example.fourthwall.ui.theme.OnAccent
import com.example.fourthwall.ui.theme.TextPrimary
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
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val navbarState = rememberNavbarCollapseState()
    var isSearchActive by rememberSaveable(focusSearchOnStart) {
        mutableStateOf(focusSearchOnStart)
    }
    var isSearchFocused by remember { mutableStateOf(false) }
    var suggestionDismissed by remember { mutableStateOf(false) }

    val showSuggestions = isSearchFocused && state.query.trim().length >= 3 && !suggestionDismissed

    val shimmerBrush = rememberSkeletonShimmerBrush()
    val morphProgress = remember { Animatable(1f) }
    var wasLoading by remember { mutableStateOf(false) }
    val animatedRowIds = remember { mutableSetOf<Int>() }

    LaunchedEffect(state.isLoading) {
        if (state.isLoading) {
            wasLoading = true
            animatedRowIds.clear()
            morphProgress.snapTo(0f)
        } else if (wasLoading) {
            wasLoading = false
            morphProgress.snapTo(0f)
            morphProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing)
            )
        }
    }

    BackHandler(enabled = showSuggestions) {
        suggestionDismissed = true
        focusManager.clearFocus()
        keyboardController?.hide()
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
                onValueChange = {
                    suggestionDismissed = false
                    viewModel.onQueryChange(it)
                },
                placeholder = "Cari judul manhwa...",
                focusRequester = searchFocusRequester,
                onFocusChange = { focused ->
                    isSearchFocused = focused
                    if (focused) {
                        isSearchActive = true
                        suggestionDismissed = false
                    }
                },
                onSearch = {
                    suggestionDismissed = true
                    focusManager.clearFocus()
                    keyboardController?.hide()
                }
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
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
                        state.isLoading -> {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                contentPadding = PaddingValues(bottom = 176.dp)
                            ) {
                                items(3) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        ManhwaCardSkeleton(
                                            shimmerBrush = shimmerBrush,
                                            modifier = Modifier.weight(1f)
                                        )
                                        ManhwaCardSkeleton(
                                            shimmerBrush = shimmerBrush,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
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
                                    val rowKey = rowItems.first().id
                                    val shouldAnimateFadeUp = remember(rowKey) {
                                        rowKey !in animatedRowIds && morphProgress.value >= 1f
                                    }
                                    val fadeUpAlpha = remember(rowKey) {
                                        Animatable(if (shouldAnimateFadeUp) 0f else 1f)
                                    }
                                    val fadeUpOffsetY = remember(rowKey) {
                                        Animatable(if (shouldAnimateFadeUp) 1f else 0f)
                                    }

                                    LaunchedEffect(rowKey) {
                                        if (shouldAnimateFadeUp) {
                                            animatedRowIds.add(rowKey)
                                            launch {
                                                fadeUpAlpha.animateTo(
                                                    targetValue = 1f,
                                                    animationSpec = tween(
                                                        durationMillis = 300,
                                                        easing = FastOutSlowInEasing
                                                    )
                                                )
                                            }
                                            launch {
                                                fadeUpOffsetY.animateTo(
                                                    targetValue = 0f,
                                                    animationSpec = tween(
                                                        durationMillis = 300,
                                                        easing = FastOutSlowInEasing
                                                    )
                                                )
                                            }
                                        } else {
                                            animatedRowIds.add(rowKey)
                                        }
                                    }

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .animateItem()
                                            .graphicsLayer {
                                                alpha = fadeUpAlpha.value
                                                translationY = fadeUpOffsetY.value * 24.dp.toPx()
                                            },
                                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                                    ) {
                                        rowItems.forEach { manhwa ->
                                            MorphingManhwaCard(
                                                manhwa = manhwa,
                                                badgeLabel = manhwa.genre,
                                                morphProgress = morphProgress.value,
                                                shimmerBrush = shimmerBrush,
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

                LiveSuggestionDropdown(
                    visible = showSuggestions,
                    query = state.query.trim(),
                    suggestions = state.manhwa.take(5),
                    isLoading = state.isLoading,
                    shimmerBrush = shimmerBrush,
                    onSelect = { manhwa ->
                        suggestionDismissed = true
                        focusManager.clearFocus()
                        keyboardController?.hide()
                        onOpenDetail(manhwa.id)
                    },
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .zIndex(10f)
                )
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

@Composable
private fun rememberSkeletonShimmerBrush(): Brush {
    val transition = rememberInfiniteTransition(label = "skeletonShimmer")
    val translate by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1100f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1100, easing = LinearEasing)
        ),
        label = "shimmerTranslate"
    )
    return Brush.linearGradient(
        colors = listOf(
            GlassFill,
            AccentPink.copy(alpha = 0.16f),
            GlassFillStrong,
            GlassFill
        ),
        start = Offset(translate - 280f, translate - 280f),
        end = Offset(translate, translate)
    )
}

@Composable
private fun ManhwaCardSkeleton(
    shimmerBrush: Brush,
    modifier: Modifier = Modifier
) {
    GlassGlowBox(
        cornerRadius = 22,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(shimmerBrush)
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.78f)
                    .height(16.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(shimmerBrush)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .width(64.dp)
                        .height(20.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(shimmerBrush)
                )
                Box(
                    modifier = Modifier
                        .width(38.dp)
                        .height(14.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(shimmerBrush)
                )
            }
            Box(
                modifier = Modifier
                    .width(76.dp)
                    .height(23.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(shimmerBrush)
            )
        }
    }
}

@Composable
private fun MorphingManhwaCard(
    manhwa: Manhwa,
    badgeLabel: String,
    morphProgress: Float,
    shimmerBrush: Brush,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // 3 gelombang morph (~700 ms total): cover -> judul & badge -> chapter & status.
    val coverAlpha = ((morphProgress - 0.0f) / 0.42f).coerceIn(0f, 1f)
    val titleBadgeAlpha = ((morphProgress - 0.25f) / 0.45f).coerceIn(0f, 1f)
    val bottomAlpha = ((morphProgress - 0.50f) / 0.50f).coerceIn(0f, 1f)

    GlassGlowBox(
        cornerRadius = 22,
        onClick = onClick,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                CoverImage(
                    coverPath = manhwa.coverPath,
                    seed = manhwa.id,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(152.dp)
                        .graphicsLayer { alpha = coverAlpha }
                )
                if (coverAlpha < 1f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(152.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .graphicsLayer { alpha = 1f - coverAlpha }
                            .background(shimmerBrush)
                    )
                }
            }

            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                Text(
                    text = manhwa.judul,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.graphicsLayer { alpha = titleBadgeAlpha }
                )
                if (titleBadgeAlpha < 1f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.78f)
                            .height(16.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .graphicsLayer { alpha = 1f - titleBadgeAlpha }
                            .background(shimmerBrush)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(contentAlignment = Alignment.CenterStart) {
                    Box(
                        modifier = Modifier
                            .graphicsLayer { alpha = titleBadgeAlpha }
                            .clip(RoundedCornerShape(10.dp))
                            .background(GlassAccentFill)
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = badgeLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = AccentPinkSoft,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    if (titleBadgeAlpha < 1f) {
                        Box(
                            modifier = Modifier
                                .width(64.dp)
                                .height(20.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .graphicsLayer { alpha = 1f - titleBadgeAlpha }
                                .background(shimmerBrush)
                        )
                    }
                }

                Box(contentAlignment = Alignment.CenterEnd) {
                    Text(
                        text = "Ch. ${manhwa.chapterTerbaru}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextSecondary,
                        modifier = Modifier.graphicsLayer { alpha = bottomAlpha }
                    )
                    if (bottomAlpha < 1f) {
                        Box(
                            modifier = Modifier
                                .width(38.dp)
                                .height(14.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .graphicsLayer { alpha = 1f - bottomAlpha }
                                .background(shimmerBrush)
                        )
                    }
                }
            }

            Box(contentAlignment = Alignment.CenterStart) {
                FigmaStatusChip(
                    status = manhwa.statusTerbit,
                    modifier = Modifier.graphicsLayer { alpha = bottomAlpha }
                )
                if (bottomAlpha < 1f) {
                    Box(
                        modifier = Modifier
                            .width(76.dp)
                            .height(23.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .graphicsLayer { alpha = 1f - bottomAlpha }
                            .background(shimmerBrush)
                    )
                }
            }
        }
    }
}

@Composable
private fun LiveSuggestionDropdown(
    visible: Boolean,
    query: String,
    suggestions: List<Manhwa>,
    isLoading: Boolean,
    shimmerBrush: Brush,
    onSelect: (Manhwa) -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(20.dp)
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(160)) + slideInVertically(tween(180)) { -it / 6 },
        exit = fadeOut(tween(140)),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(16.dp, shape)
                .clip(shape)
                .background(GlassBarSurface)
                .border(1.dp, GlassStroke, shape)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .height(1.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                Color.White.copy(alpha = 0.28f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
            ) {
                when {
                    isLoading -> {
                        val widths = listOf(0.70f, 0.56f, 0.82f, 0.64f)
                        widths.forEach { widthFraction ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(shimmerBrush)
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(widthFraction)
                                        .height(14.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(shimmerBrush)
                                )
                            }
                        }
                    }

                    suggestions.isEmpty() -> {
                        Text(
                            text = "Manhwa tidak ditemukan",
                            fontSize = 13.sp,
                            color = TextSecondary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                        )
                    }

                    else -> {
                        suggestions.forEach { manhwa ->
                            SuggestionRow(
                                title = manhwa.judul,
                                query = query,
                                onClick = { onSelect(manhwa) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SuggestionRow(
    title: String,
    query: String,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val rowBg = if (isPressed) AccentPink.copy(alpha = 0.22f) else Color.Transparent

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(rowBg)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 16.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_fw_search),
            contentDescription = null,
            tint = if (isPressed) AccentPink else TextSecondary,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = buildHighlightedTitle(title = title, query = query),
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
    }
}

private fun buildHighlightedTitle(title: String, query: String): AnnotatedString {
    if (query.isBlank()) {
        return AnnotatedString(title, SpanStyle(color = TextSecondary, fontWeight = FontWeight.Normal))
    }
    return buildAnnotatedString {
        var currentIndex = 0
        while (currentIndex < title.length) {
            val matchIndex = title.indexOf(query, startIndex = currentIndex, ignoreCase = true)
            if (matchIndex == -1) {
                pushStyle(SpanStyle(color = TextSecondary, fontWeight = FontWeight.Normal))
                append(title.substring(currentIndex))
                pop()
                break
            }
            if (matchIndex > currentIndex) {
                pushStyle(SpanStyle(color = TextSecondary, fontWeight = FontWeight.Normal))
                append(title.substring(currentIndex, matchIndex))
                pop()
            }
            val matchEnd = matchIndex + query.length
            pushStyle(SpanStyle(color = TextPrimary, fontWeight = FontWeight.Bold))
            append(title.substring(matchIndex, matchEnd))
            pop()
            currentIndex = matchEnd
        }
    }
}
