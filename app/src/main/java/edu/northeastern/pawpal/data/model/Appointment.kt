package edu.northeastern.pawpal.data.model

import com.google.firebase.Timestamp
import com.google.firebase.firestore.GeoPoint

data class Appointment(
    val id: String = "",
    val ownerId: String = "",
    val sitterId: String = "",
    val ownerName: String = "",
    val sitterName: String = "",
    val petIds: List<String> = emptyList(),
    val pets: List<Pet> = emptyList(),
    val serviceType: ServiceType = ServiceType.PET_SITTING,
    val startTime: Timestamp = Timestamp.now(),
    val endTime: Timestamp = Timestamp.now(),
    val status: AppointmentStatus = AppointmentStatus.PENDING,
    val totalPrice: Double = 0.0,
    val notes: String = "",
    val createdAt: Timestamp = Timestamp.now(),
    val updatedAt: Timestamp = Timestamp.now(),
    val location: AppointmentLocation = AppointmentLocation()
)

enum class AppointmentStatus {
    PENDING,
    CONFIRMED,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED,
    REJECTED
}

data class AppointmentLocation(
    val address: String = "",
    val geoPoint: GeoPoint? = null
)