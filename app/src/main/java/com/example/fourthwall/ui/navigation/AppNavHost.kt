package com.example.fourthwall.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.fourthwall.ui.screen.CatatanScreen
import com.example.fourthwall.ui.screen.GenreScreen
import com.example.fourthwall.ui.screen.HomeScreen
import com.example.fourthwall.ui.screen.LoginScreen
import com.example.fourthwall.ui.screen.ManhwaDetailScreen
import com.example.fourthwall.ui.screen.ManhwaScreen
import com.example.fourthwall.ui.screen.ProgresDetailScreen
import com.example.fourthwall.ui.screen.ProgresScreen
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
                    onOpenManhwa = { navController.navigate(Routes.MANHWA) },
                    onOpenGenre = { navController.navigate(Routes.GENRE) },
                    onOpenProgres = { status ->
                        navController.navigate(Routes.progres(status)) { launchSingleTop = true }
                    },
                    onOpenProgresDetail = { manhwaId ->
                        navController.navigate(Routes.progresDetail(manhwaId)) {
                            launchSingleTop = true
                        }
                    },
                    onOpenCatatan = {
                        navController.navigate(Routes.CATATAN) { launchSingleTop = true }
                    },
                    onLogout = sessionViewModel::logout
                )
            }
        }
        composable(Routes.GENRE) {
            val user = session as? SessionState.LoggedIn
            if (user != null) {
                GenreScreen(
                    isAdmin = user.role == "admin",
                    onBack = dropUnlessResumed { navController.popBackStack() }
                )
            }
        }
        composable(Routes.MANHWA) {
            val user = session as? SessionState.LoggedIn
            if (user != null) {
                ManhwaScreen(
                    isAdmin = user.role == "admin",
                    onBack = dropUnlessResumed { navController.popBackStack() },
                    onOpenDetail = { id ->
                        navController.navigate(Routes.manhwaDetail(id)) { launchSingleTop = true }
                    }
                )
            }
        }
        composable(
            route = Routes.MANHWA_DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entry ->
            val user = session as? SessionState.LoggedIn
            if (user != null) {
                ManhwaDetailScreen(
                    manhwaId = entry.arguments?.getInt("id") ?: 0,
                    isAdmin = user.role == "admin",
                    onBack = dropUnlessResumed { navController.popBackStack() },
                    onOpenProgres = { manhwaId ->
                        navController.navigate(Routes.progresDetail(manhwaId)) {
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
        composable(
            route = Routes.PROGRES,
            arguments = listOf(
                navArgument("status") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) {
            ProgresScreen(
                onBack = dropUnlessResumed { navController.popBackStack() },
                onOpenDetail = { manhwaId ->
                    navController.navigate(Routes.progresDetail(manhwaId)) {
                        launchSingleTop = true
                    }
                }
            )
        }
        composable(
            route = Routes.PROGRES_DETAIL,
            arguments = listOf(navArgument("manhwaId") { type = NavType.IntType })
        ) { entry ->
            ProgresDetailScreen(
                manhwaId = entry.arguments?.getInt("manhwaId") ?: 0,
                onBack = dropUnlessResumed { navController.popBackStack() }
            )
        }
        composable(Routes.CATATAN) {
            CatatanScreen(
                onBack = dropUnlessResumed { navController.popBackStack() }
            )
        }
    }

    LaunchedEffect(session) {
        val current = navController.currentDestination?.route
        val onEntryPage = current == Routes.SPLASH ||
                current == Routes.LOGIN ||
                current == Routes.REGISTER
        val target = when (session) {
            // Jangan tarik pengguna ke Home kalau sedang di halaman lain.
            is SessionState.LoggedIn -> if (onEntryPage) Routes.HOME else null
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