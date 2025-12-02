package edu.northeastern.pawpal.domain.usecase.appointment

import edu.northeastern.pawpal.domain.repository.IAppointmentRepository
import edu.northeastern.pawpal.domain.util.Resource

class CancelAppointmentUseCase(
    private val appointmentRepository: IAppointmentRepository
) {
    suspend operator fun invoke(appointmentId: String): Resource<Unit> {
        if (appointmentId.isBlank()) {
            return Resource.Error("Appointment ID is required")
        }
        return appointmentRepository.cancelAppointment(appointmentId)
    }
}