package com.example.fourthwall.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fourthwall.ui.component.FloatingNavbar
import com.example.fourthwall.ui.component.FloatingNoticePopup
import com.example.fourthwall.ui.component.GlassGlowBox
import com.example.fourthwall.ui.component.GlassTextField
import com.example.fourthwall.ui.component.LogoutConfirmDialog
import com.example.fourthwall.ui.component.rememberNavbarCollapseState
import com.example.fourthwall.ui.component.smoothClickable
import com.example.fourthwall.ui.theme.AccentPink
import com.example.fourthwall.ui.theme.DisplayFontFamily
import com.example.fourthwall.ui.theme.OnAccent
import com.example.fourthwall.ui.theme.StatusDropped
import com.example.fourthwall.ui.theme.StatusDroppedBg
import com.example.fourthwall.ui.theme.TextPrimary
import com.example.fourthwall.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
    nama: String,
    role: String,
    onNamaUpdated: (String) -> Unit,
    onOpenExploreSearch: () -> Unit,
    onOpenGenre: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SettingsViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var displayName by rememberSaveable(nama) { mutableStateOf(nama) }
    var oldPassword by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showLogoutConfirm by remember { mutableStateOf(false) }
    val navbarState = rememberNavbarCollapseState()

    LaunchedEffect(state.clearPasswordTick) {
        if (state.clearPasswordTick > 0) {
            oldPassword = ""
            newPassword = ""
            confirmPassword = ""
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
                .padding(start = 20.dp, end = 20.dp, top = 12.dp)
        ) {
            FloatingNavbar(
                userName = nama,
                userRole = role,
                collapsed = navbarState.collapsed,
                onExpand = navbarState::expand,
                onSearchClick = onOpenExploreSearch,
                onOpenSettings = {},
                onOpenGenre = onOpenGenre,
                onLogout = onLogout
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(top = 16.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Pengaturan Akun",
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = TextPrimary
                )

        GlassGlowBox(cornerRadius = 22, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassTextField(
                    label = "Nama Pengguna",
                    value = displayName,
                    onValueChange = {
                        displayName = it
                        viewModel.clearMessages()
                    },
                    placeholder = "admaja_bahari",
                    errorText = state.namaError,
                    enabled = !state.isSavingName,
                    imeAction = ImeAction.Done
                )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .smoothClickable(
                                shape = RoundedCornerShape(24.dp),
                                enabled = !state.isSavingName,
                                scaleDown = 0.96f,
                                onClick = { viewModel.updateName(displayName, onNamaUpdated) }
                            )
                            .background(AccentPink),
                        contentAlignment = Alignment.Center
                    ) {
                    if (state.isSavingName) {
                        CircularProgressIndicator(
                            color = OnAccent,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text(
                            text = "Simpan Nama Pengguna",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = OnAccent
                        )
                    }
                }
            }
        }

        GlassGlowBox(cornerRadius = 22, modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Keamanan & Password",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )

                GlassTextField(
                    label = "Password Lama",
                    value = oldPassword,
                    onValueChange = {
                        oldPassword = it
                        viewModel.clearMessages()
                    },
                    placeholder = "••••••••",
                    errorText = state.passwordLamaError,
                    enabled = !state.isSavingPassword,
                    keyboardType = KeyboardType.Password,
                    isPassword = true
                )

                GlassTextField(
                    label = "Password Baru",
                    value = newPassword,
                    onValueChange = {
                        newPassword = it
                        viewModel.clearMessages()
                    },
                    placeholder = "Minimal 8 karakter",
                    errorText = state.passwordBaruError,
                    enabled = !state.isSavingPassword,
                    keyboardType = KeyboardType.Password,
                    isPassword = true
                )

                GlassTextField(
                    label = "Konfirmasi Password Baru",
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        viewModel.clearMessages()
                    },
                    placeholder = "Ulangi password baru",
                    errorText = state.konfirmasiError,
                    enabled = !state.isSavingPassword,
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                    isPassword = true
                )

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .smoothClickable(
                                shape = RoundedCornerShape(24.dp),
                                enabled = !state.isSavingPassword,
                                scaleDown = 0.96f,
                                onClick = {
                                    viewModel.updatePassword(
                                        oldPassword,
                                        newPassword,
                                        confirmPassword
                                    )
                                }
                            )
                            .background(AccentPink),
                        contentAlignment = Alignment.Center
                    ) {
                    if (state.isSavingPassword) {
                        CircularProgressIndicator(
                            color = OnAccent,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text(
                            text = "Perbarui Password",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = OnAccent
                        )
                    }
                }
            }
        }

                val dangerShape = RoundedCornerShape(24.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .smoothClickable(
                            shape = dangerShape,
                            scaleDown = 0.96f,
                            onClick = { showLogoutConfirm = true }
                        )
                        .background(StatusDroppedBg)
                        .border(1.dp, StatusDropped, dangerShape),
                    contentAlignment = Alignment.Center
                ) {
                Text(
                    text = "Keluar Akun",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = StatusDropped
                )
            }
            }
        }

        FloatingNoticePopup(
            message = state.error ?: state.notice,
            isError = state.error != null,
            onDismiss = viewModel::clearMessages,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(horizontal = 20.dp, vertical = 78.dp)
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
