package com.fana06.ternakku.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.fana06.ternakku.AppContainer
import com.fana06.ternakku.ui.screens.DashboardScreen
import com.fana06.ternakku.ui.screens.HewanDetailScreen
import com.fana06.ternakku.ui.screens.HewanFormScreen
import com.fana06.ternakku.ui.screens.HewanListScreen
import com.fana06.ternakku.ui.screens.LoginScreen
import com.fana06.ternakku.ui.screens.RegisterScreen
import com.fana06.ternakku.ui.screens.SplashScreen
import com.fana06.ternakku.viewmodel.AuthViewModel
import com.fana06.ternakku.viewmodel.AuthViewModelFactory
import com.fana06.ternakku.viewmodel.HewanViewModel
import com.fana06.ternakku.viewmodel.HewanViewModelFactory

private object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val DASHBOARD = "dashboard"
    const val CATALOG = "catalog"
    const val DETAIL = "detail/{animalId}"
    const val FORM = "form/{animalId}"
    fun detail(id: Int) = "detail/$id"
    fun form(id: String) = "form/$id"
}

@Composable
fun TernakKUApp(container: AppContainer) {
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory(container.authRepository))
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()

    when {
        authState.isCheckingSession -> SplashScreen()
        authState.isAuthenticated -> MainGraph(
            username = authState.username,
            onLogout = authViewModel::logout,
            container = container
        )
        else -> AuthGraph(
            state = authState,
            onLogin = authViewModel::login,
            onRegister = authViewModel::register,
            onClearFeedback = authViewModel::clearFeedback
        )
    }
}

@Composable
private fun AuthGraph(
    state: com.fana06.ternakku.viewmodel.AuthUiState,
    onLogin: (String, String) -> Unit,
    onRegister: (String, String, String) -> Unit,
    onClearFeedback: () -> Unit
) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Routes.LOGIN) {
        composable(Routes.LOGIN) {
            LoginScreen(
                state = state,
                onLogin = onLogin,
                onRegister = {
                    onClearFeedback()
                    navController.navigate(Routes.REGISTER)
                },
                onClearFeedback = onClearFeedback
            )
        }
        composable(Routes.REGISTER) {
            RegisterScreen(
                state = state,
                onRegister = onRegister,
                onBackToLogin = {
                    onClearFeedback()
                    navController.popBackStack()
                },
                onClearFeedback = onClearFeedback
            )
        }
    }
}

@Composable
private fun MainGraph(
    username: String,
    onLogout: () -> Unit,
    container: AppContainer
) {
    val navController = rememberNavController()
    val hewanViewModel: HewanViewModel = viewModel(factory = HewanViewModelFactory(container.hewanRepository))
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute == Routes.DASHBOARD || currentRoute == Routes.CATALOG

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentRoute == Routes.DASHBOARD,
                        onClick = {
                            navController.navigate(Routes.DASHBOARD) {
                                popUpTo(Routes.DASHBOARD) { inclusive = false }
                                launchSingleTop = true
                            }
                        },
                        icon = { Icon(Icons.Outlined.Dashboard, contentDescription = null) },
                        label = { Text("Beranda") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == Routes.CATALOG,
                        onClick = {
                            navController.navigate(Routes.CATALOG) {
                                launchSingleTop = true
                            }
                        },
                        icon = { Icon(Icons.Outlined.Inventory2, contentDescription = null) },
                        label = { Text("Katalog") }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.DASHBOARD,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.DASHBOARD) {
                DashboardScreen(
                    username = username,
                    viewModel = hewanViewModel,
                    onOpenCatalog = { navController.navigate(Routes.CATALOG) },
                    onAddAnimal = { navController.navigate(Routes.form("new")) },
                    onLogout = onLogout
                )
            }
            composable(Routes.CATALOG) {
                HewanListScreen(
                    viewModel = hewanViewModel,
                    onAdd = { navController.navigate(Routes.form("new")) },
                    onOpenDetail = { navController.navigate(Routes.detail(it)) }
                )
            }
            composable(
                route = Routes.DETAIL,
                arguments = listOf(navArgument("animalId") { type = NavType.IntType })
            ) { entry ->
                val id = entry.arguments?.getInt("animalId") ?: return@composable
                HewanDetailScreen(
                    id = id,
                    viewModel = hewanViewModel,
                    onBack = { navController.popBackStack() },
                    onEdit = { navController.navigate(Routes.form(id.toString())) },
                    onDeleted = {
                        navController.navigate(Routes.CATALOG) {
                            popUpTo(Routes.DASHBOARD) { inclusive = false }
                            launchSingleTop = true
                        }
                    }
                )
            }
            composable(
                route = Routes.FORM,
                arguments = listOf(navArgument("animalId") { type = NavType.StringType })
            ) { entry ->
                val animalId = entry.arguments?.getString("animalId") ?: "new"
                HewanFormScreen(
                    animalId = animalId,
                    viewModel = hewanViewModel,
                    onBack = { navController.popBackStack() },
                    onSaved = {
                        navController.navigate(Routes.CATALOG) {
                            popUpTo(Routes.DASHBOARD) { inclusive = false }
                            launchSingleTop = true
                        }
                    }
                )
            }
        }
    }
}
