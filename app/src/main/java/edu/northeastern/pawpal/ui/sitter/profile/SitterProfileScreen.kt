package edu.northeastern.pawpal.ui.sitter.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import edu.northeastern.pawpal.data.model.PetSize
import edu.northeastern.pawpal.data.model.ServiceType
import edu.northeastern.pawpal.domain.util.Resource
import edu.northeastern.pawpal.ui.common.components.LoadingScreen
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SitterProfileScreen(
    viewModel: SitterProfileViewModel = koinViewModel(),
    onLogout: () -> Unit
) {
    val user by viewModel.user.collectAsState()
    val updateState by viewModel.updateState.collectAsState()
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    LaunchedEffect(Unit) {
        viewModel.loadUserProfile(currentUserId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Sitter Profile") },
                actions = {
                    IconButton(onClick = {
                        FirebaseAuth.getInstance().signOut()
                        onLogout()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout")
                    }
                }
            )
        }
    ) { paddingValues ->
        if (user == null) {
            LoadingScreen()
        } else {
            SitterProfileContent(
                viewModel = viewModel,
                updateState = updateState,
                modifier = Modifier.padding(paddingValues)
            )
        }
    }
}

@Composable
fun SitterProfileContent(
    viewModel: SitterProfileViewModel,
    updateState: Resource<Unit>?,
    modifier: Modifier = Modifier
) {
    val bio by viewModel.bio.collectAsState()
    val experienceYears by viewModel.experienceYears.collectAsState()
    val selectedServiceTypes by viewModel.selectedServiceTypes.collectAsState()
    val pricePerHour by viewModel.pricePerHour.collectAsState()
    val availableDays by viewModel.availableDays.collectAsState()
    val maxPetSize by viewModel.maxPetSize.collectAsState()
    val isActive by viewModel.isActive.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Bio
        OutlinedTextField(
            value = bio,
            onValueChange = { viewModel.setBio(it) },
            label = { Text("Bio") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        // Experience Years
        OutlinedTextField(
            value = experienceYears.toString(),
            onValueChange = {
                it.toIntOrNull()?.let { years -> viewModel.setExperienceYears(years) }
            },
            label = { Text("Years of Experience") },
            modifier = Modifier.fillMaxWidth()
        )

        // Price Per Hour
        OutlinedTextField(
            value = pricePerHour.toString(),
            onValueChange = {
                it.toDoubleOrNull()?.let { price -> viewModel.setPricePerHour(price) }
            },
            label = { Text("Price Per Hour ($)") },
            modifier = Modifier.fillMaxWidth()
        )

        // Service Types
        Text(
            text = "Service Types",
            style = MaterialTheme.typography.titleMedium
        )
        ServiceType.values().forEach { serviceType ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = selectedServiceTypes.contains(serviceType),
                    onCheckedChange = { viewModel.toggleServiceType(serviceType) }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(serviceType.displayName)
            }
        }

        // Max Pet Size
        Text(
            text = "Maximum Pet Size",
            style = MaterialTheme.typography.titleMedium
        )
        PetSize.values().forEach { size ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = maxPetSize == size,
                    onClick = { viewModel.setMaxPetSize(size) }
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(size.name)
            }
        }

        // Active Status
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Switch(
                checked = isActive,
                onCheckedChange = { viewModel.toggleActive() }
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Available for bookings")
        }

        // Error message
        if (updateState is Resource.Error) {
            Text(
                text = updateState.message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        // Save Button
        Button(
            onClick = { viewModel.updateProfile() },
            modifier = Modifier.fillMaxWidth(),
            enabled = updateState !is Resource.Loading
        ) {
            if (updateState is Resource.Loading) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp))
            } else {
                Text("Save Changes")
            }
        }
    }
}