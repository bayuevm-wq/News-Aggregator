package com.macro.aggregator.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.Person
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String) {
    // Auth Routes
    object Login : Screen("login")
    object Register : Screen("register")
    object ForgotPassword : Screen("forgot_password")
    object Otp : Screen("otp/{email}") {
        fun createRoute(email: String) = "otp/$email"
    }

    // Bottom Navigation Routes
    sealed class BottomTab(
        route: String,
        val title: String,
        val icon: ImageVector
    ) : Screen(route) {
        object Dashboard : BottomTab("dashboard", "Dashboard", Icons.Default.Home)
        object Calendar : BottomTab("calendar", "Calendar", Icons.Default.DateRange)
        object News : BottomTab("news", "News", Icons.Default.Newspaper)
        object Analytics : BottomTab("analytics", "Analytics", Icons.Default.Analytics)
        object Profile : BottomTab("profile", "Profile", Icons.Default.Person)
    }
}
