package edu.northeastern.pawpal.domain.usecase.review

import edu.northeastern.pawpal.data.model.AppointmentStatus
import edu.northeastern.pawpal.domain.repository.IAppointmentRepository
import edu.northeastern.pawpal.domain.repository.IReviewRepository
import edu.northeastern.pawpal.domain.util.Resource

class CanReviewAppointmentUseCase(
    private val appointmentRepository: IAppointmentRepository,
    private val reviewRepository: IReviewRepository
) {
    suspend operator fun invoke(appointmentId: String, ownerId: String): Resource<Boolean> {
        if (appointmentId.isBlank()) {
            return Resource.Error("Appointment ID is required")
        }
        if (ownerId.isBlank()) {
            return Resource.Error("Owner ID is required")
        }

        // Check if appointment is completed
        when (val appointmentResult = appointmentRepository.getAppointment(appointmentId)) {
            is Resource.Success -> {
                val appointment = appointmentResult.data
                if (appointment.status != AppointmentStatus.COMPLETED) {
                    return Resource.Success(false)
                }
                if (appointment.ownerId != ownerId) {
                    return Resource.Success(false)
                }
            }
            is Resource.Error -> return Resource.Error(appointmentResult.message)
            is Resource.Loading -> return Resource.Loading
        }

        // Check if already reviewed
        return reviewRepository.hasUserReviewedAppointment(appointmentId, ownerId)
            .let { result ->
                when (result) {
                    is Resource.Success -> Resource.Success(!result.data)
                    is Resource.Error -> result
                    is Resource.Loading -> result
                }
            }
    }
}