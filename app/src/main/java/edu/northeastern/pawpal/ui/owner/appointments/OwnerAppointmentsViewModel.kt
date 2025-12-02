package edu.northeastern.pawpal.ui.owner.appointments

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.northeastern.pawpal.data.model.Appointment
import edu.northeastern.pawpal.data.model.AppointmentStatus
import edu.northeastern.pawpal.data.model.UserRole
import edu.northeastern.pawpal.domain.usecase.appointment.GetAppointmentsUseCase
import edu.northeastern.pawpal.domain.usecase.appointment.UpdateAppointmentStatusUseCase
import edu.northeastern.pawpal.domain.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class OwnerAppointmentsViewModel(
    private val getAppointmentsUseCase: GetAppointmentsUseCase,
    private val updateAppointmentStatusUseCase: UpdateAppointmentStatusUseCase
) : ViewModel() {

    private val _appointmentsState = MutableStateFlow<Resource<List<Appointment>>?>(null)
    val appointmentsState: StateFlow<Resource<List<Appointment>>?> = _appointmentsState.asStateFlow()

    private val _cancelState = MutableStateFlow<Resource<Unit>?>(null)
    val cancelState: StateFlow<Resource<Unit>?> = _cancelState.asStateFlow()

    private val _selectedFilter = MutableStateFlow(AppointmentFilter.ALL)
    val selectedFilter: StateFlow<AppointmentFilter> = _selectedFilter.asStateFlow()

    private var allAppointments: List<Appointment> = emptyList()

    fun loadAppointments(userId: String) {
        _appointmentsState.value = Resource.Loading
        viewModelScope.launch {
            when (val result = getAppointmentsUseCase(userId, UserRole.OWNER)) {
                is Resource.Success -> {
                    allAppointments = result.data
                    val filtered = filterAppointments(allAppointments, _selectedFilter.value)
                    _appointmentsState.value = Resource.Success(filtered)
                }
                is Resource.Error -> {
                    _appointmentsState.value = Resource.Error(result.message)
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun setFilter(filter: AppointmentFilter) {
        _selectedFilter.value = filter
        val filtered = filterAppointments(allAppointments, filter)
        _appointmentsState.value = Resource.Success(filtered)
    }

    private fun filterAppointments(
        appointments: List<Appointment>,
        filter: AppointmentFilter
    ): List<Appointment> {
        return when (filter) {
            AppointmentFilter.ALL -> appointments
            AppointmentFilter.UPCOMING -> appointments.filter {
                it.status == AppointmentStatus.CONFIRMED ||
                        it.status == AppointmentStatus.PENDING
            }
            AppointmentFilter.PENDING -> appointments.filter {
                it.status == AppointmentStatus.PENDING
            }
            AppointmentFilter.COMPLETED -> appointments.filter {
                it.status == AppointmentStatus.COMPLETED
            }
            AppointmentFilter.CANCELLED -> appointments.filter {
                it.status == AppointmentStatus.CANCELLED ||
                        it.status == AppointmentStatus.REJECTED
            }
        }
    }

    fun cancelAppointment(appointmentId: String, userId: String) {
        _cancelState.value = Resource.Loading
        viewModelScope.launch {
            _cancelState.value = updateAppointmentStatusUseCase(
                appointmentId,
                AppointmentStatus.CANCELLED
            )

            // Reload appointments after cancellation
            if (_cancelState.value is Resource.Success) {
                loadAppointments(userId)
            }
        }
    }

    enum class AppointmentFilter {
        ALL,
        UPCOMING,
        PENDING,
        COMPLETED,
        CANCELLED
    }
}