package com.macro.aggregator.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.macro.aggregator.presentation.auth.ForgotPasswordScreen
import com.macro.aggregator.presentation.auth.LoginScreen
import com.macro.aggregator.presentation.auth.OtpScreen
import com.macro.aggregator.presentation.auth.RegisterScreen
import com.macro.aggregator.presentation.auth.AuthViewModel
import com.macro.aggregator.presentation.navigation.MainScreen
import com.macro.aggregator.presentation.navigation.Screen
import com.macro.aggregator.presentation.theme.DarkBackground
import com.macro.aggregator.presentation.theme.MacroeconomicNewsAggregatorTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MacroeconomicNewsAggregatorTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = DarkBackground
                ) {
                    val rootNavController = rememberNavController()

                    NavHost(
                        navController = rootNavController,
                        startDestination = Screen.Login.route
                    ) {
                        composable(Screen.Login.route) {
                            LoginScreen(
                                viewModel = authViewModel,
                                onNavigateToRegister = {
                                    authViewModel.resetState()
                                    rootNavController.navigate(Screen.Register.route)
                                },
                                onNavigateToForgotPassword = {
                                    authViewModel.resetState()
                                    rootNavController.navigate(Screen.ForgotPassword.route)
                                },
                                onOtpRequired = { email ->
                                    authViewModel.resetState()
                                    rootNavController.navigate(Screen.Otp.createRoute(email))
                                },
                                onAuthSuccess = { email, token ->
                                    authViewModel.resetState()
                                    rootNavController.navigate("main/$email") {
                                        popUpTo(Screen.Login.route) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(Screen.Register.route) {
                            RegisterScreen(
                                viewModel = authViewModel,
                                onNavigateToLogin = {
                                    authViewModel.resetState()
                                    rootNavController.navigate(Screen.Login.route) {
                                        popUpTo(Screen.Register.route) { inclusive = true }
                                    }
                                },
                                onOtpRequired = { email ->
                                    authViewModel.resetState()
                                    rootNavController.navigate(Screen.Otp.createRoute(email))
                                }
                            )
                        }

                        composable(Screen.ForgotPassword.route) {
                            ForgotPasswordScreen(
                                viewModel = authViewModel,
                                onNavigateToLogin = {
                                    authViewModel.resetState()
                                    rootNavController.navigate(Screen.Login.route) {
                                        popUpTo(Screen.ForgotPassword.route) { inclusive = true }
                                    }
                                }
                            )
                        }

                        composable(
                            route = Screen.Otp.route,
                            arguments = listOf(navArgument("email") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val email = backStackEntry.arguments?.getString("email") ?: ""
                            OtpScreen(
                                email = email,
                                viewModel = authViewModel,
                                onAuthSuccess = { verifiedEmail, token ->
                                    authViewModel.resetState()
                                    rootNavController.navigate("main/$verifiedEmail") {
                                        popUpTo(Screen.Login.route) { inclusive = true }
                                    }
                                },
                                onNavigateBack = {
                                    authViewModel.resetState()
                                    rootNavController.popBackStack()
                                }
                            )
                        }

                        composable(
                            route = "main/{email}",
                            arguments = listOf(navArgument("email") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val email = backStackEntry.arguments?.getString("email") ?: ""
                            MainScreen(
                                email = email,
                                onLogout = {
                                    rootNavController.navigate(Screen.Login.route) {
                                        popUpTo("main/$email") { inclusive = true }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
