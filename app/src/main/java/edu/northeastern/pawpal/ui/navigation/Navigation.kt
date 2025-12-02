package edu.northeastern.pawpal.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.firebase.auth.FirebaseAuth
import edu.northeastern.pawpal.data.model.UserRole
import edu.northeastern.pawpal.ui.auth.LoginScreen
import edu.northeastern.pawpal.ui.auth.RegisterScreen
import edu.northeastern.pawpal.ui.owner.OwnerMainScreen
import edu.northeastern.pawpal.ui.owner.booking.BookingScreen
import edu.northeastern.pawpal.ui.owner.booking.SitterDetailScreen
import edu.northeastern.pawpal.ui.owner.pet.AddPetScreen
import edu.northeastern.pawpal.ui.sitter.SitterMainScreen

// ============================================================
// Navigation Routes
// ============================================================
sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object OwnerMain : Screen("owner_main")
    object SitterMain : Screen("sitter_main")
    object AddPet : Screen("add_pet")

    object SitterDetail : Screen("sitter_detail/{sitterId}") {
        fun createRoute(sitterId: String) = "sitter_detail/$sitterId"
    }

    object Booking : Screen("booking/{sitterId}") {
        fun createRoute(sitterId: String) = "booking/$sitterId"
    }
}

// ============================================================
// Main Navigation Component
// ============================================================
@Composable
fun PetSitterNavigation(
    navController: NavHostController = rememberNavController()
) {
    // Check if user is logged in
    val currentUser = FirebaseAuth.getInstance().currentUser
    val startDestination = if (currentUser != null) {
        // User is logged in - navigate to main screen
        // TODO: Determine user role and navigate accordingly
        // For now, default to OwnerMain
        Screen.OwnerMain.route
    } else {
        // User not logged in - navigate to login
        Screen.Login.route
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // ============================================================
        // Auth Screens
        // ============================================================

        composable(Screen.Login.route) {
            LoginScreen(
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                },
                onLoginSuccess = { userRole ->
                    // Navigate based on user role
                    val destination = when (userRole) {
                        UserRole.OWNER -> Screen.OwnerMain.route
                        UserRole.SITTER -> Screen.SitterMain.route
                        UserRole.BOTH -> Screen.OwnerMain.route // Default to owner view
                    }
                    navController.navigate(destination) {
                        // Clear back stack
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onRegisterSuccess = {
                    // Navigate back to login after successful registration
                    navController.popBackStack()
                }
            )
        }

        // ============================================================
        // Owner Screens
        // ============================================================

        composable(Screen.OwnerMain.route) {
            OwnerMainScreen(
                onNavigateToAddPet = {
                    navController.navigate(Screen.AddPet.route)
                },
                onNavigateToSitterDetail = { sitterId ->
                    navController.navigate(Screen.SitterDetail.createRoute(sitterId))
                },
                onLogout = {
                    // Logout and navigate to login
                    FirebaseAuth.getInstance().signOut()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.AddPet.route) {
            AddPetScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = Screen.SitterDetail.route,
            arguments = listOf(
                navArgument("sitterId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val sitterId = backStackEntry.arguments?.getString("sitterId") ?: return@composable

            SitterDetailScreen(
                sitterId = sitterId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToBooking = {
                    navController.navigate(Screen.Booking.createRoute(sitterId))
                }
            )
        }

        composable(
            route = Screen.Booking.route,
            arguments = listOf(
                navArgument("sitterId") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val sitterId = backStackEntry.arguments?.getString("sitterId") ?: return@composable

            BookingScreen(
                sitterId = sitterId,
                onNavigateBack = {
                    navController.popBackStack()
                },
                onBookingSuccess = {
                    // Navigate back to owner main after successful booking
                    navController.popBackStack(Screen.OwnerMain.route, inclusive = false)
                }
            )
        }

        // Sitter Screens

        composable(Screen.SitterMain.route) {
            SitterMainScreen(
                onLogout = {
                    // Logout and navigate to login
                    FirebaseAuth.getInstance().signOut()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}