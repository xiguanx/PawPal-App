package edu.northeastern.pawpal.ui.sitter.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Timestamp
import edu.northeastern.pawpal.data.model.PetSize
import edu.northeastern.pawpal.data.model.ServiceType
import edu.northeastern.pawpal.data.model.SitterProfile
import edu.northeastern.pawpal.data.model.User
import edu.northeastern.pawpal.domain.repository.IUserRepository
import edu.northeastern.pawpal.domain.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SitterProfileViewModel(
    private val userRepository: IUserRepository
) : ViewModel() {

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()

    private val _updateState = MutableStateFlow<Resource<Unit>?>(null)
    val updateState: StateFlow<Resource<Unit>?> = _updateState.asStateFlow()

    // Sitter profile fields
    private val _bio = MutableStateFlow("")
    val bio: StateFlow<String> = _bio.asStateFlow()

    private val _experienceYears = MutableStateFlow(0)
    val experienceYears: StateFlow<Int> = _experienceYears.asStateFlow()

    private val _selectedServiceTypes = MutableStateFlow<List<ServiceType>>(emptyList())
    val selectedServiceTypes: StateFlow<List<ServiceType>> = _selectedServiceTypes.asStateFlow()

    private val _pricePerHour = MutableStateFlow(0.0)
    val pricePerHour: StateFlow<Double> = _pricePerHour.asStateFlow()

    private val _availableDays = MutableStateFlow<List<String>>(emptyList())
    val availableDays: StateFlow<List<String>> = _availableDays.asStateFlow()

    private val _maxPetSize = MutableStateFlow(PetSize.MEDIUM)
    val maxPetSize: StateFlow<PetSize> = _maxPetSize.asStateFlow()

    private val _isActive = MutableStateFlow(true)
    val isActive: StateFlow<Boolean> = _isActive.asStateFlow()

    fun loadUserProfile(userId: String) {
        viewModelScope.launch {
            when (val result = userRepository.getUser(userId)) {
                is Resource.Success -> {
                    val user = result.data
                    _user.value = user

                    // Populate fields from sitter profile
                    user.sitterProfile?.let { profile ->
                        _bio.value = profile.bio
                        _experienceYears.value = profile.experienceYears
                        _selectedServiceTypes.value = profile.serviceTypes
                        _pricePerHour.value = profile.pricePerHour
                        _availableDays.value = profile.availableDays
                        _maxPetSize.value = profile.maxPetSize
                        _isActive.value = profile.active
                    }
                }
                else -> {}
            }
        }
    }

    fun updateProfile() {
        val currentUser = _user.value ?: return

        val updatedProfile = SitterProfile(
            bio = _bio.value,
            experienceYears = _experienceYears.value,
            serviceTypes = _selectedServiceTypes.value,
            pricePerHour = _pricePerHour.value,
            availableDays = _availableDays.value,
            rating = currentUser.sitterProfile?.rating ?: 0.0,
            totalReviews = currentUser.sitterProfile?.totalReviews ?: 0,
            maxPetSize = _maxPetSize.value,
            active = _isActive.value
        )

        val updatedUser = currentUser.copy(
            sitterProfile = updatedProfile,
            updatedAt = Timestamp.now()
        )

        _updateState.value = Resource.Loading
        viewModelScope.launch {
            _updateState.value = userRepository.updateUser(updatedUser)
        }
    }

    fun setBio(bio: String) {
        _bio.value = bio
    }

    fun setExperienceYears(years: Int) {
        _experienceYears.value = years
    }

    fun toggleServiceType(serviceType: ServiceType) {
        val current = _selectedServiceTypes.value
        _selectedServiceTypes.value = if (current.contains(serviceType)) {
            current - serviceType
        } else {
            current + serviceType
        }
    }

    fun setPricePerHour(price: Double) {
        _pricePerHour.value = price
    }

    fun toggleDay(day: String) {
        val current = _availableDays.value
        _availableDays.value = if (current.contains(day)) {
            current - day
        } else {
            current + day
        }
    }

    fun setMaxPetSize(size: PetSize) {
        _maxPetSize.value = size
    }

    fun toggleActive() {
        _isActive.value = !_isActive.value
    }
}