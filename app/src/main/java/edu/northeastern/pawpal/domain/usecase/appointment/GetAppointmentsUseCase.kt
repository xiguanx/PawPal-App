package edu.northeastern.pawpal.domain.usecase.appointment

import edu.northeastern.pawpal.data.model.Appointment
import edu.northeastern.pawpal.data.model.UserRole
import edu.northeastern.pawpal.domain.repository.IAppointmentRepository
import edu.northeastern.pawpal.domain.util.Resource

class GetAppointmentsUseCase(
    private val appointmentRepository: IAppointmentRepository
) {
    suspend operator fun invoke(userId: String, role: UserRole): Resource<List<Appointment>> {
        if (userId.isBlank()) {
            return Resource.Error("User ID is required")
        }

        return when (role) {
            UserRole.OWNER -> appointmentRepository.getOwnerAppointments(userId)
            UserRole.SITTER -> appointmentRepository.getSitterAppointments(userId)
            UserRole.BOTH -> {
                // Get both owner and sitter appointments
                val ownerResult = appointmentRepository.getOwnerAppointments(userId)
                val sitterResult = appointmentRepository.getSitterAppointments(userId)

                if (ownerResult is Resource.Success && sitterResult is Resource.Success) {
                    val combinedList = (ownerResult.data + sitterResult.data)
                        .distinctBy { it.id }
                        .sortedByDescending { it.startTime }
                    Resource.Success(combinedList)
                } else {
                    Resource.Error("Failed to fetch appointments")
                }
            }
        }
    }
}