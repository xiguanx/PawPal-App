package edu.northeastern.pawpal.ui.owner.appointments

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import edu.northeastern.pawpal.data.model.Appointment
import edu.northeastern.pawpal.domain.util.Resource
import edu.northeastern.pawpal.ui.common.components.AppointmentCard
import edu.northeastern.pawpal.ui.common.components.LoadingScreen
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OwnerAppointmentsScreen(
    viewModel: OwnerAppointmentsViewModel = koinViewModel()
) {
    val appointmentsState by viewModel.appointmentsState.collectAsState()
    val selectedFilter by viewModel.selectedFilter.collectAsState()
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    LaunchedEffect(Unit) {
        viewModel.loadAppointments(currentUserId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Bookings") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Filter Chips
            FilterChipsRow(
                selectedFilter = selectedFilter,
                onFilterSelected = { filter ->
                    viewModel.setFilter(filter)
                }
            )

            // Appointments List
            when (val state = appointmentsState) {
                is Resource.Loading -> {
                    LoadingScreen(message = "Loading your bookings...")
                }
                is Resource.Success -> {
                    if (state.data.isEmpty()) {
                        EmptyAppointmentsScreen()
                    } else {
                        AppointmentList(
                            appointments = state.data,
                            onCancelAppointment = { appointmentId ->
                                viewModel.cancelAppointment(appointmentId, currentUserId)
                            }
                        )
                    }
                }
                is Resource.Error -> {
                    ErrorAppointmentsScreen(
                        message = state.message,
                        onRetry = { viewModel.loadAppointments(currentUserId) }
                    )
                }
                else -> {}
            }
        }
    }
}

@Composable
fun FilterChipsRow(
    selectedFilter: OwnerAppointmentsViewModel.AppointmentFilter,
    onFilterSelected: (OwnerAppointmentsViewModel.AppointmentFilter) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()) // ← 关键修复！允许水平滚动
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OwnerAppointmentsViewModel.AppointmentFilter.values().forEach { filter ->
            FilterChip(
                selected = selectedFilter == filter,
                onClick = { onFilterSelected(filter) },
                label = {
                    Text(
                        when (filter) {
                            OwnerAppointmentsViewModel.AppointmentFilter.ALL -> "All"
                            OwnerAppointmentsViewModel.AppointmentFilter.UPCOMING -> "Upcoming"
                            OwnerAppointmentsViewModel.AppointmentFilter.PENDING -> "Pending"
                            OwnerAppointmentsViewModel.AppointmentFilter.COMPLETED -> "Completed"
                            OwnerAppointmentsViewModel.AppointmentFilter.CANCELLED -> "Cancelled"
                        }
                    )
                }
            )
        }
    }
}

@Composable
fun AppointmentList(
    appointments: List<Appointment>,
    onCancelAppointment: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(appointments) { appointment ->
            AppointmentCard(
                appointment = appointment,
                onCancelClick = { onCancelAppointment(appointment.id) },
                showSitterInfo = true
            )
        }
    }
}

@Composable
fun EmptyAppointmentsScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Icon(
                Icons.Default.CalendarToday,
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "No bookings yet",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Start by searching for pet sitters",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ErrorAppointmentsScreen(
    message: String,
    onRetry: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Text(
                text = "Error",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = onRetry) {
                Text("Retry")
            }
        }
    }
}