package com.example.fourthwall.ui.screen

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.input.nestedscroll.nestedScroll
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
import com.example.fourthwall.data.model.Manhwa
import com.example.fourthwall.data.model.Progres
import com.example.fourthwall.data.model.Ringkasan
import com.example.fourthwall.ui.component.CoverImage
import com.example.fourthwall.ui.component.FigmaFilterChip
import com.example.fourthwall.ui.component.FigmaManhwaCard
import com.example.fourthwall.ui.component.FigmaStatusChip
import com.example.fourthwall.ui.component.FloatingNavbar
import com.example.fourthwall.ui.component.GlassGlowBox
import com.example.fourthwall.ui.component.rememberNavbarCollapseState
import com.example.fourthwall.ui.component.smoothClickable
import kotlin.math.absoluteValue
import com.example.fourthwall.ui.theme.AccentPink
import com.example.fourthwall.ui.theme.DisplayFontFamily
import com.example.fourthwall.ui.theme.GlassAccentFill
import com.example.fourthwall.ui.theme.GlassFillStrong
import com.example.fourthwall.ui.theme.GlassStroke
import com.example.fourthwall.ui.theme.OnAccent
import com.example.fourthwall.ui.theme.StatusCompleted
import com.example.fourthwall.ui.theme.StatusDropped
import com.example.fourthwall.ui.theme.StatusOnHold
import com.example.fourthwall.ui.theme.StatusReading
import com.example.fourthwall.ui.theme.TextPrimary
import com.example.fourthwall.ui.theme.TextSecondary
import com.example.fourthwall.viewmodel.HomeViewModel

private const val FOLDER_CARD_SVG_PATH =
    "M24.6599 118.487C24.6599 83.6502 20.6616 63.7625 52.6478 63.7625H151.605C158.602 63.7625 169.597 62.5739 171.097 53.7512L175.095 33.165C179.5 22.5 184 18 200.084 16.5H355.518C392.502 16.5 396.5 27.2832 396.5 58.1626V180.675C396.5 199.903 383.965 215.5 368.512 215.5H52.6478C37.1945 215.5 24.6599 199.903 24.6599 180.675V118.487Z"

@Composable
fun HomeScreen(
    nama: String,
    role: String,
    onOpenExplore: (focusSearch: Boolean) -> Unit,
    onOpenGenre: () -> Unit,
    onOpenProgres: (String?) -> Unit,
    onOpenProgresDetail: (Int) -> Unit,
    onOpenCatatan: () -> Unit,
    onOpenManhwaDetail: (Int) -> Unit,
    onOpenSettings: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = viewModel()
) {
    val isAdmin = role == "admin"
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val navbarState = rememberNavbarCollapseState()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.load(isAdmin = isAdmin)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(navbarState.nestedScrollConnection)
            .padding(top = 12.dp)
    ) {
        FloatingNavbar(
            userName = nama,
            userRole = role,
            collapsed = navbarState.collapsed,
            onExpand = navbarState::expand,
            onSearchClick = { onOpenExplore(true) },
            onOpenSettings = onOpenSettings,
            onOpenGenre = onOpenGenre,
            onLogout = onLogout,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(top = 18.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

        state.error?.let { message ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 12.sp,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = { viewModel.load(isAdmin) }) {
                    Text("Coba lagi")
                }
            }
        }

        if (!isAdmin) {
            HeroReadingCarouselSection(
                reading = state.reading,
                isLoading = state.isLoading,
                onOpenExplore = { onOpenExplore(false) },
                onContinue = onOpenProgresDetail
            )

            ProgresFolderCard(
                ringkasan = state.ringkasan,
                onOpenAllProgres = { onOpenProgres(null) },
                onOpenReading = { onOpenProgres("Reading") },
                onOpenCompleted = { onOpenProgres("Completed") },
                onOpenCatatan = onOpenCatatan,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        } else {
            AdminOverviewCard(
                nama = nama,
                manhwaCount = state.katalog.size,
                genreCount = state.genres.size,
                onOpenExplore = { onOpenExplore(false) },
                onOpenGenre = onOpenGenre,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
        }

        ManhwaTerbaruSection(
            isAdmin = isAdmin,
            genres = state.genres.map { it.id to it.nama },
            selectedGenreId = state.selectedGenreId,
            // id terbesar = paling baru ditambahkan.
            manhwaList = state.katalog.sortedByDescending { it.id }.take(4),
            onSelectGenre = viewModel::onGenreFilter,
            onLihatSemua = { onOpenExplore(false) },
            onOpenGenre = onOpenGenre,
            onOpenDetail = onOpenManhwaDetail,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        }
    }
}

@Composable
private fun HeroReadingCarouselSection(
    reading: List<Progres>,
    isLoading: Boolean,
    onOpenExplore: () -> Unit,
    onContinue: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        when {
            isLoading && reading.isEmpty() -> Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = AccentPink)
            }

            reading.isEmpty() -> EmptyHeroCard(
                onExplore = onOpenExplore,
                modifier = Modifier.padding(horizontal = 20.dp)
            )

            else -> ReadingCarousel(reading = reading, onContinue = onContinue)
        }
    }
}

// Carousel berputar: setelah card terakhir kembali ke card pertama.
@Composable
private fun ReadingCarousel(
    reading: List<Progres>,
    onContinue: (Int) -> Unit
) {
    val total = reading.size

    // key(total): posisi dihitung ulang kalau jumlah card berubah.
    key(total) {
        // Halaman dibuat sangat banyak, lalu isinya diulang dengan sisa bagi (%).
        val pageCount = if (total > 1) Int.MAX_VALUE else 1
        val firstPage = if (total > 1) Int.MAX_VALUE / 2 - (Int.MAX_VALUE / 2) % total else 0
        val pagerState = rememberPagerState(initialPage = firstPage) { pageCount }

        HorizontalPager(
            state = pagerState,
            pageSize = PageSize.Fill,
            contentPadding = PaddingValues(horizontal = 32.dp),
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val progres = reading[page % total]
            HeroReadingCard(
                progres = progres,
                onContinue = { onContinue(progres.manhwaId) },
                modifier = Modifier.graphicsLayer {
                    val pageOffset = (
                        (pagerState.currentPage - page) + pagerState.currentPageOffsetFraction
                        ).absoluteValue.coerceIn(0f, 1f)
                    val scale = 1f - (0.045f * pageOffset)
                    scaleX = scale
                    scaleY = scale
                    alpha = 1f - (0.18f * pageOffset)
                }
            )
        }

        val dotCount = total.coerceAtMost(6)
        val activeDot = (pagerState.currentPage % total) % dotCount
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(dotCount) { index ->
                val isActive = index == activeDot
                val dotWidth by animateDpAsState(
                    targetValue = if (isActive) 18.dp else 6.dp,
                    animationSpec = spring(
                        dampingRatio = 0.8f,
                        stiffness = Spring.StiffnessMedium
                    ),
                    label = "pagerDotWidth"
                )
                val dotColor by animateColorAsState(
                    targetValue = if (isActive) AccentPink else GlassStroke,
                    animationSpec = tween(220),
                    label = "pagerDotColor"
                )
                Box(
                    modifier = Modifier
                        .height(6.dp)
                        .width(dotWidth)
                        .clip(RoundedCornerShape(3.dp))
                        .background(dotColor)
                )
            }
        }
    }
}

@Composable
private fun HeroReadingCard(
    progres: Progres,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(28.dp)
    val heroBrush = Brush.linearGradient(
        colors = listOf(Color(0xFF3A1E2E), Color(0xFF1F1826))
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(176.dp)
            .clip(cardShape)
            .background(heroBrush)
            .border(1.dp, GlassStroke, cardShape)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = progres.judul,
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                lineHeight = 24.sp,
                color = TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Chapter ${progres.chapterTerakhir}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextSecondary
                )
                FigmaStatusChip(status = progres.status)
            }

            Row(
                modifier = Modifier
                    .height(36.dp)
                    .smoothClickable(
                        shape = RoundedCornerShape(20.dp),
                        scaleDown = 0.94f,
                        onClick = onContinue
                    )
                    .background(AccentPink)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_fw_book),
                    contentDescription = null,
                    tint = OnAccent,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Lanjut Progres",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = OnAccent
                )
            }
        }

        CoverImage(
            coverPath = progres.coverPath,
            seed = progres.manhwaId,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .width(112.dp)
                .height(136.dp)
        )
    }
}

@Composable
private fun EmptyHeroCard(
    onExplore: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(28.dp)
    val heroBrush = Brush.linearGradient(
        colors = listOf(Color(0xFF3A1E2E), Color(0xFF1F1826))
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(176.dp)
            .clip(cardShape)
            .background(heroBrush)
            .border(1.dp, GlassStroke, cardShape)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Mulai Lacak Bacaanmu",
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = TextPrimary
            )
            Text(
                text = "Belum ada manhwa berstatus Reading. Pilih manhwa di katalog untuk mulai.",
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = TextSecondary
            )
            Row(
                modifier = Modifier
                    .height(36.dp)
                    .smoothClickable(
                        shape = RoundedCornerShape(20.dp),
                        scaleDown = 0.94f,
                        onClick = onExplore
                    )
                    .background(AccentPink)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_fw_book),
                    contentDescription = null,
                    tint = OnAccent,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Jelajahi Katalog",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = OnAccent
                )
            }
        }
        CoverImage(
            coverPath = null,
            seed = 0,
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier
                .width(100.dp)
                .height(132.dp)
        )
    }
}

@Composable
private fun ProgresFolderCard(
    ringkasan: Ringkasan?,
    onOpenAllProgres: () -> Unit,
    onOpenReading: () -> Unit,
    onOpenCompleted: () -> Unit,
    onOpenCatatan: () -> Unit,
    modifier: Modifier = Modifier
) {
    val parsedPath = remember { PathParser().parsePathString(FOLDER_CARD_SVG_PATH).toPath() }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(210.dp)
            .drawBehind {
                val transformed = androidx.compose.ui.graphics.Path().apply {
                    addPath(parsedPath)
                    transform(Matrix().apply { translate(-24.66f, -16.5f) })
                    transform(Matrix().apply { scale(size.width / 371.84f, size.height / 199.0f) })
                }
                val cardBrush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF17171A),
                        Color(0xFF1F1C26),
                        Color(0xFF3B295C)
                    ),
                    start = Offset(size.width * 0.2f, size.height * 0.15f),
                    end = Offset(size.width * 0.65f, size.height)
                )
                drawPath(path = transformed, brush = cardBrush)
                drawPath(
                    path = transformed,
                    color = Color.White.copy(alpha = 0.16f),
                    style = Stroke(width = 1.dp.toPx())
                )
            }
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Progres Baca",
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = TextPrimary,
                    modifier = Modifier.padding(start = 6.dp)
                )

                val detailShape = RoundedCornerShape(20.dp)
                Box(
                    modifier = Modifier
                        .width(126.dp)
                        .height(34.dp)
                        .smoothClickable(
                            shape = detailShape,
                            scaleDown = 0.95f,
                            onClick = onOpenAllProgres
                        )
                        .background(GlassFillStrong)
                        .border(1.dp, GlassStroke, detailShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Detail",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                SmallStatBox(
                    value = ringkasan?.reading,
                    label = "Reading",
                    valueColor = StatusReading,
                    onClick = onOpenReading,
                    modifier = Modifier.weight(1f)
                )
                SmallStatBox(
                    value = ringkasan?.completed,
                    label = "Completed",
                    valueColor = StatusCompleted,
                    onClick = onOpenCompleted,
                    modifier = Modifier.weight(1f)
                )
                SmallStatBox(
                    value = ringkasan?.catatan,
                    label = "Catatan",
                    valueColor = StatusOnHold,
                    onClick = onOpenCatatan,
                    modifier = Modifier.weight(1f)
                )
                // Kartu streak hanya menampilkan angka (REQ-PRG-6).
                val daysShape = RoundedCornerShape(16.dp)
                Column(
                    modifier = Modifier
                        .width(108.dp)
                        .height(118.dp)
                        .clip(daysShape)
                        .background(GlassFillStrong)
                        .border(1.dp, GlassStroke, daysShape)
                        .padding(vertical = 12.dp, horizontal = 6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = ringkasan?.streak?.toString() ?: "0",
                        fontFamily = DisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 24.sp,
                        color = StatusDropped
                    )
                    Text(
                        text = "Days",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun SmallStatBox(
    value: Int?,
    label: String,
    valueColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .height(76.dp)
            .smoothClickable(shape = shape, scaleDown = 0.95f, onClick = onClick)
            .background(GlassFillStrong)
            .border(1.dp, GlassStroke, shape)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = value?.toString() ?: "-",
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            color = valueColor
        )
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
            color = TextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun AdminOverviewCard(
    nama: String,
    manhwaCount: Int,
    genreCount: Int,
    onOpenExplore: () -> Unit,
    onOpenGenre: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassGlowBox(cornerRadius = 24, modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Panel Admin • $nama",
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = TextPrimary
            )
            Text(
                text = "$manhwaCount manhwa terdaftar dalam $genreCount genre.",
                fontSize = 13.sp,
                color = TextSecondary
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .smoothClickable(
                            shape = RoundedCornerShape(22.dp),
                            scaleDown = 0.95f,
                            onClick = onOpenExplore
                        )
                        .background(AccentPink),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Kelola Manhwa",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnAccent
                    )
                }
                val ghostShape = RoundedCornerShape(22.dp)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .smoothClickable(
                            shape = ghostShape,
                            scaleDown = 0.95f,
                            onClick = onOpenGenre
                        )
                        .background(GlassFillStrong)
                        .border(1.dp, GlassStroke, ghostShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Kelola Genre",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun ManhwaTerbaruSection(
    isAdmin: Boolean,
    genres: List<Pair<Int, String>>,
    selectedGenreId: Int?,
    manhwaList: List<Manhwa>,
    onSelectGenre: (Int?) -> Unit,
    onLihatSemua: () -> Unit,
    onOpenGenre: () -> Unit,
    onOpenDetail: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Manhwa Terbaru",
                fontFamily = DisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = TextPrimary
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (isAdmin) {
                    val pillShape = RoundedCornerShape(20.dp)
                    Box(
                        modifier = Modifier
                            .smoothClickable(
                                shape = pillShape,
                                scaleDown = 0.94f,
                                onClick = onOpenGenre
                            )
                            .background(GlassAccentFill)
                            .border(1.dp, GlassStroke, pillShape)
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = "Genre",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = AccentPink
                        )
                    }
                }
                val pillShape = RoundedCornerShape(20.dp)
                Box(
                    modifier = Modifier
                        .smoothClickable(
                            shape = pillShape,
                            scaleDown = 0.94f,
                            onClick = onLihatSemua
                        )
                        .background(GlassFillStrong)
                        .border(1.dp, GlassStroke, pillShape)
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = "Lihat semua",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }
            }
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                FigmaFilterChip(
                    label = "Semua",
                    selected = selectedGenreId == null,
                    onClick = { onSelectGenre(null) }
                )
            }
            items(genres, key = { it.first }) { (id, nama) ->
                FigmaFilterChip(
                    label = nama,
                    selected = selectedGenreId == id,
                    onClick = { onSelectGenre(id) }
                )
            }
        }

        if (manhwaList.isEmpty()) {
            Text(
                text = "Belum ada manhwa pada kategori ini.",
                fontSize = 13.sp,
                color = TextSecondary
            )
        } else {
            manhwaList.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    rowItems.forEach { manhwa ->
                        FigmaManhwaCard(
                            manhwa = manhwa,
                            badgeLabel = "Ch. ${manhwa.chapterTerbaru} baru",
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
