package edu.northeastern.pawpal.ui.sitter.schedule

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

class ScheduleViewModel(
    private val getAppointmentsUseCase: GetAppointmentsUseCase
) : ViewModel() {

    private val _scheduleState = MutableStateFlow<Resource<Map<Date, List<Appointment>>>?>(null)
    val scheduleState: StateFlow<Resource<Map<Date, List<Appointment>>>?> = _scheduleState.asStateFlow()

    private val _selectedDate = MutableStateFlow(Calendar.getInstance().time)
    val selectedDate: StateFlow<Date> = _selectedDate.asStateFlow()

    private val _appointmentsForSelectedDate = MutableStateFlow<List<Appointment>>(emptyList())
    val appointmentsForSelectedDate: StateFlow<List<Appointment>> = _appointmentsForSelectedDate.asStateFlow()

    fun loadSchedule(sitterId: String) {
        _scheduleState.value = Resource.Loading
        viewModelScope.launch {
            when (val result = getAppointmentsUseCase(sitterId, UserRole.SITTER)) {
                is Resource.Success -> {
                    val appointments = result.data.filter {
                        it.status == AppointmentStatus.CONFIRMED ||
                                it.status == AppointmentStatus.IN_PROGRESS
                    }

                    // Group appointments by date
                    val grouped = appointments.groupBy { appointment ->
                        Calendar.getInstance().apply {
                            time = appointment.startTime.toDate()
                            set(Calendar.HOUR_OF_DAY, 0)
                            set(Calendar.MINUTE, 0)
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }.time
                    }

                    _scheduleState.value = Resource.Success(grouped)
                    updateAppointmentsForSelectedDate(grouped)
                }
                is Resource.Error -> {
                    _scheduleState.value = Resource.Error(result.message)
                }
                else -> {}
            }
        }
    }

    fun selectDate(date: Date) {
        _selectedDate.value = date
        val schedule = (_scheduleState.value as? Resource.Success)?.data
        if (schedule != null) {
            updateAppointmentsForSelectedDate(schedule)
        }
    }

    private fun updateAppointmentsForSelectedDate(schedule: Map<Date, List<Appointment>>) {
        val normalizedDate = Calendar.getInstance().apply {
            time = _selectedDate.value
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.time

        _appointmentsForSelectedDate.value = schedule[normalizedDate] ?: emptyList()
    }
}