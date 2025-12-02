package edu.northeastern.pawpal.data.model

import com.google.firebase.Timestamp

data class Review(
    val id: String = "",
    val appointmentId: String = "",
    val ownerId: String = "",
    val ownerName: String = "",
    val ownerPhotoUrl: String = "",
    val sitterId: String = "",
    val rating: Int = 5,
    val comment: String = "",
    val createdAt: Timestamp = Timestamp.now()
)