package edu.northeastern.pawpal.domain.repository

import edu.northeastern.pawpal.data.model.Appointment
import edu.northeastern.pawpal.data.model.AppointmentStatus
import edu.northeastern.pawpal.domain.util.Resource

interface IAppointmentRepository {
    suspend fun createAppointment(appointment: Appointment): Resource<String>
    suspend fun getAppointment(appointmentId: String): Resource<Appointment>
    suspend fun getOwnerAppointments(ownerId: String): Resource<List<Appointment>>
    suspend fun getSitterAppointments(sitterId: String): Resource<List<Appointment>>
    suspend fun updateAppointmentStatus(appointmentId: String, status: AppointmentStatus): Resource<Unit>
    suspend fun cancelAppointment(appointmentId: String): Resource<Unit>
    suspend fun getSitterPendingRequests(sitterId: String): Resource<List<Appointment>>
}