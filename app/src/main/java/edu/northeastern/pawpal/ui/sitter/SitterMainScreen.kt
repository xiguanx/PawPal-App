package edu.northeastern.pawpal.ui.sitter

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import edu.northeastern.pawpal.ui.navigation.SitterBottomNavItem
import edu.northeastern.pawpal.ui.navigation.sitterBottomNavItems
import edu.northeastern.pawpal.ui.sitter.dashboard.DashboardScreen
import edu.northeastern.pawpal.ui.sitter.profile.SitterProfileScreen
import edu.northeastern.pawpal.ui.sitter.requests.RequestsScreen
import edu.northeastern.pawpal.ui.sitter.schedule.ScheduleScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SitterMainScreen(
    onLogout: () -> Unit
) {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            SitterBottomNavigation(navController)
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = SitterBottomNavItem.Dashboard.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            // Dashboard Tab
            composable(SitterBottomNavItem.Dashboard.route) {
                DashboardScreen()
            }

            // Requests Tab
            composable(SitterBottomNavItem.Requests.route) {
                RequestsScreen()
            }

            // Schedule Tab
            composable(SitterBottomNavItem.Schedule.route) {
                ScheduleScreen()
            }

            // Profile Tab
            composable(SitterBottomNavItem.Profile.route) {
                SitterProfileScreen(
                    onLogout = onLogout
                )
            }
        }
    }
}

@Composable
fun SitterBottomNavigation(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar {
        sitterBottomNavItems.forEach { item ->
            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.title
                    )
                },
                label = { Text(item.title) },
                selected = currentRoute == item.route,
                onClick = {
                    if (currentRoute != item.route) {
                        navController.navigate(item.route) {
                            // Pop up to the start destination
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            // Avoid multiple copies of the same destination
                            launchSingleTop = true
                            // Restore state when reselecting a previously selected item
                            restoreState = true
                        }
                    }
                }
            )
        }
    }
}