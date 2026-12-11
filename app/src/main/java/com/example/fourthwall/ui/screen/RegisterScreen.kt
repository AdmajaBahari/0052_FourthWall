package com.example.fourthwall.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fourthwall.ui.component.BrandHeader
import com.example.fourthwall.ui.component.CardTitle
import com.example.fourthwall.ui.component.GlassCard
import com.example.fourthwall.ui.component.GlassTextField
import com.example.fourthwall.ui.component.PrimaryButton
import com.example.fourthwall.ui.theme.FourthWallTheme
import com.example.fourthwall.ui.theme.TextSecondary
import com.example.fourthwall.viewmodel.AuthUiState
import com.example.fourthwall.viewmodel.AuthViewModel

@Composable
fun RegisterScreen(
    onBackToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.registerResponse) {
        if (uiState.registerResponse != null) {
            viewModel.resetState()
            onBackToLogin()
        }
    }

    RegisterContent(
        uiState = uiState,
        onRegisterClick = viewModel::register,
        onBackToLogin = onBackToLogin,
        onInputChanged = viewModel::clearError,
        modifier = modifier
    )
}

@Composable
fun RegisterContent(
    uiState: AuthUiState,
    onRegisterClick: (nama: String, email: String, password: String, konfirmasi: String) -> Unit,
    onBackToLogin: () -> Unit,
    onInputChanged: () -> Unit,
    modifier: Modifier = Modifier
) {
    var nama by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var konfirmasi by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        BrandHeader()

        GlassCard {
            CardTitle("Daftar Akun", "Buat akun baru untuk mulai melacak manhwa")
            GlassTextField(
                label = "Nama Pengguna",
                value = nama,
                onValueChange = {
                    nama = it
                    onInputChanged()
                },
                placeholder = "admaja_bahari",
                errorText = uiState.namaError,
                enabled = !uiState.isLoading
            )
            GlassTextField(
                label = "Email",
                value = email,
                onValueChange = {
                    email = it
                    onInputChanged()
                },
                placeholder = "admaja@contoh.com",
                errorText = uiState.emailError,
                enabled = !uiState.isLoading,
                keyboardType = KeyboardType.Email
            )
            GlassTextField(
                label = "Password",
                value = password,
                onValueChange = {
                    password = it
                    onInputChanged()
                },
                placeholder = "Minimal 8 karakter",
                errorText = uiState.passwordError,
                enabled = !uiState.isLoading,
                keyboardType = KeyboardType.Password,
                isPassword = true
            )
            GlassTextField(
                label = "Konfirmasi Password",
                value = konfirmasi,
                onValueChange = {
                    konfirmasi = it
                    onInputChanged()
                },
                placeholder = "Ulangi password",
                errorText = uiState.konfirmasiError,
                enabled = !uiState.isLoading,
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
                isPassword = true
            )
            uiState.errorMessage?.let {
                Text(text = it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
            }
            PrimaryButton(text = "Daftar", isLoading = uiState.isLoading) {
                onRegisterClick(nama.trim(), email.trim(), password, konfirmasi)
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "Sudah punya akun?", color = TextSecondary, fontSize = 13.sp)
            TextButton(onClick = onBackToLogin, enabled = !uiState.isLoading) {
                Text("Masuk di sini")
            }
        }
    }
}

@Preview
@Composable
private fun RegisterContentPreview() {
    FourthWallTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            RegisterContent(
                uiState = AuthUiState(),
                onRegisterClick = { _, _, _, _ -> },
                onBackToLogin = {},
                onInputChanged = {}
            )
        }
    }
}