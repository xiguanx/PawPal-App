package edu.northeastern.pawpal.domain.repository

import edu.northeastern.pawpal.data.model.Notification
import edu.northeastern.pawpal.domain.util.Resource
import kotlinx.coroutines.flow.Flow

interface INotificationRepository {
    suspend fun createNotification(notification: Notification): Resource<String>
    suspend fun getUserNotifications(userId: String): Resource<List<Notification>>
    fun observeNotifications(userId: String): Flow<Resource<List<Notification>>>
    suspend fun markAsRead(notificationId: String): Resource<Unit>
    suspend fun markAllAsRead(userId: String): Resource<Unit>
    suspend fun deleteNotification(notificationId: String): Resource<Unit>
    suspend fun getUnreadCount(userId: String): Resource<Int>
    suspend fun getFcmToken(): Resource<String>
}