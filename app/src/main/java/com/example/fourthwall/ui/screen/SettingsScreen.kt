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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fourthwall.ui.component.FloatingNavbar
import com.example.fourthwall.ui.component.GlassGlowBox
import com.example.fourthwall.ui.component.GlassTextField
import com.example.fourthwall.ui.theme.AccentPink
import com.example.fourthwall.ui.theme.DisplayFontFamily
import com.example.fourthwall.ui.theme.OnAccent
import com.example.fourthwall.ui.theme.StatusDropped
import com.example.fourthwall.ui.theme.StatusDroppedBg
import com.example.fourthwall.ui.theme.TextPrimary

@Composable
fun SettingsScreen(
    nama: String,
    role: String,
    onOpenExploreSearch: () -> Unit,
    onOpenGenre: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var displayName by rememberSaveable(nama) { mutableStateOf(nama) }
    var oldPassword by rememberSaveable { mutableStateOf("") }
    var newPassword by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var notice by rememberSaveable { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        FloatingNavbar(
            userName = nama,
            userRole = role,
            onSearchClick = onOpenExploreSearch,
            onOpenSettings = {},
            onOpenGenre = onOpenGenre,
            onLogout = onLogout
        )

        Text(
            text = "Pengaturan Akun",
            fontFamily = DisplayFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = TextPrimary
        )

        notice?.let {
            Text(text = it, fontSize = 12.sp, color = AccentPink)
        }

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
                        notice = null
                    },
                    placeholder = "admaja_bahari",
                    errorText = null,
                    enabled = true,
                    imeAction = ImeAction.Done
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(AccentPink)
                        .clickable {
                            notice = "Endpoint pembaruan profil akan diaktifkan pada tahap Pengaturan Akun."
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Simpan Nama Pengguna",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnAccent
                    )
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
                        notice = null
                    },
                    placeholder = "••••••••",
                    errorText = null,
                    enabled = true,
                    keyboardType = KeyboardType.Password,
                    isPassword = true
                )

                GlassTextField(
                    label = "Password Baru",
                    value = newPassword,
                    onValueChange = {
                        newPassword = it
                        notice = null
                    },
                    placeholder = "••••••••",
                    errorText = null,
                    enabled = true,
                    keyboardType = KeyboardType.Password,
                    isPassword = true
                )

                GlassTextField(
                    label = "Konfirmasi Password Baru",
                    value = confirmPassword,
                    onValueChange = {
                        confirmPassword = it
                        notice = null
                    },
                    placeholder = "••••••••",
                    errorText = null,
                    enabled = true,
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                    isPassword = true
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(AccentPink)
                        .clickable {
                            notice = "Endpoint ubah password akan diaktifkan pada tahap Pengaturan Akun."
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Perbarui Password",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnAccent
                    )
                }
            }
        }

        val dangerShape = RoundedCornerShape(24.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(dangerShape)
                .background(StatusDroppedBg)
                .border(1.dp, StatusDropped, dangerShape)
                .clickable(onClick = onLogout),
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
