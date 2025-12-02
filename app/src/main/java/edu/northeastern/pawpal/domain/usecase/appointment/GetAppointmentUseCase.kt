package edu.northeastern.pawpal.domain.usecase.appointment

import edu.northeastern.pawpal.data.model.Appointment
import edu.northeastern.pawpal.domain.repository.IAppointmentRepository
import edu.northeastern.pawpal.domain.util.Resource

class GetAppointmentUseCase(
    private val appointmentRepository: IAppointmentRepository
) {
    suspend operator fun invoke(appointmentId: String): Resource<Appointment> {
        if (appointmentId.isBlank()) {
            return Resource.Error("Appointment ID is required")
        }
        return appointmentRepository.getAppointment(appointmentId)
    }
}