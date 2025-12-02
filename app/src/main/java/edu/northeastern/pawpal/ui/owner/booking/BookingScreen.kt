package edu.northeastern.pawpal.ui.owner.booking

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import edu.northeastern.pawpal.data.model.AppointmentLocation
import edu.northeastern.pawpal.data.model.Pet
import edu.northeastern.pawpal.data.model.ServiceType
import edu.northeastern.pawpal.domain.util.Resource
import org.koin.androidx.compose.koinViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    sitterId: String,
    viewModel: BookingViewModel = koinViewModel(),
    onNavigateBack: () -> Unit,
    onBookingSuccess: () -> Unit
) {
    val sitter by viewModel.sitter.collectAsState()
    val pets by viewModel.pets.collectAsState()
    val selectedPets by viewModel.selectedPets.collectAsState()
    val selectedServiceType by viewModel.selectedServiceType.collectAsState()
    val startDate by viewModel.startDate.collectAsState()
    val endDate by viewModel.endDate.collectAsState()
    val notes by viewModel.notes.collectAsState()
    val bookingState by viewModel.bookingState.collectAsState()
    val calculatedPrice by viewModel.calculatedPrice.collectAsState()

    val currentUser = FirebaseAuth.getInstance().currentUser
    val currentUserId = currentUser?.uid ?: ""

    LaunchedEffect(Unit) {
        viewModel.loadSitterDetails(sitterId, currentUserId)
    }

    LaunchedEffect(bookingState) {
        if (bookingState is Resource.Success) {
            onBookingSuccess()
            viewModel.resetBookingState()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Book ${sitter?.name ?: "Sitter"}") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            Surface(
                tonalElevation = 3.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Total:",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "$${String.format("%.2f", calculatedPrice)}",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            val location = AppointmentLocation(
                                address = currentUser?.email ?: "",
                                geoPoint = null
                            )
                            viewModel.createBooking(
                                currentUserId,
                                currentUser?.displayName ?: currentUser?.email ?: "",
                                location
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = bookingState !is Resource.Loading &&
                                selectedPets.isNotEmpty() &&
                                selectedServiceType != null &&
                                startDate != null &&
                                endDate != null
                    ) {
                        if (bookingState is Resource.Loading) {
                            CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        } else {
                            Text("Confirm Booking")
                        }
                    }
                }
            }
        }
    ) { paddingValues ->
        BookingForm(
            pets = pets,
            selectedPets = selectedPets,
            selectedServiceType = selectedServiceType,
            startDate = startDate,
            endDate = endDate,
            notes = notes,
            sitter = sitter,
            onPetToggle = { viewModel.togglePetSelection(it) },
            onServiceTypeSelect = { viewModel.setServiceType(it) },
            onStartDateSelect = { viewModel.setStartDate(it) },
            onEndDateSelect = { viewModel.setEndDate(it) },
            onNotesChange = { viewModel.setNotes(it) },
            bookingState = bookingState,
            modifier = Modifier.padding(paddingValues)
        )
    }
}

@Composable
fun BookingForm(
    pets: List<Pet>,
    selectedPets: List<Pet>,
    selectedServiceType: ServiceType?,
    startDate: Date?,
    endDate: Date?,
    notes: String,
    sitter: edu.northeastern.pawpal.data.model.User?,
    onPetToggle: (Pet) -> Unit,
    onServiceTypeSelect: (ServiceType) -> Unit,
    onStartDateSelect: (Date) -> Unit,
    onEndDateSelect: (Date) -> Unit,
    onNotesChange: (String) -> Unit,
    bookingState: Resource<String>?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Select Pets
        Text(
            text = "Select Pets",
            style = MaterialTheme.typography.titleLarge
        )

        if (pets.isEmpty()) {
            Text(
                text = "No pets added. Please add a pet first.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        } else {
            pets.forEach { pet ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = selectedPets.contains(pet),
                        onCheckedChange = { onPetToggle(pet) }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = pet.name,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = "${pet.type.name} • ${pet.size.name}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        HorizontalDivider()

        // Select Service
        Text(
            text = "Select Service",
            style = MaterialTheme.typography.titleLarge
        )

        sitter?.sitterProfile?.serviceTypes?.forEach { serviceType ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = selectedServiceType == serviceType,
                    onClick = { onServiceTypeSelect(serviceType) }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = serviceType.displayName,
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }

        HorizontalDivider()

        // Date & Time with REAL PICKERS
        Text(
            text = "Date & Time",
            style = MaterialTheme.typography.titleLarge
        )

        // Start Date & Time
        DateTimeSelector(
            label = "Start Time",
            selectedDate = startDate,
            onDateTimeSelected = onStartDateSelect,
            minDate = System.currentTimeMillis() // Can't book in the past
        )

        Spacer(modifier = Modifier.height(8.dp))

        // End Date & Time
        DateTimeSelector(
            label = "End Time",
            selectedDate = endDate,
            onDateTimeSelected = onEndDateSelect,
            minDate = startDate?.time ?: System.currentTimeMillis() // Must be after start
        )

        // Show duration if both dates selected
        if (startDate != null && endDate != null) {
            Spacer(modifier = Modifier.height(8.dp))

            val durationMillis = endDate.time - startDate.time
            val durationHours = durationMillis / (1000 * 60 * 60)
            val durationMinutes = (durationMillis / (1000 * 60)) % 60

            Text(
                text = "Duration: ${durationHours}h ${durationMinutes}m",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }

        HorizontalDivider()

        // Notes
        OutlinedTextField(
            value = notes,
            onValueChange = onNotesChange,
            label = { Text("Special Instructions (Optional)") },
            placeholder = { Text("Any special requirements for your pets...") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            maxLines = 5
        )

        // Error Message
        if (bookingState is Resource.Error) {
            Text(
                text = bookingState.message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
fun DateTimeSelector(
    label: String,
    selectedDate: Date?,
    onDateTimeSelected: (Date) -> Unit,
    minDate: Long
) {
    val context = LocalContext.current
    val calendar = Calendar.getInstance()

    // Initialize with selected date or current time + 1 hour (to avoid past time issues)
    if (selectedDate != null) {
        calendar.time = selectedDate
    } else {
        // Default to 1 hour from now to avoid "past time" errors
        calendar.add(Calendar.HOUR_OF_DAY, 1)
    }

    val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
    val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Date Button
            OutlinedButton(
                onClick = {
                    val datePickerDialog = DatePickerDialog(
                        context,
                        { _, year, month, dayOfMonth ->
                            calendar.set(Calendar.YEAR, year)
                            calendar.set(Calendar.MONTH, month)
                            calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                            onDateTimeSelected(calendar.time)
                        },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)
                    )
                    datePickerDialog.datePicker.minDate = minDate
                    datePickerDialog.show()
                },
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    Icons.Default.CalendarToday,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = selectedDate?.let { dateFormat.format(it) } ?: "Select Date"
                )
            }

            // Time Button
            OutlinedButton(
                onClick = {
                    TimePickerDialog(
                        context,
                        { _, hourOfDay, minute ->
                            calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                            calendar.set(Calendar.MINUTE, minute)
                            calendar.set(Calendar.SECOND, 0)
                            calendar.set(Calendar.MILLISECOND, 0)
                            onDateTimeSelected(calendar.time)
                        },
                        calendar.get(Calendar.HOUR_OF_DAY),
                        calendar.get(Calendar.MINUTE),
                        false // 12-hour format
                    ).show()
                },
                modifier = Modifier.weight(1f),
                enabled = selectedDate != null // Must select date first
            ) {
                Icon(
                    Icons.Default.Schedule,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = selectedDate?.let { timeFormat.format(it) } ?: "Select Time"
                )
            }
        }

        // Display selected date/time
        if (selectedDate != null) {
            Text(
                text = "${dateFormat.format(selectedDate)} at ${timeFormat.format(selectedDate)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}