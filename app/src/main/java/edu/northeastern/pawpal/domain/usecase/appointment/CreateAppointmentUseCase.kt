package edu.northeastern.pawpal.domain.usecase.appointment

import edu.northeastern.pawpal.data.model.Appointment
import edu.northeastern.pawpal.data.model.AppointmentLocation
import edu.northeastern.pawpal.data.model.AppointmentStatus
import edu.northeastern.pawpal.data.model.ServiceType
import edu.northeastern.pawpal.domain.repository.IAppointmentRepository
import edu.northeastern.pawpal.domain.util.Resource
import java.util.Date
import com.google.firebase.Timestamp

class CreateAppointmentUseCase(
    private val appointmentRepository: IAppointmentRepository
) {
    suspend operator fun invoke(
        ownerId: String,
        ownerName: String,
        sitterId: String,
        sitterName: String,
        petIds: List<String>,
        serviceType: ServiceType,
        startTime: Timestamp,
        endTime: Timestamp,
        totalPrice: Double,
        notes: String,
        location: AppointmentLocation
    ): Resource<String> {
        // Validate inputs
        if (ownerId.isBlank()) {
            return Resource.Error("Owner ID is required")
        }
        if (sitterId.isBlank()) {
            return Resource.Error("Sitter ID is required")
        }
        if (petIds.isEmpty()) {
            return Resource.Error("Please select at least one pet")
        }
        if (startTime.toDate().before(Date())) {
            return Resource.Error("Start time cannot be in the past")
        }
        if (endTime.toDate().before(startTime.toDate()) || endTime.toDate().equals(startTime.toDate())) {
            return Resource.Error("End time must be after start time")
        }
        if (totalPrice <= 0) {
            return Resource.Error("Invalid price")
        }

        val appointment = Appointment(
            ownerId = ownerId,
            ownerName = ownerName,
            sitterId = sitterId,
            sitterName = sitterName,
            petIds = petIds,
            serviceType = serviceType,
            startTime = startTime,
            endTime = endTime,
            status = AppointmentStatus.PENDING,
            totalPrice = totalPrice,
            notes = notes,
            createdAt = Timestamp.now(),
            updatedAt = Timestamp.now(),
            location = location
        )

        return appointmentRepository.createAppointment(appointment)
    }
}