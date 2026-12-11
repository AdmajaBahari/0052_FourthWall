package com.example.fourthwall.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.fourthwall.ui.screen.HomeScreen
import com.example.fourthwall.ui.screen.LoginScreen
import com.example.fourthwall.ui.screen.RegisterScreen
import com.example.fourthwall.ui.screen.SplashScreen
import com.example.fourthwall.viewmodel.SessionState
import com.example.fourthwall.viewmodel.SessionViewModel

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    sessionViewModel: SessionViewModel = viewModel()
) {
    val session by sessionViewModel.state.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = Routes.SPLASH,
        modifier = modifier
    ) {
        composable(Routes.SPLASH) {
            SplashScreen(
                errorMessage = (session as? SessionState.Failed)?.message,
                onRetry = sessionViewModel::retry,
                onLogout = sessionViewModel::logout
            )
        }
        composable(Routes.LOGIN) {
            LoginScreen(
                // Perpindahan halaman diatur oleh status sesi di bawah.
                onLoginSuccess = {},
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) }
            )
        }
        composable(Routes.REGISTER) {
            RegisterScreen(
                onBackToLogin = { navController.popBackStack() }
            )
        }
        composable(Routes.HOME) {
            val user = session as? SessionState.LoggedIn
            if (user != null) {
                HomeScreen(
                    nama = user.nama,
                    role = user.role,
                    onLogout = sessionViewModel::logout
                )
            }
        }
    }

    LaunchedEffect(session) {
        val current = navController.currentDestination?.route
        val target = when (session) {
            is SessionState.LoggedIn -> Routes.HOME
            is SessionState.LoggedOut ->
                if (current == Routes.REGISTER) null else Routes.LOGIN
            is SessionState.Failed -> Routes.SPLASH
            is SessionState.Loading -> null
        }
        if (target != null && target != current) {
            navController.navigate(target) {
                popUpTo(navController.graph.id) { inclusive = true }
            }
        }
    }
}