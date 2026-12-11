package com.example.fourthwall.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fourthwall.data.model.PROGRES_STATUS
import com.example.fourthwall.data.model.Progres
import com.example.fourthwall.ui.component.CoverImage
import com.example.fourthwall.ui.component.FigmaFilterChip
import com.example.fourthwall.ui.component.FigmaSearchField
import com.example.fourthwall.ui.component.FigmaStatusChip
import com.example.fourthwall.ui.component.FloatingNavbar
import com.example.fourthwall.ui.component.GlassGlowBox
import com.example.fourthwall.ui.component.rememberNavbarCollapseState
import com.example.fourthwall.ui.theme.AccentPink
import com.example.fourthwall.ui.theme.GlassStroke
import com.example.fourthwall.ui.theme.OnAccent
import com.example.fourthwall.ui.theme.TextPrimary
import com.example.fourthwall.ui.theme.TextSecondary
import com.example.fourthwall.viewmodel.CatatanViewModel
import com.example.fourthwall.viewmodel.KoleksiViewModel
import com.example.fourthwall.viewmodel.ProgresViewModel

private val LIBRARY_TABS = listOf("Progres", "Catatan", "Koleksi")

@Composable
fun LibraryScreen(
    nama: String,
    role: String,
    initialTab: Int = 0,
    initialStatus: String? = null,
    onOpenProgresDetail: (Int) -> Unit,
    onOpenKoleksiDetail: (Int) -> Unit = {},
    onOpenExplore: () -> Unit,
    onOpenExploreSearch: () -> Unit = onOpenExplore,
    onOpenGenre: () -> Unit = {},
    onOpenSettings: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (role == "admin") {
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(start = 20.dp, end = 20.dp, top = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            FloatingNavbar(
                userName = nama,
                userRole = role,
                onSearchClick = onOpenExploreSearch,
                onOpenSettings = onOpenSettings,
                onOpenGenre = onOpenGenre,
                onLogout = onLogout
            )
            GlassGlowBox(cornerRadius = 24, modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Kelola Kategori & Katalog",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                    Text(
                        text = "Progres baca, catatan pribadi, dan koleksi hanya dimiliki oleh akun User. Sebagai Admin, kamu dapat mengelola Genre dan Manhwa.",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .clip(RoundedCornerShape(23.dp))
                            .background(AccentPink)
                            .clickable(onClick = onOpenGenre),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Buka Kelola Genre",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = OnAccent
                        )
                    }
                }
            }
        }
        return
    }

    val progresViewModel: ProgresViewModel = viewModel()
    val catatanViewModel: CatatanViewModel = viewModel()
    val koleksiViewModel: KoleksiViewModel = viewModel()
    var selectedTab by rememberSaveable(initialTab) { mutableIntStateOf(initialTab) }
    var showSearch by rememberSaveable { mutableStateOf(false) }

    val progresState by progresViewModel.uiState.collectAsStateWithLifecycle()
    val catatanState by catatanViewModel.uiState.collectAsStateWithLifecycle()
    val koleksiState by koleksiViewModel.uiState.collectAsStateWithLifecycle()
    val navbarState = rememberNavbarCollapseState()

    LaunchedEffect(initialStatus) {
        if (initialTab == 0 && initialStatus != null) {
            progresViewModel.onStatusFilter(initialStatus)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(navbarState.nestedScrollConnection)
            .padding(start = 20.dp, end = 20.dp, top = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        FloatingNavbar(
            userName = nama,
            userRole = role,
            collapsed = navbarState.collapsed,
            onExpand = navbarState::expand,
            onSearchClick = {
                val next = !showSearch
                showSearch = next
                if (!next) {
                    if (progresState.query.isNotEmpty()) progresViewModel.onQueryChange("")
                    if (catatanState.query.isNotEmpty()) catatanViewModel.onQueryChange("")
                    if (koleksiState.query.isNotEmpty()) koleksiViewModel.onQueryChange("")
                }
            },
            onOpenSettings = onOpenSettings,
            onOpenGenre = onOpenGenre,
            onLogout = onLogout
        )

        AnimatedVisibility(visible = showSearch) {
            when (selectedTab) {
                0 -> FigmaSearchField(
                    value = progresState.query,
                    onValueChange = progresViewModel::onQueryChange,
                    placeholder = "Cari judul progres manhwa..."
                )

                1 -> FigmaSearchField(
                    value = catatanState.query,
                    onValueChange = catatanViewModel::onQueryChange,
                    placeholder = "Cari judul atau isi catatan..."
                )

                else -> FigmaSearchField(
                    value = koleksiState.query,
                    onValueChange = koleksiViewModel::onQueryChange,
                    placeholder = "Cari nama koleksi..."
                )
            }
        }

        // Baris 3 tab pill: Progres | Catatan | Koleksi sesuai desain Figma.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            LIBRARY_TABS.forEachIndexed { index, title ->
                val active = selectedTab == index
                val shape = RoundedCornerShape(20.dp)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.dp)
                        .clip(shape)
                        .then(
                            if (active) {
                                Modifier.background(AccentPink)
                            } else {
                                Modifier
                                    .background(Color(0x14FFFFFF))
                                    .border(1.dp, GlassStroke, shape)
                            }
                        )
                        .clickable { selectedTab = index },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (active) Color(0xFF14080E) else Color(0xFFC9C3CE)
                    )
                }
            }
        }

        when (selectedTab) {
            0 -> ProgresTabContent(
                viewModel = progresViewModel,
                onOpenDetail = onOpenProgresDetail,
                onAddFromCatalog = onOpenExplore,
                modifier = Modifier.weight(1f)
            )

            1 -> CatatanTabContent(
                viewModel = catatanViewModel,
                modifier = Modifier.weight(1f)
            )

            else -> KoleksiTabContent(
                onOpenDetail = onOpenKoleksiDetail,
                viewModel = koleksiViewModel,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun ProgresTabContent(
    viewModel: ProgresViewModel,
    onOpenDetail: (Int) -> Unit,
    onAddFromCatalog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { viewModel.load() }

    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                item {
                    FigmaFilterChip(
                        label = "Semua",
                        selected = state.status == null,
                        onClick = { viewModel.onStatusFilter(null) }
                    )
                }
                items(PROGRES_STATUS) { status ->
                    FigmaFilterChip(
                        label = status,
                        selected = state.status == status,
                        onClick = { viewModel.onStatusFilter(status) }
                    )
                }
            }

            val loadError = state.error
            when {
                loadError != null -> Column {
                    Text(text = loadError, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                    TextButton(onClick = { viewModel.load() }) { Text("Coba lagi") }
                }

                state.isLoading -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = AccentPink)
                }

                state.items.isEmpty() -> Text(
                    text = if (state.query.isBlank() && state.status == null) {
                        "Belum ada progres baca. Tekan tombol + untuk memilih manhwa dari katalog."
                    } else {
                        "Progres tidak ditemukan."
                    },
                    color = TextSecondary,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 8.dp)
                )

                else -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 176.dp)
                ) {
                    items(state.items, key = { it.id }) { progres ->
                        ProgresFigmaCard(
                            progres = progres,
                            onClick = { onOpenDetail(progres.manhwaId) }
                        )
                    }
                }
            }
        }

        // Tombol Tambah (+) bulat melayang di atas Bottom Bar sesuai desain Figma.
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 96.dp)
                .size(56.dp)
                .shadow(12.dp, CircleShape)
                .clip(CircleShape)
                .background(AccentPink)
                .clickable(onClick = onAddFromCatalog),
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
}

@Composable
private fun ProgresFigmaCard(progres: Progres, onClick: () -> Unit) {
    GlassGlowBox(
        cornerRadius = 24,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            CoverImage(
                coverPath = progres.coverPath,
                seed = progres.manhwaId,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .width(72.dp)
                    .height(96.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = progres.judul,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Chapter ${progres.chapterTerakhir}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextSecondary
                )
                FigmaStatusChip(status = progres.status)
            }
        }
    }
}

@Composable
private fun KoleksiPlaceholderTab(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize()) {
        GlassGlowBox(
            cornerRadius = 24,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Koleksi Manhwa",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Text(
                    text = "Fitur pengelompokan koleksi pribadi akan tersedia pada tahap berikutnya.",
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }
        }
    }
}
