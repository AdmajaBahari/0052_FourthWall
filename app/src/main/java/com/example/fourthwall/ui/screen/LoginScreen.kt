package com.example.fourthwall.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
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
fun LoginScreen(
    onLoginSuccess: (role: String) -> Unit,
    onNavigateToRegister: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.loginResponse) {
        uiState.loginResponse?.let { onLoginSuccess(it.user.role) }
    }

    LoginContent(
        uiState = uiState,
        onLoginClick = viewModel::login,
        onRegisterClick = onNavigateToRegister,
        onInputChanged = viewModel::clearError,
        modifier = modifier
    )
}

@Composable
fun LoginContent(
    uiState: AuthUiState,
    onLoginClick: (email: String, password: String) -> Unit,
    onRegisterClick: () -> Unit,
    onInputChanged: () -> Unit,
    modifier: Modifier = Modifier
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        BrandHeader()

        GlassCard {
            CardTitle("Masuk Akun", "Masuk untuk mengakses progres & catatanmu")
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
                placeholder = "Masukkan password",
                errorText = uiState.passwordError,
                enabled = !uiState.isLoading,
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done,
                isPassword = true
            )
            uiState.errorMessage?.let {
                Text(text = it, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
            }
            PrimaryButton(text = "Masuk", isLoading = uiState.isLoading) {
                onLoginClick(email.trim(), password)
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = "Belum punya akun?", color = TextSecondary, fontSize = 13.sp)
            TextButton(onClick = onRegisterClick, enabled = !uiState.isLoading) {
                Text("Daftar sekarang")
            }
        }
    }
}

@Preview
@Composable
private fun LoginContentPreview() {
    FourthWallTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            LoginContent(
                uiState = AuthUiState(),
                onLoginClick = { _, _ -> },
                onRegisterClick = {},
                onInputChanged = {}
            )
        }
    }
}