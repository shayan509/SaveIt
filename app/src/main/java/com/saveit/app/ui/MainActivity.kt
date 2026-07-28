package com.saveit.app.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.saveit.app.ui.dashboard.DashboardScreen
import com.saveit.app.ui.dashboard.DashboardViewModel
import com.saveit.app.ui.insights.InsightsScreen
import com.saveit.app.ui.insights.InsightsViewModel
import com.saveit.app.ui.reminders.RemindersScreen
import com.saveit.app.ui.reminders.RemindersViewModel
import com.saveit.app.ui.theme.SaveItTheme
import dagger.hilt.android.AndroidEntryPoint

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Dashboard : Screen("dashboard", "Dashboard", Icons.Default.AccountBalanceWallet)
    object Insights : Screen("insights", "Insights", Icons.Default.PieChart)
    object Reminders : Screen("reminders", "Reminders", Icons.Default.Notifications)
}

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate()
        setContent {
            SaveItTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SaveItAppNavigation()
                }
            }
        }
    }
}

@Composable
fun SaveItAppNavigation() {
    val navController = rememberNavController()
    val screens = listOf(Screen.Dashboard, Screen.Insights, Screen.Reminders)

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                screens.forEach { screen ->
                    val isSelected = currentRoute == screen.route
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            if (currentRoute != screen.route) {
                                navController.navigate(screen.route) {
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
                                imageVector = screen.icon,
                                contentDescription = "${screen.title} tab"
                            )
                        },
                        label = { Text(screen.title) },
                        alwaysShowLabel = true,
                        modifier = Modifier
                            .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                            .semantics { contentDescription = "Navigate to ${screen.title}" }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) {
                val viewModel: DashboardViewModel = hiltViewModel()
                DashboardScreen(viewModel = viewModel)
            }
            composable(Screen.Insights.route) {
                val viewModel: InsightsViewModel = hiltViewModel()
                InsightsScreen(viewModel = viewModel)
            }
            composable(Screen.Reminders.route) {
                val viewModel: RemindersViewModel = hiltViewModel()
                RemindersScreen(viewModel = viewModel)
            }
        }
    }
}
