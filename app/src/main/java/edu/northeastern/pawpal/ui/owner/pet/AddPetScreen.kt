package edu.northeastern.pawpal.ui.owner.pet

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.google.firebase.auth.FirebaseAuth
import edu.northeastern.pawpal.data.model.PetSize
import edu.northeastern.pawpal.data.model.PetType
import edu.northeastern.pawpal.domain.util.Resource
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddPetScreen(
    viewModel: PetViewModel = koinViewModel(),
    onNavigateBack: () -> Unit
) {
    val addPetState by viewModel.addPetState.collectAsState()
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    var name by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(PetType.DOG) }
    var breed by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var selectedSize by remember { mutableStateOf(PetSize.MEDIUM) }
    var specialNeeds by remember { mutableStateOf("") }

    LaunchedEffect(addPetState) {
        if (addPetState is Resource.Success) {
            onNavigateBack()
            viewModel.resetAddPetState()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Pet") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Pet Name *") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = addPetState !is Resource.Loading
            )

            var typeExpanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = typeExpanded,
                onExpandedChange = { typeExpanded = it }
            ) {
                OutlinedTextField(
                    value = selectedType.name.lowercase().replaceFirstChar { it.uppercase() },
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Pet Type *") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                    enabled = addPetState !is Resource.Loading
                )
                ExposedDropdownMenu(
                    expanded = typeExpanded,
                    onDismissRequest = { typeExpanded = false }
                ) {
                    PetType.values().forEach { type ->
                        DropdownMenuItem(
                            text = {
                                Text(type.name.lowercase().replaceFirstChar { it.uppercase() })
                            },
                            onClick = {
                                selectedType = type
                                typeExpanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = breed,
                onValueChange = { breed = it },
                label = { Text("Breed") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                enabled = addPetState !is Resource.Loading
            )

            OutlinedTextField(
                value = age,
                onValueChange = { age = it },
                label = { Text("Age (years) *") },
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                enabled = addPetState !is Resource.Loading
            )

            var sizeExpanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = sizeExpanded,
                onExpandedChange = { sizeExpanded = it }
            ) {
                OutlinedTextField(
                    value = selectedSize.name.lowercase().replaceFirstChar { it.uppercase() },
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Size *") },
                    trailingIcon = {
                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = sizeExpanded)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable),
                    enabled = addPetState !is Resource.Loading
                )
                ExposedDropdownMenu(
                    expanded = sizeExpanded,
                    onDismissRequest = { sizeExpanded = false }
                ) {
                    PetSize.values().forEach { size ->
                        DropdownMenuItem(
                            text = {
                                Text(size.name.lowercase().replaceFirstChar { it.uppercase() })
                            },
                            onClick = {
                                selectedSize = size
                                sizeExpanded = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = specialNeeds,
                onValueChange = { specialNeeds = it },
                label = { Text("Special Needs (Optional)") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 3,
                maxLines = 5,
                enabled = addPetState !is Resource.Loading
            )

            if (addPetState is Resource.Error) {
                Text(
                    text = (addPetState as Resource.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Button(
                onClick = {
                    viewModel.addPet(
                        ownerId = currentUserId,
                        name = name,
                        type = selectedType,
                        breed = breed,
                        age = age.toIntOrNull() ?: 0,
                        size = selectedSize,
                        specialNeeds = specialNeeds,
                        photoUrl = ""
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = addPetState !is Resource.Loading &&
                        name.isNotBlank() &&
                        age.isNotBlank()
            ) {
                if (addPetState is Resource.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Add Pet")
                }
            }
        }
    }
}