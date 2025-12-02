package edu.northeastern.pawpal.domain.repository

import edu.northeastern.pawpal.data.model.Review
import edu.northeastern.pawpal.domain.util.Resource

interface IReviewRepository {
    suspend fun addReview(review: Review): Resource<String>
    suspend fun getReviewsForSitter(sitterId: String): Resource<List<Review>>
    suspend fun getReviewByAppointment(appointmentId: String): Resource<Review?>
    suspend fun hasUserReviewedAppointment(appointmentId: String, ownerId: String): Resource<Boolean>
}