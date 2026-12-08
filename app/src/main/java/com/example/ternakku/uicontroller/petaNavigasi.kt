package com.example.ternakku.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.uicontroller.route.DestinasiDaftarHewan
import com.example.ternakku.uicontroller.route.DestinasiDetailHewan
import com.example.ternakku.uicontroller.route.DestinasiEditHewan
import com.example.ternakku.uicontroller.route.DestinasiLogin
import com.example.ternakku.uicontroller.route.DestinasiRegister
import com.example.ternakku.uicontroller.route.DestinasiTambahHewan
import com.example.ternakku.view.DaftarHewanScreen
import com.example.ternakku.view.DetailHewanScreen
import com.example.ternakku.view.FormHewanScreen
import com.example.ternakku.view.LoginScreen
import com.example.ternakku.view.RegisterScreen
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.DaftarHewanViewModel
import com.example.ternakku.viewmodel.DetailHewanViewModel
import com.example.ternakku.viewmodel.FormHewanViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel

private const val KEY_REFRESH_DATA = "refresh_data"

@Composable
fun TernakNavHost(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    val authViewModel: AuthViewModel = viewModel(factory = PenyediaViewModel.Factory)
    val isLoggedIn by authViewModel.isLoggedIn.collectAsState()
    val sessionExpired by authViewModel.sessionExpired.collectAsState()

    val startDestination = remember {
        if (isLoggedIn) DestinasiDaftarHewan.route else DestinasiLogin.route
    }

    LaunchedEffect(sessionExpired) {
        if (sessionExpired) {
            authViewModel.consumeSessionExpired()
            navController.navigate(DestinasiLogin.route) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(route = DestinasiLogin.route) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(DestinasiDaftarHewan.route) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(DestinasiRegister.route)
                }
            )
        }

        composable(route = DestinasiRegister.route) {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = {
                    navController.popBackStack()
                },
                onNavigateToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(route = DestinasiDaftarHewan.route) { backStackEntry ->
            val daftarViewModel: DaftarHewanViewModel = viewModel(factory = PenyediaViewModel.Factory)
            val refreshTrigger by backStackEntry.savedStateHandle
                .getStateFlow(KEY_REFRESH_DATA, false)
                .collectAsState()

            DaftarHewanScreen(
                viewModel = daftarViewModel,
                refreshTrigger = refreshTrigger,
                onRefreshConsumed = {
                    backStackEntry.savedStateHandle[KEY_REFRESH_DATA] = false
                },
                onItemClick = { hewanId ->
                    navController.navigate(DestinasiDetailHewan.createRoute(hewanId))
                },
                onTambahClick = {
                    navController.navigate(DestinasiTambahHewan.route)
                },
                onLogoutSuccess = {
                    authViewModel.resetForm()
                    navController.navigate(DestinasiLogin.route) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = DestinasiTambahHewan.route) {
            val formViewModel: FormHewanViewModel = viewModel(factory = PenyediaViewModel.Factory)
            FormHewanScreen(
                editId = null,
                viewModel = formViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onSimpanSuccess = {
                    navController.previousBackStackEntry?.savedStateHandle?.set(KEY_REFRESH_DATA, true)
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = DestinasiDetailHewan.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiDetailHewan.ID_HEWAN) {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt(DestinasiDetailHewan.ID_HEWAN) ?: 0
            val detailViewModel: DetailHewanViewModel = viewModel(factory = PenyediaViewModel.Factory)
            val refreshTrigger by backStackEntry.savedStateHandle
                .getStateFlow(KEY_REFRESH_DATA, false)
                .collectAsState()

            DetailHewanScreen(
                hewanId = hewanId,
                viewModel = detailViewModel,
                refreshTrigger = refreshTrigger,
                onRefreshConsumed = {
                    backStackEntry.savedStateHandle[KEY_REFRESH_DATA] = false
                },
                onNavigateBack = {
                    navController.popBackStack()
                },
                onEditClick = { id ->
                    navController.navigate(DestinasiEditHewan.createRoute(id))
                },
                onDeleteSuccess = {
                    navController.previousBackStackEntry?.savedStateHandle?.set(KEY_REFRESH_DATA, true)
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = DestinasiEditHewan.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiEditHewan.ID_HEWAN) {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt(DestinasiEditHewan.ID_HEWAN) ?: 0
            val formViewModel: FormHewanViewModel = viewModel(factory = PenyediaViewModel.Factory)

            FormHewanScreen(
                editId = hewanId,
                viewModel = formViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onSimpanSuccess = {
                    navController.getBackStackEntry(DestinasiDaftarHewan.route)
                        .savedStateHandle[KEY_REFRESH_DATA] = true
                    navController.previousBackStackEntry?.savedStateHandle
                        ?.set(KEY_REFRESH_DATA, true)
                    navController.popBackStack()
                }
            )
        }
    }
}
