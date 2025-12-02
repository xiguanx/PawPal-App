package edu.northeastern.pawpal.ui.sitter.requests

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequestsScreen(
    viewModel: RequestsViewModel = koinViewModel()
) {
    val requestsState by viewModel.requestsState.collectAsState()
    val updateState by viewModel.updateState.collectAsState()
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    LaunchedEffect(Unit) {
        viewModel.loadPendingRequests(currentUserId)
    }

    LaunchedEffect(updateState) {
        if (updateState is Resource.Success) {
            viewModel.resetUpdateState()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Booking Requests") })
        }
    ) { paddingValues ->
        when (val state = requestsState) {
            is Resource.Loading -> LoadingScreen()
            is Resource.Success -> {
                if (state.data.isEmpty()) {
                    EmptyRequestsScreen()
                } else {
                    RequestsList(
                        requests = state.data,
                        onAccept = { appointmentId ->
                            viewModel.acceptRequest(appointmentId, currentUserId)
                        },
                        onReject = { appointmentId ->
                            viewModel.rejectRequest(appointmentId, currentUserId)
                        },
                        isUpdating = updateState is Resource.Loading,
                        modifier = Modifier.padding(paddingValues)
                    )
                }
            }
            is Resource.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(state.message, color = MaterialTheme.colorScheme.error)
                }
            }
            else -> {}
        }
    }
}

@Composable
fun RequestsList(
    requests: List<Appointment>,
    onAccept: (String) -> Unit,
    onReject: (String) -> Unit,
    isUpdating: Boolean,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(requests) { request ->
            RequestCard(
                request = request,
                onAccept = { onAccept(request.id) },
                onReject = { onReject(request.id) },
                isUpdating = isUpdating
            )
        }
    }
}

@Composable
fun RequestCard(
    request: Appointment,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    isUpdating: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = request.ownerName,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Service: ${request.serviceType.displayName}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Date: ${DateTimeUtil.formatDate(request.startTime)}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Time: ${DateTimeUtil.formatTime(request.startTime)} - ${DateTimeUtil.formatTime(request.endTime)}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "Price: $${String.format("%.2f", request.totalPrice)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )

            if (request.notes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Notes: ${request.notes}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onReject,
                    modifier = Modifier.weight(1f),
                    enabled = !isUpdating
                ) {
                    Icon(Icons.Default.Close, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Decline")
                }

                Button(
                    onClick = onAccept,
                    modifier = Modifier.weight(1f),
                    enabled = !isUpdating
                ) {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Accept")
                }
            }
        }
    }
}

@Composable
fun EmptyRequestsScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Default.CheckCircle,
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "No pending requests",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "New requests will appear here",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}