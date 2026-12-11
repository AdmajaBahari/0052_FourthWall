package com.example.fourthwall.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.fourthwall.ui.component.FloatingNoticePopup
import com.example.fourthwall.ui.component.GlassBottomBar
import com.example.fourthwall.ui.component.MainTab
import com.example.fourthwall.ui.screen.GenreScreen
import com.example.fourthwall.ui.screen.HomeScreen
import com.example.fourthwall.ui.screen.KoleksiDetailScreen
import com.example.fourthwall.ui.screen.LibraryScreen
import com.example.fourthwall.ui.screen.LoginScreen
import com.example.fourthwall.ui.screen.ManhwaDetailScreen
import com.example.fourthwall.ui.screen.ManhwaScreen
import com.example.fourthwall.ui.screen.ProgresDetailScreen
import com.example.fourthwall.ui.screen.RegisterScreen
import com.example.fourthwall.ui.screen.SettingsScreen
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
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    var globalNotice by remember { mutableStateOf<String?>(null) }

    val activeBottomTab: MainTab? = when {
        currentRoute == Routes.HOME -> MainTab.HOME
        currentRoute?.startsWith("explore") == true -> MainTab.EXPLORE
        currentRoute?.startsWith("library") == true -> MainTab.LIBRARY
        currentRoute == Routes.SETTINGS -> MainTab.SETTINGS
        else -> null
    }
    var lastBottomTab by remember { mutableStateOf(MainTab.HOME) }
    if (activeBottomTab != null) {
        lastBottomTab = activeBottomTab
    }

    fun isMainTabRoute(route: String?): Boolean =
        route == Routes.HOME ||
            route?.startsWith("explore") == true ||
            route?.startsWith("library") == true ||
            route == Routes.SETTINGS

    fun navigateMainTab(targetRoute: String) {
        navController.navigate(targetRoute) {
            popUpTo(Routes.HOME) {
                saveState = false
            }
            launchSingleTop = true
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH,
            enterTransition = {
                val fromMain = isMainTabRoute(initialState.destination.route)
                val toMain = isMainTabRoute(targetState.destination.route)
                if (fromMain && toMain) {
                    fadeIn(tween(220, easing = FastOutSlowInEasing)) +
                        scaleIn(
                            initialScale = 0.985f,
                            animationSpec = tween(220, easing = FastOutSlowInEasing)
                        )
                } else {
                    slideInHorizontally(
                        initialOffsetX = { it / 6 },
                        animationSpec = tween(260, easing = FastOutSlowInEasing)
                    ) + fadeIn(tween(240, easing = FastOutSlowInEasing))
                }
            },
            exitTransition = {
                val fromMain = isMainTabRoute(initialState.destination.route)
                val toMain = isMainTabRoute(targetState.destination.route)
                if (fromMain && toMain) {
                    fadeOut(tween(160, easing = FastOutSlowInEasing))
                } else {
                    slideOutHorizontally(
                        targetOffsetX = { -it / 12 },
                        animationSpec = tween(220, easing = FastOutSlowInEasing)
                    ) + fadeOut(tween(190, easing = FastOutSlowInEasing))
                }
            },
            popEnterTransition = {
                slideInHorizontally(
                    initialOffsetX = { -it / 12 },
                    animationSpec = tween(240, easing = FastOutSlowInEasing)
                ) + fadeIn(tween(220, easing = FastOutSlowInEasing))
            },
            popExitTransition = {
                slideOutHorizontally(
                    targetOffsetX = { it / 6 },
                    animationSpec = tween(230, easing = FastOutSlowInEasing)
                ) + fadeOut(tween(200, easing = FastOutSlowInEasing))
            },
            modifier = Modifier.fillMaxSize()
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
                        onOpenExplore = { focusSearch ->
                            navigateMainTab(Routes.explore(focusSearch))
                        },
                        onOpenGenre = {
                            navController.navigate(Routes.GENRE) { launchSingleTop = true }
                        },
                        onOpenProgres = { status ->
                            navigateMainTab(Routes.library(tab = 0, status = status))
                        },
                        onOpenProgresDetail = { manhwaId ->
                            navController.navigate(Routes.progresDetail(manhwaId)) {
                                launchSingleTop = true
                            }
                        },
                        onOpenCatatan = {
                            navigateMainTab(Routes.library(tab = 1))
                        },
                        onOpenManhwaDetail = { id ->
                            navController.navigate(Routes.manhwaDetail(id)) {
                                launchSingleTop = true
                            }
                        },
                        onOpenSettings = {
                            navigateMainTab(Routes.SETTINGS)
                        },
                        onLogout = sessionViewModel::logout
                    )
                }
            }
            composable(
                route = Routes.EXPLORE,
                arguments = listOf(
                    navArgument("focusSearch") {
                        type = NavType.BoolType
                        defaultValue = false
                    }
                )
            ) { entry ->
                val user = session as? SessionState.LoggedIn
                if (user != null) {
                    ManhwaScreen(
                        nama = user.nama,
                        role = user.role,
                        focusSearchOnStart = entry.arguments?.getBoolean("focusSearch") ?: false,
                        onBackToHome = {
                            navController.navigate(Routes.HOME) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    inclusive = false
                                }
                                launchSingleTop = true
                            }
                        },
                        onOpenDetail = { id ->
                            navController.navigate(Routes.manhwaDetail(id)) {
                                launchSingleTop = true
                            }
                        },
                        onOpenGenre = {
                            navController.navigate(Routes.GENRE) { launchSingleTop = true }
                        },
                        onOpenSettings = { navigateMainTab(Routes.SETTINGS) },
                        onLogout = sessionViewModel::logout
                    )
                }
            }
            composable(
                route = Routes.LIBRARY,
                arguments = listOf(
                    navArgument("tab") {
                        type = NavType.IntType
                        defaultValue = 0
                    },
                    navArgument("status") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { entry ->
                val user = session as? SessionState.LoggedIn
                if (user != null) {
                    LibraryScreen(
                        nama = user.nama,
                        role = user.role,
                        initialTab = entry.arguments?.getInt("tab") ?: 0,
                        initialStatus = entry.arguments?.getString("status"),
                        onOpenProgresDetail = { manhwaId ->
                            navController.navigate(Routes.progresDetail(manhwaId)) {
                                launchSingleTop = true
                            }
                        },
                        onOpenKoleksiDetail = { koleksiId ->
                            navController.navigate(Routes.koleksiDetail(koleksiId)) {
                                launchSingleTop = true
                            }
                        },
                        onOpenExplore = { navigateMainTab(Routes.explore(false)) },
                        onOpenExploreSearch = { navigateMainTab(Routes.explore(true)) },
                        onOpenGenre = {
                            navController.navigate(Routes.GENRE) { launchSingleTop = true }
                        },
                        onOpenSettings = { navigateMainTab(Routes.SETTINGS) },
                        onLogout = sessionViewModel::logout
                    )
                }
            }
            composable(Routes.SETTINGS) {
                val user = session as? SessionState.LoggedIn
                if (user != null) {
                    SettingsScreen(
                        nama = user.nama,
                        role = user.role,
                        onNamaUpdated = sessionViewModel::updateNama,
                        onOpenExploreSearch = { navigateMainTab(Routes.explore(true)) },
                        onOpenGenre = {
                            navController.navigate(Routes.GENRE) { launchSingleTop = true }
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
                        onDeleted = { message ->
                            globalNotice = message
                            navController.popBackStack()
                        },
                        onOpenProgres = { manhwaId ->
                            navController.navigate(Routes.progresDetail(manhwaId)) {
                                launchSingleTop = true
                            }
                        }
                    )
                }
            }
            composable(
                route = Routes.PROGRES_DETAIL,
                arguments = listOf(navArgument("manhwaId") { type = NavType.IntType })
            ) { entry ->
                ProgresDetailScreen(
                    manhwaId = entry.arguments?.getInt("manhwaId") ?: 0,
                    onBack = dropUnlessResumed { navController.popBackStack() },
                    onDeleted = { message ->
                        globalNotice = message
                        navController.popBackStack()
                    }
                )
            }
            composable(
                route = Routes.KOLEKSI_DETAIL,
                arguments = listOf(navArgument("koleksiId") { type = NavType.IntType })
            ) { entry ->
                KoleksiDetailScreen(
                    koleksiId = entry.arguments?.getInt("koleksiId") ?: 0,
                    onBack = dropUnlessResumed { navController.popBackStack() },
                    onOpenManhwaDetail = { id ->
                        navController.navigate(Routes.manhwaDetail(id)) {
                            launchSingleTop = true
                        }
                    }
                )
            }
        }

        AnimatedVisibility(
            visible = activeBottomTab != null && session is SessionState.LoggedIn,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = spring(
                    dampingRatio = 0.82f,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) + fadeIn(tween(200)),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = tween(180, easing = FastOutSlowInEasing)
            ) + fadeOut(tween(150)),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
        ) {
            GlassBottomBar(
                selectedTab = activeBottomTab ?: lastBottomTab,
                onSelectTab = { tab ->
                    when (tab) {
                        MainTab.HOME -> navController.navigate(Routes.HOME) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                inclusive = false
                            }
                            launchSingleTop = true
                        }
                        MainTab.EXPLORE -> navigateMainTab(Routes.explore(false))
                        MainTab.LIBRARY -> navigateMainTab(Routes.library(tab = 0))
                        MainTab.SETTINGS -> navigateMainTab(Routes.SETTINGS)
                    }
                }
            )
        }

        FloatingNoticePopup(
            message = globalNotice,
            onDismiss = { globalNotice = null },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(start = 20.dp, end = 20.dp, top = 78.dp)
        )
    }

    LaunchedEffect(session) {
        val current = navController.currentDestination?.route
        val onEntryPage = current == Routes.SPLASH ||
                current == Routes.LOGIN ||
                current == Routes.REGISTER
        val target = when (session) {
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
