package edu.northeastern.pawpal.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.messaging.FirebaseMessaging
import edu.northeastern.pawpal.data.model.Notification
import edu.northeastern.pawpal.domain.repository.INotificationRepository
import edu.northeastern.pawpal.domain.util.Resource
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class NotificationRepositoryImpl(
    private val firestore: FirebaseFirestore,
    private val messaging: FirebaseMessaging
) : INotificationRepository {

    private val notificationsCollection = firestore.collection("notifications")

    override suspend fun createNotification(notification: Notification): Resource<String> {
        return try {
            val docRef = notificationsCollection.add(notification).await()
            Resource.Success(docRef.id)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to create notification")
        }
    }

    override suspend fun getUserNotifications(userId: String): Resource<List<Notification>> {
        return try {
            val snapshot = notificationsCollection
                .whereEqualTo("userId", userId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(50)
                .get()
                .await()

            val notifications = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Notification::class.java)?.copy(id = doc.id)
            }
            Resource.Success(notifications)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to fetch notifications")
        }
    }

    override fun observeNotifications(userId: String): Flow<Resource<List<Notification>>> = callbackFlow {
        val registration = notificationsCollection
            .whereEqualTo("userId", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(50)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error(error.message ?: "Failed to observe notifications"))
                    return@addSnapshotListener
                }

                snapshot?.let {
                    val notifications = it.documents.mapNotNull { doc ->
                        doc.toObject(Notification::class.java)?.copy(id = doc.id)
                    }
                    trySend(Resource.Success(notifications))
                }
            }

        awaitClose { registration.remove() }
    }

    override suspend fun markAsRead(notificationId: String): Resource<Unit> {
        return try {
            notificationsCollection.document(notificationId)
                .update("isRead", true)
                .await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to mark as read")
        }
    }

    override suspend fun markAllAsRead(userId: String): Resource<Unit> {
        return try {
            val snapshot = notificationsCollection
                .whereEqualTo("userId", userId)
                .whereEqualTo("isRead", false)
                .get()
                .await()

            val batch = firestore.batch()
            snapshot.documents.forEach { doc ->
                batch.update(doc.reference, "isRead", true)
            }
            batch.commit().await()

            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to mark all as read")
        }
    }

    override suspend fun deleteNotification(notificationId: String): Resource<Unit> {
        return try {
            notificationsCollection.document(notificationId).delete().await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to delete notification")
        }
    }

    override suspend fun getUnreadCount(userId: String): Resource<Int> {
        return try {
            val snapshot = notificationsCollection
                .whereEqualTo("userId", userId)
                .whereEqualTo("isRead", false)
                .get()
                .await()

            Resource.Success(snapshot.size())
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to get unread count")
        }
    }

    override suspend fun getFcmToken(): Resource<String> {
        return try {
            val token = messaging.token.await()
            Resource.Success(token)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to get FCM token")
        }
    }
}