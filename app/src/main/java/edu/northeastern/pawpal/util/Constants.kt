package edu.northeastern.pawpal.util

object Constants {
    // ============================================================
    // Firebase Collections
    // ============================================================
    const val COLLECTION_USERS = "users"
    const val COLLECTION_PETS = "pets"
    const val COLLECTION_APPOINTMENTS = "appointments"
    const val COLLECTION_REVIEWS = "reviews"
    const val COLLECTION_NOTIFICATIONS = "notifications"

    // ============================================================
    // Shared Preferences
    // ============================================================
    const val PREF_NAME = "PawPalPrefs"
    const val PREF_USER_ID = "userId"
    const val PREF_USER_ROLE = "userRole"
    const val PREF_IS_LOGGED_IN = "isLoggedIn"
    const val PREF_LAST_LOCATION_LAT = "lastLocationLat"
    const val PREF_LAST_LOCATION_LNG = "lastLocationLng"

    // ============================================================
    // Intent Extras
    // ============================================================
    const val EXTRA_USER_ID = "userId"
    const val EXTRA_SITTER_ID = "sitterId"
    const val EXTRA_APPOINTMENT_ID = "appointmentId"
    const val EXTRA_PET_ID = "petId"

    // ============================================================
    // Request Codes
    // ============================================================
    const val REQUEST_CODE_LOCATION = 1001
    const val REQUEST_CODE_CAMERA = 1002
    const val REQUEST_CODE_GALLERY = 1003
    const val REQUEST_CODE_PERMISSIONS = 1004

    // ============================================================
    // Google Maps
    // ============================================================
    const val DEFAULT_ZOOM = 12f
    const val DEFAULT_SEARCH_RADIUS_KM = 10.0
    const val MIN_SEARCH_RADIUS_KM = 1.0
    const val MAX_SEARCH_RADIUS_KM = 50.0

    // ============================================================
    // Pagination
    // ============================================================
    const val PAGE_SIZE = 20
    const val INITIAL_LOAD_SIZE = 20
    const val MAX_ITEMS_PER_PAGE = 50

    // ============================================================
    // Date/Time Formats
    // ============================================================
    const val DATE_FORMAT = "MMM dd, yyyy"
    const val TIME_FORMAT = "hh:mm a"
    const val DATETIME_FORMAT = "MMM dd, yyyy hh:mm a"
    const val DATE_FORMAT_FULL = "EEEE, MMMM dd, yyyy"
    const val TIME_FORMAT_24H = "HH:mm"

    // ============================================================
    // Validation
    // ============================================================
    const val MIN_PASSWORD_LENGTH = 6
    const val MAX_PASSWORD_LENGTH = 128
    const val MIN_NAME_LENGTH = 2
    const val MAX_NAME_LENGTH = 50
    const val MIN_PET_AGE = 0
    const val MAX_PET_AGE = 30
    const val MIN_EXPERIENCE_YEARS = 0
    const val MAX_EXPERIENCE_YEARS = 50
    const val MIN_PRICE_PER_HOUR = 5.0
    const val MAX_PRICE_PER_HOUR = 500.0
    const val MIN_REVIEW_COMMENT_LENGTH = 10
    const val MAX_REVIEW_COMMENT_LENGTH = 500

    // ============================================================
    // Notification Channels
    // ============================================================
    const val CHANNEL_ID_BOOKING = "booking_channel"
    const val CHANNEL_ID_REMINDER = "reminder_channel"
    const val CHANNEL_ID_MESSAGES = "messages_channel"
    const val CHANNEL_NAME_BOOKING = "Booking Notifications"
    const val CHANNEL_NAME_REMINDER = "Reminder Notifications"
    const val CHANNEL_NAME_MESSAGES = "Messages"
    const val CHANNEL_DESCRIPTION_BOOKING = "Notifications for booking updates"
    const val CHANNEL_DESCRIPTION_REMINDER = "Appointment reminders"
    const val CHANNEL_DESCRIPTION_MESSAGES = "Chat messages"

    // ============================================================
    // Days of Week
    // ============================================================
    val DAYS_OF_WEEK = listOf(
        "Monday",
        "Tuesday",
        "Wednesday",
        "Thursday",
        "Friday",
        "Saturday",
        "Sunday"
    )

    // ============================================================
    // Error Messages
    // ============================================================
    const val ERROR_NETWORK = "Network error. Please check your connection."
    const val ERROR_UNKNOWN = "An unknown error occurred. Please try again."
    const val ERROR_UNAUTHORIZED = "You are not authorized to perform this action."
    const val ERROR_NOT_FOUND = "The requested item was not found."
    const val ERROR_TIMEOUT = "Request timed out. Please try again."
    const val ERROR_NO_INTERNET = "No internet connection. Please check your network."

    // ============================================================
    // Success Messages
    // ============================================================
    const val SUCCESS_PET_ADDED = "Pet added successfully!"
    const val SUCCESS_PET_UPDATED = "Pet updated successfully!"
    const val SUCCESS_PET_DELETED = "Pet deleted successfully!"
    const val SUCCESS_BOOKING_CREATED = "Booking request sent!"
    const val SUCCESS_BOOKING_CANCELLED = "Booking cancelled."
    const val SUCCESS_PROFILE_UPDATED = "Profile updated successfully!"
    const val SUCCESS_REVIEW_ADDED = "Review posted successfully!"

    // ============================================================
    // Cache
    // ============================================================
    const val CACHE_VALIDITY_MS = 5 * 60 * 1000L // 5 minutes
    const val MAX_CACHE_SIZE = 100
}