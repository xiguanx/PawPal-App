package edu.northeastern.pawpal.ui.owner.booking

import android.content.ContentValues.TAG
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.Timestamp
import edu.northeastern.pawpal.data.model.*
import edu.northeastern.pawpal.domain.repository.IUserRepository
import edu.northeastern.pawpal.domain.usecase.appointment.CreateAppointmentUseCase
import edu.northeastern.pawpal.domain.usecase.pet.GetPetsUseCase
import edu.northeastern.pawpal.domain.usecase.review.GetReviewsUseCase
import edu.northeastern.pawpal.domain.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Date

class BookingViewModel(
    private val createAppointmentUseCase: CreateAppointmentUseCase,
    private val getPetsUseCase: GetPetsUseCase,
    private val getReviewsUseCase: GetReviewsUseCase,
    private val userRepository: IUserRepository
) : ViewModel() {

    private val _sitter = MutableStateFlow<User?>(null)
    val sitter: StateFlow<User?> = _sitter.asStateFlow()

    private val _pets = MutableStateFlow<List<Pet>>(emptyList())
    val pets: StateFlow<List<Pet>> = _pets.asStateFlow()

    private val _reviews = MutableStateFlow<List<Review>>(emptyList())
    val reviews: StateFlow<List<Review>> = _reviews.asStateFlow()

    private val _selectedPets = MutableStateFlow<List<Pet>>(emptyList())
    val selectedPets: StateFlow<List<Pet>> = _selectedPets.asStateFlow()

    private val _selectedServiceType = MutableStateFlow<ServiceType?>(null)
    val selectedServiceType: StateFlow<ServiceType?> = _selectedServiceType.asStateFlow()

    private val _startDate = MutableStateFlow<Date?>(null)
    val startDate: StateFlow<Date?> = _startDate.asStateFlow()

    private val _endDate = MutableStateFlow<Date?>(null)
    val endDate: StateFlow<Date?> = _endDate.asStateFlow()

    private val _notes = MutableStateFlow("")
    val notes: StateFlow<String> = _notes.asStateFlow()

    private val _bookingState = MutableStateFlow<Resource<String>?>(null)
    val bookingState: StateFlow<Resource<String>?> = _bookingState.asStateFlow()

    private val _calculatedPrice = MutableStateFlow(0.0)
    val calculatedPrice: StateFlow<Double> = _calculatedPrice.asStateFlow()

    init {
        Log.d(TAG, "════════════════════════════════")
        Log.d(TAG, "BookingViewModel initialized")
        Log.d(TAG, "════════════════════════════════")
    }

    fun loadSitterDetails(sitterId: String, ownerId: String) {
        Log.d(TAG, "loadSitter() called with sitterId: $sitterId")
        viewModelScope.launch {
            // Load sitter
            Log.d(TAG, "Launching coroutine to fetch sitter...")
            when (val result = userRepository.getUser(sitterId)) {
                is Resource.Success -> {
                    Log.d(TAG, "✅ Sitter loaded successfully")
                    Log.d(TAG, "   Name: ${result.data.name}")
                    Log.d(TAG, "   Role: ${result.data.role}")
                    Log.d(TAG, "   Has sitterProfile: ${result.data.sitterProfile != null}")
                    _sitter.value = result.data
                }
                is Resource.Error -> {
                    Log.e(TAG, "Failed to load sitter: ${result.message}")
                }
                is Resource.Loading -> {
                    Log.d(TAG, "Loading sitter...")
                }
            }

            // Load owner's pets
            Log.d(TAG, "Launching coroutine to fetch pets...")
            when (val result = getPetsUseCase(ownerId)) {
                is Resource.Success -> {
                    Log.d(TAG, "Pets loaded successfully: ${result.data.size} pets")
                    _pets.value = result.data
                }
                is Resource.Error -> {
                    Log.e(TAG, "Failed to load pets: ${result.message}")
                    _pets.value = emptyList()
                }
                is Resource.Loading -> {
                    Log.d(TAG, "Loading pets...")
                }
            }

            // Load reviews
            when (val result = getReviewsUseCase(sitterId)) {
                is Resource.Success -> _reviews.value = result.data
                else -> {}
            }
        }
    }

    fun togglePetSelection(pet: Pet) {
        Log.d(TAG, "togglePetSelection() called for: ${pet.name}")
        val currentList = _selectedPets.value
        _selectedPets.value = if (currentList.contains(pet)) {
            Log.d(TAG, "   Removing pet from selection")
            currentList - pet
        } else {
            Log.d(TAG, "   Adding pet to selection")
            currentList + pet
        }
        calculatePrice()
    }

    fun setServiceType(serviceType: ServiceType) {
        Log.d(TAG, "setServiceType() called: $serviceType")
        _selectedServiceType.value = serviceType
        calculatePrice()
    }

    fun setStartDate(date: Date) {
        Log.d(TAG, "setStartDate() called: $date")
        _startDate.value = date
        calculatePrice()
    }

    fun setEndDate(date: Date) {
        Log.d(TAG, "setEndDate() called: $date")
        _endDate.value = date
        calculatePrice()
    }

    fun setNotes(notes: String) {
        Log.d(TAG, "setNotes() called: ${notes.length} characters")
        _notes.value = notes
    }

    private fun calculatePrice() {
        val start = _startDate.value
        val end = _endDate.value
        val pricePerHour = _sitter.value?.sitterProfile?.pricePerHour ?: 0.0
        val numPets = _selectedPets.value.size

        if (start != null && end != null && pricePerHour > 0 && numPets > 0) {
            val hours = ((end.time - start.time) / (1000 * 60 * 60)).toDouble()
            val basePrice = hours * pricePerHour
            // Add 20% for each additional pet
            val multiplier = 1 + (numPets - 1) * 0.2
            _calculatedPrice.value = basePrice * multiplier
        } else {
            _calculatedPrice.value = 0.0
        }
    }

    fun createBooking(ownerId: String, ownerName: String, location: AppointmentLocation) {
        Log.d(TAG, "════════════════════════════════")
        Log.d(TAG, " createBooking() CALLED")
        Log.d(TAG, "════════════════════════════════")

        val sitterValue = _sitter.value
        val selectedPetsValue = _selectedPets.value
        val serviceTypeValue = _selectedServiceType.value
        val startDateValue = _startDate.value
        val endDateValue = _endDate.value
        val notesValue = _notes.value
        val priceValue = _calculatedPrice.value

        Log.d(TAG, "   Booking Details:")
        Log.d(TAG, "   Owner ID: $ownerId")
        Log.d(TAG, "   Owner Name: $ownerName")
        Log.d(TAG, "   Sitter: ${sitterValue?.name} (ID: ${sitterValue?.id})")
        Log.d(TAG, "   Selected Pets: ${selectedPetsValue.map { it.name }}")
        Log.d(TAG, "   Service Type: $serviceTypeValue")
        Log.d(TAG, "   Start Date: $startDateValue")
        Log.d(TAG, "   End Date: $endDateValue")
        Log.d(TAG, "   Total Price: $priceValue")
        Log.d(TAG, "   Notes: $notesValue")
        Log.d(TAG, "   Location: ${location.address}")

        Log.d(TAG, "   Validating booking data...")

        if (sitterValue == null || selectedPetsValue.isEmpty() ||
            serviceTypeValue == null || startDateValue == null || endDateValue == null) {
            Log.e(TAG, " Validation Failed: Sitter is null")
            _bookingState.value = Resource.Error("Please fill in all required fields")
            return
        }

        Log.d(TAG, " All validations passed!")
        Log.d(TAG, " Setting Loading state...")

        _bookingState.value = Resource.Loading

        Log.d(TAG, " Launching coroutine...")
        viewModelScope.launch {
            try {
                Log.d(TAG, "📡 Calling createAppointmentUseCase...")
                Log.d(TAG, "   with Timestamp(start): ${Timestamp(startDateValue)}")
                Log.d(TAG, "   with Timestamp(end): ${Timestamp(endDateValue)}")

                val result = createAppointmentUseCase(
                    ownerId = ownerId,
                    ownerName = ownerName,
                    sitterId = sitterValue.id,
                    sitterName = sitterValue.name,
                    petIds = selectedPetsValue.map { it.id },
                    serviceType = serviceTypeValue,
                    startTime = Timestamp(startDateValue),
                    endTime = Timestamp(endDateValue),
                    totalPrice = priceValue,
                    notes = notesValue,
                    location = location
                )

                Log.d(TAG, " UseCase returned result: ${result.javaClass.simpleName}")

                when (result) {
                    is Resource.Success -> {
                        Log.d(TAG, " Appointment created successfully!")
                        Log.d(TAG, "   Appointment ID: ${result.data}")
                    }
                    is Resource.Error -> {
                        Log.e(TAG, " Failed to create appointment")
                        Log.e(TAG, "   Error: ${result.message}")
                    }
                    is Resource.Loading -> {
                        Log.d(TAG, " Still loading...")
                    }
                }

                _bookingState.value = result

            } catch (e: Exception) {
                Log.e(TAG, "   Exception in createBooking coroutine!")
                Log.e(TAG, "   Exception type: ${e.javaClass.simpleName}")
                Log.e(TAG, "   Exception message: ${e.message}")
                Log.e(TAG, "   Stack trace:")
                e.printStackTrace()

                _bookingState.value = Resource.Error(e.message ?: "Unknown error occurred")
            }
        }
        Log.d(TAG, "════════════════════════════════")
        Log.d(TAG, "createBooking() method finished")
        Log.d(TAG, "════════════════════════════════")
    }

    fun resetBookingState() {
        Log.d(TAG, " resetBookingState() called")
        _bookingState.value = null
    }
}