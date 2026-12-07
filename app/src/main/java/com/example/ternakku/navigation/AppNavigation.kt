package com.example.ternakku.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.screen.DetailHewanScreen
import com.example.ternakku.screen.FormHewanScreen
import com.example.ternakku.screen.HomeScreen
import com.example.ternakku.screen.LoginScreen
import com.example.ternakku.screen.RegisterScreen
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.HewanViewModel
import com.example.ternakku.viewmodel.SessionState

sealed class ScreenRoute(val route: String) {
    data object Login : ScreenRoute("login")
    data object Register : ScreenRoute("register")
    data object Home : ScreenRoute("home")
    data object Tambah : ScreenRoute("tambah")
    data object Detail : ScreenRoute("detail/{hewanId}") {
        fun createRoute(hewanId: Int) = "detail/$hewanId"
    }
    data object Edit : ScreenRoute("edit/{hewanId}") {
        fun createRoute(hewanId: Int) = "edit/$hewanId"
    }
}

@Composable
fun AppNavigation(
    authViewModel: AuthViewModel,
    hewanViewModel: HewanViewModel
) {
    val sessionState by authViewModel.sessionState.collectAsState()

    when (sessionState) {
        is SessionState.Loading -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        is SessionState.Unauthenticated,
        is SessionState.Authenticated -> {
            val navController = rememberNavController()
            val startDestination = if (sessionState is SessionState.Authenticated) {
                ScreenRoute.Home.route
            } else {
                ScreenRoute.Login.route
            }

            NavHost(
                navController = navController,
                startDestination = startDestination
            ) {
                composable(ScreenRoute.Login.route) {
                    LoginScreen(
                        authViewModel = authViewModel,
                        onLoginSuccess = {
                            navController.navigate(ScreenRoute.Home.route) {
                                popUpTo(ScreenRoute.Login.route) { inclusive = true }
                            }
                        },
                        onNavigateToRegister = {
                            navController.navigate(ScreenRoute.Register.route)
                        }
                    )
                }

                composable(ScreenRoute.Register.route) {
                    RegisterScreen(
                        authViewModel = authViewModel,
                        onRegisterSuccess = {
                            navController.popBackStack()
                        },
                        onNavigateToLogin = {
                            navController.popBackStack()
                        }
                    )
                }

                composable(ScreenRoute.Home.route) {
                    HomeScreen(
                        authViewModel = authViewModel,
                        hewanViewModel = hewanViewModel,
                        onHewanClick = { hewanId ->
                            navController.navigate(ScreenRoute.Detail.createRoute(hewanId))
                        },
                        onAddClick = {
                            navController.navigate(ScreenRoute.Tambah.route)
                        },
                        onLogout = {
                            navController.navigate(ScreenRoute.Login.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    )
                }

                composable(ScreenRoute.Tambah.route) {
                    FormHewanScreen(
                        hewanId = null,
                        hewanViewModel = hewanViewModel,
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }

                composable(
                    route = ScreenRoute.Detail.route,
                    arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
                ) { backStackEntry ->
                    val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: return@composable
                    DetailHewanScreen(
                        hewanId = hewanId,
                        hewanViewModel = hewanViewModel,
                        onNavigateBack = {
                            navController.popBackStack()
                        },
                        onEditClick = { id ->
                            navController.navigate(ScreenRoute.Edit.createRoute(id))
                        }
                    )
                }

                composable(
                    route = ScreenRoute.Edit.route,
                    arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
                ) { backStackEntry ->
                    val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: return@composable
                    FormHewanScreen(
                        hewanId = hewanId,
                        hewanViewModel = hewanViewModel,
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }
            }
        }
    }
}