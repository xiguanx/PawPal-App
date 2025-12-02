package edu.northeastern.pawpal.data.repository

import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import edu.northeastern.pawpal.data.model.Appointment
import edu.northeastern.pawpal.data.model.AppointmentStatus
import edu.northeastern.pawpal.domain.repository.IAppointmentRepository
import edu.northeastern.pawpal.domain.util.Resource
import kotlinx.coroutines.tasks.await

class AppointmentRepositoryImpl (
    private val firestore: FirebaseFirestore
) : IAppointmentRepository {

    private val appointmentsCollection = firestore.collection("appointments")

    override suspend fun createAppointment(appointment: Appointment): Resource<String> {
        return try {
            val docRef = appointmentsCollection.add(appointment).await()
            Resource.Success(docRef.id)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to create appointment")
        }
    }

    override suspend fun getAppointment(appointmentId: String): Resource<Appointment> {
        return try {
            val snapshot = appointmentsCollection.document(appointmentId).get().await()
            val appointment = snapshot.toObject(Appointment::class.java)
            appointment?.let {
                Resource.Success(it.copy(id = snapshot.id))
            } ?: Resource.Error("Appointment not found")
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to fetch appointment")
        }
    }

    override suspend fun getOwnerAppointments(ownerId: String): Resource<List<Appointment>> {
        return try {
            val snapshot = appointmentsCollection
                .whereEqualTo("ownerId", ownerId)
                .orderBy("startTime", Query.Direction.DESCENDING)
                .get()
                .await()

            val appointments = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Appointment::class.java)?.copy(id = doc.id)
            }
            Resource.Success(appointments)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to fetch appointments")
        }
    }

    override suspend fun getSitterAppointments(sitterId: String): Resource<List<Appointment>> {
        return try {
            val snapshot = appointmentsCollection
                .whereEqualTo("sitterId", sitterId)
                .orderBy("startTime", Query.Direction.DESCENDING)
                .get()
                .await()

            val appointments = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Appointment::class.java)?.copy(id = doc.id)
            }
            Resource.Success(appointments)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to fetch appointments")
        }
    }

    override suspend fun updateAppointmentStatus(
        appointmentId: String,
        status: AppointmentStatus
    ): Resource<Unit> {
        return try {
            appointmentsCollection.document(appointmentId).update(
                mapOf(
                    "status" to status.name,
                    "updatedAt" to Timestamp.now()
                )
            ).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to update appointment")
        }
    }

    override suspend fun cancelAppointment(appointmentId: String): Resource<Unit> {
        return updateAppointmentStatus(appointmentId, AppointmentStatus.CANCELLED)
    }

    override suspend fun getSitterPendingRequests(sitterId: String): Resource<List<Appointment>> {
        return try {
            val snapshot = appointmentsCollection
                .whereEqualTo("sitterId", sitterId)
                .whereEqualTo("status", AppointmentStatus.PENDING.name)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()

            val appointments = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Appointment::class.java)?.copy(id = doc.id)
            }
            Resource.Success(appointments)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to fetch pending requests")
        }
    }
}