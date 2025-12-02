package edu.northeastern.pawpal.ui.owner.pet

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import edu.northeastern.pawpal.data.model.Pet
import edu.northeastern.pawpal.data.model.PetSize
import edu.northeastern.pawpal.data.model.PetType
import edu.northeastern.pawpal.domain.usecase.pet.AddPetUseCase
import edu.northeastern.pawpal.domain.usecase.pet.DeletePetUseCase
import edu.northeastern.pawpal.domain.usecase.pet.GetPetsUseCase
import edu.northeastern.pawpal.domain.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PetViewModel(
    private val getPetsUseCase: GetPetsUseCase,
    private val addPetUseCase: AddPetUseCase,
    private val deletePetUseCase: DeletePetUseCase
) : ViewModel() {

    private val _petsState = MutableStateFlow<Resource<List<Pet>>?>(null)
    val petsState: StateFlow<Resource<List<Pet>>?> = _petsState.asStateFlow()

    private val _addPetState = MutableStateFlow<Resource<String>?>(null)
    val addPetState: StateFlow<Resource<String>?> = _addPetState.asStateFlow()

    private val _deletePetState = MutableStateFlow<Resource<Unit>?>(null)
    val deletePetState: StateFlow<Resource<Unit>?> = _deletePetState.asStateFlow()

    fun loadPets(ownerId: String) {
        _petsState.value = Resource.Loading
        viewModelScope.launch {
            _petsState.value = getPetsUseCase(ownerId)
        }
    }

    fun addPet(
        ownerId: String,
        name: String,
        type: PetType,
        breed: String,
        age: Int,
        size: PetSize,
        specialNeeds: String,
        photoUrl: String
    ) {
        _addPetState.value = Resource.Loading
        viewModelScope.launch {
            _addPetState.value = addPetUseCase(
                ownerId = ownerId,
                name = name,
                type = type,
                breed = breed,
                age = age,
                size = size,
                specialNeeds = specialNeeds,
                photoUrl = photoUrl
            )

            // Reload pets after adding
            if (_addPetState.value is Resource.Success) {
                loadPets(ownerId)
            }
        }
    }

    fun deletePet(ownerId: String, petId: String) {
        _deletePetState.value = Resource.Loading
        viewModelScope.launch {
            _deletePetState.value = deletePetUseCase(ownerId, petId)

            // Reload pets after deletion
            if (_deletePetState.value is Resource.Success) {
                loadPets(ownerId)
            }
        }
    }

    fun resetAddPetState() {
        _addPetState.value = null
    }
}
