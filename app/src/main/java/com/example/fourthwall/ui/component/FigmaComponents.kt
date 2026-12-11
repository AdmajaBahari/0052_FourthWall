package com.example.fourthwall.ui.component

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fourthwall.R
import com.example.fourthwall.data.model.Manhwa
import com.example.fourthwall.ui.theme.AccentPink
import com.example.fourthwall.ui.theme.AccentPinkSoft
import com.example.fourthwall.ui.theme.GlassAccentFill
import com.example.fourthwall.ui.theme.GlassBarSurface
import com.example.fourthwall.ui.theme.GlassFill
import com.example.fourthwall.ui.theme.GlassFillStrong
import com.example.fourthwall.ui.theme.GlassStroke
import com.example.fourthwall.ui.theme.ManropeFontFamily
import com.example.fourthwall.ui.theme.OnAccent
import com.example.fourthwall.ui.theme.StatusCompleted
import com.example.fourthwall.ui.theme.StatusCompletedBg
import com.example.fourthwall.ui.theme.StatusDropped
import com.example.fourthwall.ui.theme.StatusOnHold
import com.example.fourthwall.ui.theme.StatusOnHoldBg
import com.example.fourthwall.ui.theme.StatusReading
import com.example.fourthwall.ui.theme.StatusReadingBg
import com.example.fourthwall.ui.theme.StatusDroppedBg
import com.example.fourthwall.ui.theme.SurfaceDark
import com.example.fourthwall.ui.theme.TextPrimary
import com.example.fourthwall.ui.theme.TextSecondary
import com.example.fourthwall.ui.theme.TopGlowBrush
import kotlinx.coroutines.delay

enum class MainTab(val label: String, val iconRes: Int) {
    HOME("Home", R.drawable.ic_fw_home),
    EXPLORE("Explore", R.drawable.ic_fw_compass),
    LIBRARY("Library", R.drawable.ic_fw_folder),
    SETTINGS("Settings", R.drawable.ic_fw_sliders)
}

@Stable
class NavbarCollapseState {
    var collapsed by mutableStateOf(false)
        private set

    val nestedScrollConnection = object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            if (available.y < -8f) {
                collapsed = true
            } else if (available.y > 8f) {
                collapsed = false
            }
            return Offset.Zero
        }
    }

    fun expand() {
        collapsed = false
    }
}

@Composable
fun rememberNavbarCollapseState(): NavbarCollapseState = remember { NavbarCollapseState() }

@Composable
fun FloatingNavbar(
    userName: String,
    userRole: String,
    onSearchClick: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenGenre: (() -> Unit)? = null,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    collapsed: Boolean = false,
    onExpand: () -> Unit = {}
) {
    var menuExpanded by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var showLogoutConfirm by remember { mutableStateOf(false) }
    val pillShape = RoundedCornerShape(30.dp)

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        val targetWidth by animateDpAsState(
            targetValue = if (collapsed) 56.dp else maxWidth,
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
            label = "navbarWidth"
        )

        Box(
            modifier = Modifier
                .width(targetWidth)
                .height(54.dp)
                .shadow(16.dp, pillShape)
                .clip(pillShape)
                .background(GlassBarSurface)
                .border(1.dp, GlassStroke, pillShape)
                .then(if (collapsed) Modifier.clickable(onClick = onExpand) else Modifier),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(horizontal = if (collapsed) 14.dp else 24.dp)
                    .height(1.dp)
                    .background(TopGlowBrush)
            )
            AnimatedContent(
                targetState = collapsed,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "navbarContent",
                modifier = Modifier.padding(
                    start = if (collapsed) 0.dp else 12.dp,
                    end = if (collapsed) 0.dp else 10.dp
                )
            ) { isCollapsed ->
                if (isCollapsed) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.logo_icon_fourthwall),
                            contentDescription = "FourthWall",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Image(
                            painter = painterResource(R.drawable.logo_navbar_fourthwall),
                            contentDescription = "FourthWall",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .width(133.dp)
                                .height(34.dp)
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(GlassFill)
                                    .border(1.dp, GlassStroke, CircleShape)
                                    .clickable(onClick = onSearchClick),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_fw_search),
                                    contentDescription = "Cari",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Box {
                                Image(
                                    painter = painterResource(
                                        if (userRole == "admin") {
                                            R.drawable.avatar_admin
                                        } else {
                                            R.drawable.avatar_profile
                                        }
                                    ),
                                    contentDescription = "Profil",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .clickable { menuExpanded = true }
                                )

                                val popoverShape = RoundedCornerShape(22.dp)
                                DropdownMenu(
                                    expanded = menuExpanded,
                                    onDismissRequest = { menuExpanded = false },
                                    offset = DpOffset(0.dp, 8.dp),
                                    shape = popoverShape,
                                    containerColor = SurfaceDark,
                                    modifier = Modifier
                                        .width(220.dp)
                                        .border(1.dp, GlassStroke, popoverShape)
                                ) {
                                    PopoverMenuItem(
                                        iconRes = R.drawable.ic_fw_user,
                                        label = "Profil",
                                        tint = TextPrimary,
                                        onClick = {
                                            menuExpanded = false
                                            showProfileDialog = true
                                        }
                                    )
                                    PopoverMenuItem(
                                        iconRes = R.drawable.ic_fw_sliders,
                                        label = "Pengaturan",
                                        tint = TextPrimary,
                                        onClick = {
                                            menuExpanded = false
                                            onOpenSettings()
                                        }
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                            .height(1.dp)
                                            .background(GlassStroke)
                                    )
                                    PopoverMenuItem(
                                        iconRes = R.drawable.ic_fw_logout,
                                        label = "Keluar",
                                        tint = StatusDropped,
                                        onClick = {
                                            menuExpanded = false
                                            showLogoutConfirm = true
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showProfileDialog) {
        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            containerColor = SurfaceDark,
            title = { Text("Profil Pengguna", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Nama: $userName", color = TextPrimary)
                    Text(
                        text = "Role: ${if (userRole == "admin") "Admin" else "User"}",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showProfileDialog = false }) {
                    Text("Tutup", color = AccentPink)
                }
            }
        )
    }

    if (showLogoutConfirm) {
        LogoutConfirmDialog(
            onConfirm = {
                showLogoutConfirm = false
                onLogout()
            },
            onDismiss = { showLogoutConfirm = false }
        )
    }
}

@Composable
fun LogoutConfirmDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = { Text("Keluar Akun", fontWeight = FontWeight.Bold) },
        text = { Text("Yakin ingin keluar?") },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Keluar", color = StatusDropped, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = TextSecondary)
            }
        }
    )
}

@Composable
fun FloatingNoticePopup(
    message: String?,
    isError: Boolean = false,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(message) {
        if (!message.isNullOrBlank()) {
            delay(3000)
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = !message.isNullOrBlank(),
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        val shape = RoundedCornerShape(18.dp)
        val borderColor = if (isError) StatusDropped else AccentPink
        val bgColor = SurfaceDark
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(16.dp, shape)
                .clip(shape)
                .background(bgColor)
                .border(1.dp, borderColor.copy(alpha = 0.7f), shape)
                .clickable(onClick = onDismiss)
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .height(1.dp)
                    .background(TopGlowBrush)
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = message.orEmpty(),
                    color = if (isError) StatusDropped else TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Tutup",
                    color = borderColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 12.dp)
                )
            }
        }
    }
}

@Composable
private fun PopoverMenuItem(
    iconRes: Int,
    label: String,
    tint: androidx.compose.ui.graphics.Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
        Text(
            text = label,
            color = tint,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun GlassBottomBar(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    tabs: List<MainTab> = MainTab.entries,
    modifier: Modifier = Modifier
) {
    val barShape = RoundedCornerShape(36.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp)
            .shadow(20.dp, barShape)
            .clip(barShape)
            .background(GlassBarSurface)
            .border(1.dp, GlassStroke, barShape)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 28.dp)
                .height(1.dp)
                .background(TopGlowBrush)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(72.dp)
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            tabs.forEach { tab ->
                val selected = tab == selectedTab
                if (selected) {
                    Row(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .background(AccentPink)
                            .clickable { onSelectTab(tab) }
                            .padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            painter = painterResource(tab.iconRes),
                            contentDescription = tab.label,
                            tint = OnAccent,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = tab.label,
                            color = OnAccent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .clickable { onSelectTab(tab) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(tab.iconRes),
                            contentDescription = tab.label,
                            tint = TextSecondary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FigmaFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    Box(
        modifier = modifier
            .height(32.dp)
            .clip(shape)
            .then(
                if (selected) {
                    Modifier.background(AccentPink)
                } else {
                    Modifier
                        .background(GlassFill)
                        .border(1.dp, GlassStroke, shape)
                }
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) OnAccent else TextSecondary
        )
    }
}

@Composable
fun FigmaStatusChip(status: String, modifier: Modifier = Modifier) {
    val (bg, fg) = when (status) {
        "Reading" -> StatusReadingBg to StatusReading
        "Completed", "Ongoing" -> StatusCompletedBg to StatusCompleted
        "On Hold" -> StatusOnHoldBg to StatusOnHold
        "Dropped" -> StatusDroppedBg to StatusDropped
        "Tamat" -> GlassFillStrong to TextSecondary
        else -> StatusReadingBg to StatusReading
    }
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(fg)
        )
        Text(
            text = status,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun FigmaSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
    onFocusChange: ((Boolean) -> Unit)? = null
) {
    val shape = RoundedCornerShape(23.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(shape)
            .background(GlassFill)
            .border(1.dp, GlassStroke, shape)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_fw_search),
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(18.dp)
        )
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    fontSize = 13.sp,
                    color = TextSecondary
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = true,
                cursorBrush = SolidColor(AccentPink),
                textStyle = TextStyle(
                    fontFamily = ManropeFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp,
                    color = TextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier
                    )
                    .then(
                        if (onFocusChange != null) {
                            Modifier.onFocusChanged { onFocusChange(it.isFocused) }
                        } else {
                            Modifier
                        }
                    )
            )
        }
    }
}

@Composable
fun GlassGlowBox(
    modifier: Modifier = Modifier,
    cornerRadius: Int = 22,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(GlassFill)
            .border(1.dp, GlassStroke, shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .height(1.dp)
                .background(TopGlowBrush)
        )
        content()
    }
}

@Composable
fun FigmaManhwaCard(
    manhwa: Manhwa,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeLabel: String = manhwa.genre
) {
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
            CoverImage(
                coverPath = manhwa.coverPath,
                seed = manhwa.id,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
            )
            Text(
                text = manhwa.judul,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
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
                Text(
                    text = "Ch. ${manhwa.chapterTerbaru}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextSecondary
                )
            }
            FigmaStatusChip(status = manhwa.statusTerbit)
        }
    }
}
