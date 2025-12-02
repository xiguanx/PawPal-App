package edu.northeastern.pawpal.domain.usecase.review

import edu.northeastern.pawpal.data.model.Review
import edu.northeastern.pawpal.domain.repository.IReviewRepository
import edu.northeastern.pawpal.domain.util.Resource
import com.google.firebase.Timestamp

class AddReviewUseCase(
    private val reviewRepository: IReviewRepository
) {
    suspend operator fun invoke(
        appointmentId: String,
        ownerId: String,
        ownerName: String,
        ownerPhotoUrl: String,
        sitterId: String,
        rating: Int,
        comment: String
    ): Resource<String> {
        // Validate inputs
        if (appointmentId.isBlank()) {
            return Resource.Error("Appointment ID is required")
        }
        if (ownerId.isBlank()) {
            return Resource.Error("Owner ID is required")
        }
        if (sitterId.isBlank()) {
            return Resource.Error("Sitter ID is required")
        }
        if (rating < 1 || rating > 5) {
            return Resource.Error("Rating must be between 1 and 5")
        }
        if (comment.isBlank()) {
            return Resource.Error("Please write a comment")
        }
        if (comment.length < 10) {
            return Resource.Error("Comment must be at least 10 characters")
        }

        // Check if already reviewed
        when (val hasReviewed = reviewRepository.hasUserReviewedAppointment(appointmentId, ownerId)) {
            is Resource.Success -> {
                if (hasReviewed.data) {
                    return Resource.Error("You have already reviewed this appointment")
                }
            }
            is Resource.Error -> return hasReviewed
            is Resource.Loading -> {}
        }

        val review = Review(
            appointmentId = appointmentId,
            ownerId = ownerId,
            ownerName = ownerName,
            ownerPhotoUrl = ownerPhotoUrl,
            sitterId = sitterId,
            rating = rating,
            comment = comment,
            createdAt = Timestamp.now()
        )

        return reviewRepository.addReview(review)
    }
}