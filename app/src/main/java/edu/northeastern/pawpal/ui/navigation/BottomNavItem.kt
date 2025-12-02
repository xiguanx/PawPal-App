package edu.northeastern.pawpal.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

// Owner Bottom Navigation Items
sealed class OwnerBottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Search : OwnerBottomNavItem(
        route = "owner_search",
        title = "Search",
        icon = Icons.Default.Search
    )

    object Pets : OwnerBottomNavItem(
        route = "owner_pets",
        title = "My Pets",
        icon = Icons.Default.Pets
    )

    object Appointments : OwnerBottomNavItem(
        route = "owner_appointments",
        title = "Bookings",
        icon = Icons.Default.CalendarToday
    )

    object Profile : OwnerBottomNavItem(
        route = "owner_profile",
        title = "Profile",
        icon = Icons.Default.Person
    )
}

// List of all owner bottom nav items
val ownerBottomNavItems = listOf(
    OwnerBottomNavItem.Search,
    OwnerBottomNavItem.Pets,
    OwnerBottomNavItem.Appointments,
    OwnerBottomNavItem.Profile
)

// ============================================================
// Sitter Bottom Navigation Items
// ============================================================
sealed class SitterBottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    object Dashboard : SitterBottomNavItem(
        route = "sitter_dashboard",
        title = "Dashboard",
        icon = Icons.Default.Dashboard
    )

    object Requests : SitterBottomNavItem(
        route = "sitter_requests",
        title = "Requests",
        icon = Icons.Default.Notifications
    )

    object Schedule : SitterBottomNavItem(
        route = "sitter_schedule",
        title = "Schedule",
        icon = Icons.Default.CalendarToday
    )

    object Profile : SitterBottomNavItem(
        route = "sitter_profile",
        title = "Profile",
        icon = Icons.Default.Person
    )
}

// List of all sitter bottom nav items
val sitterBottomNavItems = listOf(
    SitterBottomNavItem.Dashboard,
    SitterBottomNavItem.Requests,
    SitterBottomNavItem.Schedule,
    SitterBottomNavItem.Profile
)