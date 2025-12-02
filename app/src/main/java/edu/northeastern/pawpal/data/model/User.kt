package edu.northeastern.pawpal.data.model

import com.google.firebase.firestore.GeoPoint
import com.google.firebase.Timestamp

data class User(
    val id: String = "",
    val email: String = "",
    val name: String = "",
    val phone: String = "",
    val profileImageUrl: String = "",
    val role: UserRole = UserRole.OWNER,
    val createdAt: Timestamp = Timestamp.now(),
    val updatedAt: Timestamp = Timestamp.now(),
    val location: GeoPoint? = null,
    val address: String = "",
    val sitterProfile: SitterProfile? = null,
    val fcmToken: String = ""
)

enum class UserRole {
    OWNER,
    SITTER,
    BOTH
}

data class SitterProfile(
    val bio: String = "",
    val experienceYears: Int = 0,
    val serviceTypes: List<ServiceType> = emptyList(),
    val pricePerHour: Double = 0.0,
    val availableDays: List<String> = emptyList(),
    val rating: Double = 0.0,
    val totalReviews: Int = 0,
    val maxPetSize: PetSize = PetSize.MEDIUM,
    val active: Boolean = true
)