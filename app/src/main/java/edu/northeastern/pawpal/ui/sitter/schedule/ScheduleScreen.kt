package edu.northeastern.pawpal.ui.sitter.schedule

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import edu.northeastern.pawpal.data.model.Appointment
import edu.northeastern.pawpal.domain.util.Resource
import edu.northeastern.pawpal.ui.common.components.LoadingScreen
import edu.northeastern.pawpal.util.DateTimeUtil
import org.koin.androidx.compose.koinViewModel
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(
    viewModel: ScheduleViewModel = koinViewModel()
) {
    val scheduleState by viewModel.scheduleState.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val appointmentsForSelectedDate by viewModel.appointmentsForSelectedDate.collectAsState()
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    LaunchedEffect(Unit) {
        viewModel.loadSchedule(currentUserId)
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Schedule") })
        }
    ) { paddingValues ->
        when (scheduleState) {
            is Resource.Loading -> LoadingScreen()
            is Resource.Success -> {
                ScheduleContent(
                    selectedDate = selectedDate,
                    appointments = appointmentsForSelectedDate,
                    onDateSelected = { date -> viewModel.selectDate(date) },
                    modifier = Modifier.padding(paddingValues)
                )
            }
            is Resource.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        (scheduleState as Resource.Error).message,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            else -> {}
        }
    }
}

@Composable
fun ScheduleContent(
    selectedDate: Date,
    appointments: List<Appointment>,
    onDateSelected: (Date) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // Date selector
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = DateTimeUtil.formatDate(selectedDate, "EEEE, MMM dd, yyyy"),
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "${appointments.size} appointment${if (appointments.size != 1) "s" else ""}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Appointments list
        if (appointments.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No appointments for this day",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(appointments.sortedBy { it.startTime }) { appointment ->
                    ScheduleAppointmentCard(appointment)
                }
            }
        }
    }
}

@Composable
fun ScheduleAppointmentCard(appointment: Appointment) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Time column
            Column(
                modifier = Modifier.width(80.dp)
            ) {
                Text(
                    text = DateTimeUtil.formatTime(appointment.startTime),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = DateTimeUtil.formatTime(appointment.endTime),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Details column
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = appointment.ownerName,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = appointment.serviceType.displayName,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "$${String.format("%.2f", appointment.totalPrice)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}