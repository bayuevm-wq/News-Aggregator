package com.macro.aggregator.presentation.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.macro.aggregator.presentation.analytics.AnalyticsScreen
import com.macro.aggregator.presentation.analytics.AnalyticsViewModel
import com.macro.aggregator.presentation.calendar.CalendarScreen
import com.macro.aggregator.presentation.calendar.CalendarViewModel
import com.macro.aggregator.presentation.dashboard.DashboardScreen
import com.macro.aggregator.presentation.dashboard.DashboardViewModel
import com.macro.aggregator.presentation.news.NewsScreen
import com.macro.aggregator.presentation.news.NewsViewModel
import com.macro.aggregator.presentation.profile.ProfileScreen
import com.macro.aggregator.presentation.theme.DarkSurface
import com.macro.aggregator.presentation.theme.PrimaryBlue

@Composable
fun MainScreen(
    email: String,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val tabs = listOf(
        Screen.BottomTab.Dashboard,
        Screen.BottomTab.Calendar,
        Screen.BottomTab.News,
        Screen.BottomTab.Analytics,
        Screen.BottomTab.Profile
    )

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                containerColor = DarkSurface,
                tonalElevation = 8.dp
            ) {
                tabs.forEach { tab ->
                    val isSelected = currentRoute == tab.route
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            if (currentRoute != tab.route) {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.title
                            )
                        },
                        label = {
                            Text(
                                text = tab.title,
                                fontSize = 10.sp
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color.White,
                            unselectedIconColor = Color(0xFF64748B),
                            selectedTextColor = Color.White,
                            unselectedTextColor = Color(0xFF64748B),
                            indicatorColor = PrimaryBlue
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.BottomTab.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.BottomTab.Dashboard.route) {
                val viewModel: DashboardViewModel = hiltViewModel()
                DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToEventDetail = {
                        // Navigate to calendar date or view event details directly
                        navController.navigate(Screen.BottomTab.Calendar.route)
                    }
                )
            }
            composable(Screen.BottomTab.Calendar.route) {
                val viewModel: CalendarViewModel = hiltViewModel()
                CalendarScreen(viewModel = viewModel)
            }
            composable(Screen.BottomTab.News.route) {
                val viewModel: NewsViewModel = hiltViewModel()
                NewsScreen(viewModel = viewModel)
            }
            composable(Screen.BottomTab.Analytics.route) {
                val viewModel: AnalyticsViewModel = hiltViewModel()
                AnalyticsScreen(viewModel = viewModel)
            }
            composable(Screen.BottomTab.Profile.route) {
                ProfileScreen(
                    email = email,
                    onLogout = onLogout
                )
            }
        }
    }
}
