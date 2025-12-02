package edu.northeastern.pawpal.data.model

import com.google.firebase.Timestamp

data class Notification(
    val id: String = "",
    val userId: String = "",
    val type: NotificationType = NotificationType.BOOKING_REQUEST,
    val title: String = "",
    val message: String = "",
    val data: Map<String, String> = emptyMap(),
    val isRead: Boolean = false,
    val createdAt: Timestamp = Timestamp.now(),
    val relatedId: String = ""
)

enum class NotificationType {
    BOOKING_REQUEST,
    BOOKING_CONFIRMED,
    BOOKING_CANCELLED,
    BOOKING_COMPLETED,
    REVIEW_RECEIVED,
    REMINDER
}