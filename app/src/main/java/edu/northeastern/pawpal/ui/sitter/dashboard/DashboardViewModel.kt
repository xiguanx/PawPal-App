package edu.northeastern.pawpal.ui.sitter.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.northeastern.pawpal.data.model.Appointment
import edu.northeastern.pawpal.data.model.AppointmentStatus
import edu.northeastern.pawpal.data.model.UserRole
import edu.northeastern.pawpal.domain.usecase.appointment.GetAppointmentsUseCase
import edu.northeastern.pawpal.domain.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Date

class DashboardViewModel(
    private val getAppointmentsUseCase: GetAppointmentsUseCase
) : ViewModel() {

    private val _dashboardData = MutableStateFlow(DashboardData())
    val dashboardData: StateFlow<DashboardData> = _dashboardData.asStateFlow()

    private val _appointmentsState = MutableStateFlow<Resource<List<Appointment>>?>(null)
    val appointmentsState: StateFlow<Resource<List<Appointment>>?> = _appointmentsState.asStateFlow()

    fun loadDashboard(sitterId: String) {
        _appointmentsState.value = Resource.Loading
        viewModelScope.launch {
            when (val result = getAppointmentsUseCase(sitterId, UserRole.SITTER)) {
                is Resource.Success -> {
                    val appointments = result.data
                    _appointmentsState.value = Resource.Success(appointments)

                    // Calculate dashboard statistics
                    val today = Calendar.getInstance().apply {
                        set(Calendar.HOUR_OF_DAY, 0)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }.time

                    val tomorrow = Calendar.getInstance().apply {
                        add(Calendar.DAY_OF_YEAR, 1)
                        set(Calendar.HOUR_OF_DAY, 0)
                        set(Calendar.MINUTE, 0)
                        set(Calendar.SECOND, 0)
                        set(Calendar.MILLISECOND, 0)
                    }.time

                    val nextWeek = Calendar.getInstance().apply {
                        add(Calendar.DAY_OF_YEAR, 7)
                    }.time

                    val pendingRequests = appointments.count { it.status == AppointmentStatus.PENDING }

                    val todayAppointments = appointments.filter {
                        it.startTime.toDate() >= today && it.startTime.toDate() < tomorrow &&
                                it.status == AppointmentStatus.CONFIRMED
                    }

                    val upcomingAppointments = appointments.filter {
                        it.startTime.toDate() > tomorrow && it.startTime.toDate() <= nextWeek &&
                                it.status == AppointmentStatus.CONFIRMED
                    }

                    val completedThisMonth = appointments.count {
                        val appointmentDate = Calendar.getInstance().apply {
                            time = it.startTime.toDate()
                        }
                        val now = Calendar.getInstance()
                        appointmentDate.get(Calendar.MONTH) == now.get(Calendar.MONTH) &&
                                appointmentDate.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                                it.status == AppointmentStatus.COMPLETED
                    }

                    val totalEarningsThisMonth = appointments
                        .filter {
                            val appointmentDate = Calendar.getInstance().apply {
                                time = it.startTime.toDate()
                            }
                            val now = Calendar.getInstance()
                            appointmentDate.get(Calendar.MONTH) == now.get(Calendar.MONTH) &&
                                    appointmentDate.get(Calendar.YEAR) == now.get(Calendar.YEAR) &&
                                    it.status == AppointmentStatus.COMPLETED
                        }
                        .sumOf { it.totalPrice }

                    _dashboardData.value = DashboardData(
                        pendingRequests = pendingRequests,
                        todayAppointments = todayAppointments,
                        upcomingAppointments = upcomingAppointments,
                        completedThisMonth = completedThisMonth,
                        totalEarningsThisMonth = totalEarningsThisMonth
                    )
                }
                is Resource.Error -> {
                    _appointmentsState.value = Resource.Error(result.message)
                }
                else -> {}
            }
        }
    }

    data class DashboardData(
        val pendingRequests: Int = 0,
        val todayAppointments: List<Appointment> = emptyList(),
        val upcomingAppointments: List<Appointment> = emptyList(),
        val completedThisMonth: Int = 0,
        val totalEarningsThisMonth: Double = 0.0
    )
}