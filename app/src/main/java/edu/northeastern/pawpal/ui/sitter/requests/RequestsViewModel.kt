package edu.northeastern.pawpal.ui.sitter.requests

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.northeastern.pawpal.data.model.Appointment
import edu.northeastern.pawpal.data.model.AppointmentStatus
import edu.northeastern.pawpal.domain.repository.IAppointmentRepository
import edu.northeastern.pawpal.domain.repository.INotificationRepository
import edu.northeastern.pawpal.domain.usecase.appointment.UpdateAppointmentStatusUseCase
import edu.northeastern.pawpal.domain.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RequestsViewModel(
    private val appointmentRepository: IAppointmentRepository,
    private val updateAppointmentStatusUseCase: UpdateAppointmentStatusUseCase,
    private val notificationRepository: INotificationRepository
) : ViewModel() {

    private val _requestsState = MutableStateFlow<Resource<List<Appointment>>?>(null)
    val requestsState: StateFlow<Resource<List<Appointment>>?> = _requestsState.asStateFlow()

    private val _updateState = MutableStateFlow<Resource<Unit>?>(null)
    val updateState: StateFlow<Resource<Unit>?> = _updateState.asStateFlow()

    fun loadPendingRequests(sitterId: String) {
        _requestsState.value = Resource.Loading
        viewModelScope.launch {
            _requestsState.value = appointmentRepository.getSitterPendingRequests(sitterId)
        }
    }

    fun acceptRequest(appointmentId: String, sitterId: String) {
        _updateState.value = Resource.Loading
        viewModelScope.launch {
            when (val result = updateAppointmentStatusUseCase(appointmentId, AppointmentStatus.CONFIRMED)) {
                is Resource.Success -> {
                    _updateState.value = Resource.Success(Unit)
                    loadPendingRequests(sitterId)
                }
                is Resource.Error -> {
                    _updateState.value = Resource.Error(result.message)
                }
                else -> {}
            }
        }
    }

    fun rejectRequest(appointmentId: String, sitterId: String) {
        _updateState.value = Resource.Loading
        viewModelScope.launch {
            when (val result = updateAppointmentStatusUseCase(appointmentId, AppointmentStatus.REJECTED)) {
                is Resource.Success -> {
                    _updateState.value = Resource.Success(Unit)
                    loadPendingRequests(sitterId)
                }
                is Resource.Error -> {
                    _updateState.value = Resource.Error(result.message)
                }
                else -> {}
            }
        }
    }

    fun resetUpdateState() {
        _updateState.value = null
    }
}