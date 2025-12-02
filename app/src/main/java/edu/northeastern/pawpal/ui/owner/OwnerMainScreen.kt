package edu.northeastern.pawpal.ui.owner

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import edu.northeastern.pawpal.ui.common.profile.ProfileScreen
import edu.northeastern.pawpal.ui.navigation.OwnerBottomNavItem
import edu.northeastern.pawpal.ui.navigation.ownerBottomNavItems
import edu.northeastern.pawpal.ui.owner.appointments.OwnerAppointmentsScreen
import edu.northeastern.pawpal.ui.owner.pet.PetListScreen
import edu.northeastern.pawpal.ui.owner.search.SearchSittersScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnerMainScreen(
    onNavigateToAddPet: () -> Unit,
    onNavigateToSitterDetail: (String) -> Unit,
    onLogout: () -> Unit
) {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            OwnerBottomNavigation(navController)
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = OwnerBottomNavItem.Search.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            // Search Sitters Tab
            composable(OwnerBottomNavItem.Search.route) {
                SearchSittersScreen(
                    onSitterClick = onNavigateToSitterDetail
                )
            }

            // My Pets Tab
            composable(OwnerBottomNavItem.Pets.route) {
                PetListScreen(
                    onAddPetClick = onNavigateToAddPet
                )
            }

            // My Bookings Tab
            composable(OwnerBottomNavItem.Appointments.route) {
                OwnerAppointmentsScreen()
            }

            // Profile Tab
            composable(OwnerBottomNavItem.Profile.route) {
                ProfileScreen(
                    onLogout = onLogout
                )
            }
        }
    }
}

@Composable
fun OwnerBottomNavigation(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar {
        ownerBottomNavItems.forEach { item ->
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