package edu.northeastern.pawpal.util

import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.*

object DateTimeUtil {

    /**
     * Format Timestamp to date string
     */
    fun formatDate(timestamp: Timestamp, format: String = Constants.DATE_FORMAT): String {
        return try {
            val sdf = SimpleDateFormat(format, Locale.getDefault())
            sdf.format(timestamp.toDate())
        } catch (e: Exception) {
            "Invalid Date"
        }
    }

    /**
     * Format Date to string
     */
    fun formatDate(date: Date, format: String = Constants.DATE_FORMAT): String {
        return try {
            val sdf = SimpleDateFormat(format, Locale.getDefault())
            sdf.format(date)
        } catch (e: Exception) {
            "Invalid Date"
        }
    }

    /**
     * Format time only
     */
    fun formatTime(timestamp: Timestamp): String {
        return try {
            val sdf = SimpleDateFormat(Constants.TIME_FORMAT, Locale.getDefault())
            sdf.format(timestamp.toDate())
        } catch (e: Exception) {
            "Invalid Time"
        }
    }

    /**
     * Format date and time
     */
    fun formatDateTime(timestamp: Timestamp): String {
        return try {
            val sdf = SimpleDateFormat(Constants.DATETIME_FORMAT, Locale.getDefault())
            sdf.format(timestamp.toDate())
        } catch (e: Exception) {
            "Invalid DateTime"
        }
    }

    /**
     * Get relative time (e.g., "2h ago", "Just now")
     */
    fun getRelativeTime(timestamp: Timestamp): String {
        val now = System.currentTimeMillis()
        val time = timestamp.toDate().time
        val diff = now - time

        return when {
            diff < 0 -> "Just now"
            diff < 60000 -> "Just now"
            diff < 3600000 -> "${diff / 60000}m ago"
            diff < 86400000 -> "${diff / 3600000}h ago"
            diff < 604800000 -> "${diff / 86400000}d ago"
            diff < 2592000000 -> "${diff / 604800000}w ago"
            else -> formatDate(timestamp)
        }
    }

    /**
     * Calculate duration between two timestamps
     */
    fun calculateDuration(start: Timestamp, end: Timestamp): String {
        val duration = end.toDate().time - start.toDate().time
        val hours = duration / 3600000
        val minutes = (duration % 3600000) / 60000

        return when {
            hours == 0L && minutes == 0L -> "0m"
            hours == 0L -> "${minutes}m"
            minutes == 0L -> "${hours}h"
            else -> "${hours}h ${minutes}m"
        }
    }

    /**
     * Check if two dates are on the same day
     */
    fun isSameDay(date1: Date, date2: Date): Boolean {
        val cal1 = Calendar.getInstance().apply { time = date1 }
        val cal2 = Calendar.getInstance().apply { time = date2 }

        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    /**
     * Check if date is today
     */
    fun isToday(date: Date): Boolean {
        return isSameDay(date, Date())
    }

    /**
     * Check if date is tomorrow
     */
    fun isTomorrow(date: Date): Boolean {
        val tomorrow = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
        }.time
        return isSameDay(date, tomorrow)
    }

    /**
     * Check if date is in the past
     */
    fun isPast(date: Date): Boolean {
        return date.before(Date())
    }

    /**
     * Check if date is in the future
     */
    fun isFuture(date: Date): Boolean {
        return date.after(Date())
    }

    /**
     * Get start of day
     */
    fun getStartOfDay(date: Date): Date {
        return Calendar.getInstance().apply {
            time = date
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.time
    }

    /**
     * Get end of day
     */
    fun getEndOfDay(date: Date): Date {
        return Calendar.getInstance().apply {
            time = date
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }.time
    }

    /**
     * Add days to date
     */
    fun addDays(date: Date, days: Int): Date {
        return Calendar.getInstance().apply {
            time = date
            add(Calendar.DAY_OF_YEAR, days)
        }.time
    }

    /**
     * Add hours to date
     */
    fun addHours(date: Date, hours: Int): Date {
        return Calendar.getInstance().apply {
            time = date
            add(Calendar.HOUR_OF_DAY, hours)
        }.time
    }
}