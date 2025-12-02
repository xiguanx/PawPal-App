package edu.northeastern.pawpal.domain.usecase.appointment

import edu.northeastern.pawpal.data.model.AppointmentStatus
import edu.northeastern.pawpal.domain.repository.IAppointmentRepository
import edu.northeastern.pawpal.domain.util.Resource

class UpdateAppointmentStatusUseCase(
    private val appointmentRepository: IAppointmentRepository
) {
    suspend operator fun invoke(
        appointmentId: String,
        status: AppointmentStatus
    ): Resource<Unit> {
        if (appointmentId.isBlank()) {
            return Resource.Error("Appointment ID is required")
        }
        return appointmentRepository.updateAppointmentStatus(appointmentId, status)
    }
}