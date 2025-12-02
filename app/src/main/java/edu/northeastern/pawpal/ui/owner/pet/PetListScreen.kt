package edu.northeastern.pawpal.ui.owner.pet

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import edu.northeastern.pawpal.data.model.Pet
import edu.northeastern.pawpal.domain.util.Resource
import edu.northeastern.pawpal.ui.common.components.LoadingScreen
import edu.northeastern.pawpal.ui.common.components.PetCard
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PetListScreen(
    viewModel: PetViewModel = koinViewModel(),
    onAddPetClick: () -> Unit
) {
    val petsState by viewModel.petsState.collectAsState()
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    // Load pets when screen is first displayed
    LaunchedEffect(Unit) {
        viewModel.loadPets(currentUserId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("My Pets") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddPetClick,
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = "Add Pet"
                )
            }
        }
    ) { paddingValues ->
        when (val state = petsState) {
            is Resource.Loading -> {
                LoadingScreen(message = "Loading your pets...")
            }
            is Resource.Success -> {
                if (state.data.isEmpty()) {
                    EmptyPetsScreen(onAddPetClick)
                } else {
                    PetList(
                        pets = state.data,
                        onDeletePet = { petId ->
                            viewModel.deletePet(currentUserId, petId)
                        },
                        modifier = Modifier.padding(paddingValues)
                    )
                }
            }
            is Resource.Error -> {
                ErrorScreen(
                    message = state.message,
                    onRetry = { viewModel.loadPets(currentUserId) }
                )
            }
            else -> {
                // Initial state
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Welcome! Add your first pet.")
                }
            }
        }
    }
}

@Composable
fun PetList(
    pets: List<Pet>,
    onDeletePet: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(pets) { pet ->
            PetCard(
                pet = pet,
                onDeleteClick = { onDeletePet(pet.id) }
            )
        }
    }
}

@Composable
fun EmptyPetsScreen(onAddPetClick: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Icon(
                Icons.Default.Pets,
                contentDescription = null,
                modifier = Modifier.size(80.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "No pets yet",
                style = MaterialTheme.typography.headlineSmall
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Add your first pet to get started with bookings",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(24.dp))
            Button(onClick = onAddPetClick) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Pet")
            }
        }
    }
}

@Composable
fun ErrorScreen(
    message: String,
    onRetry: (() -> Unit)? = null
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
                text = "Oops!",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (onRetry != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onRetry) {
                    Text("Retry")
                }
            }
        }
    }
}