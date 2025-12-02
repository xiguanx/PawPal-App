package edu.northeastern.pawpal.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import edu.northeastern.pawpal.data.model.Review
import edu.northeastern.pawpal.domain.repository.IReviewRepository
import edu.northeastern.pawpal.domain.util.Resource
import kotlinx.coroutines.tasks.await

class ReviewRepositoryImpl (
    private val firestore: FirebaseFirestore
) : IReviewRepository {

    private val reviewsCollection = firestore.collection("reviews")
    private val usersCollection = firestore.collection("users")

    override suspend fun addReview(review: Review): Resource<String> {
        return try {
            val batch = firestore.batch()

            val reviewRef = reviewsCollection.document()
            batch.set(reviewRef, review)

            val sitterRef = usersCollection.document(review.sitterId)
            val sitterSnapshot = sitterRef.get().await()
            val currentRating = sitterSnapshot.getDouble("sitterProfile.rating") ?: 0.0
            val currentReviews = sitterSnapshot.getLong("sitterProfile.totalReviews")?.toInt() ?: 0

            val newTotalReviews = currentReviews + 1
            val newRating = ((currentRating * currentReviews) + review.rating) / newTotalReviews

            batch.update(sitterRef, mapOf(
                "sitterProfile.rating" to newRating,
                "sitterProfile.totalReviews" to newTotalReviews
            ))

            batch.commit().await()
            Resource.Success(reviewRef.id)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to add review")
        }
    }

    override suspend fun getReviewsForSitter(sitterId: String): Resource<List<Review>> {
        return try {
            val snapshot = reviewsCollection
                .whereEqualTo("sitterId", sitterId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()

            val reviews = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Review::class.java)?.copy(id = doc.id)
            }
            Resource.Success(reviews)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to fetch reviews")
        }
    }

    override suspend fun getReviewByAppointment(appointmentId: String): Resource<Review?> {
        return try {
            val snapshot = reviewsCollection
                .whereEqualTo("appointmentId", appointmentId)
                .limit(1)
                .get()
                .await()

            val review = snapshot.documents.firstOrNull()?.let { doc ->
                doc.toObject(Review::class.java)?.copy(id = doc.id)
            }
            Resource.Success(review)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to fetch review")
        }
    }

    override suspend fun hasUserReviewedAppointment(
        appointmentId: String,
        ownerId: String
    ): Resource<Boolean> {
        return try {
            val snapshot = reviewsCollection
                .whereEqualTo("appointmentId", appointmentId)
                .whereEqualTo("ownerId", ownerId)
                .limit(1)
                .get()
                .await()

            Resource.Success(!snapshot.isEmpty)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to check review status")
        }
    }
}