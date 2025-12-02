package edu.northeastern.pawpal.domain.usecase.appointment

import edu.northeastern.pawpal.data.model.Appointment
import edu.northeastern.pawpal.domain.repository.IAppointmentRepository
import edu.northeastern.pawpal.domain.util.Resource

class GetSitterPendingRequestsUseCase(
    private val appointmentRepository: IAppointmentRepository
) {
    suspend operator fun invoke(sitterId: String): Resource<List<Appointment>> {
        if (sitterId.isBlank()) {
            return Resource.Error("Sitter ID is required")
        }
        return appointmentRepository.getSitterPendingRequests(sitterId)
    }
}