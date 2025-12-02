package edu.northeastern.pawpal.domain.usecase.review

import edu.northeastern.pawpal.data.model.Review
import edu.northeastern.pawpal.domain.repository.IReviewRepository
import edu.northeastern.pawpal.domain.util.Resource

class GetReviewByAppointmentUseCase(
    private val reviewRepository: IReviewRepository
) {
    suspend operator fun invoke(appointmentId: String): Resource<Review?> {
        if (appointmentId.isBlank()) {
            return Resource.Error("Appointment ID is required")
        }
        return reviewRepository.getReviewByAppointment(appointmentId)
    }
}