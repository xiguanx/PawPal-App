package edu.northeastern.pawpal.ui.owner.search

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.firestore.GeoPoint
import edu.northeastern.pawpal.data.model.ServiceType
import edu.northeastern.pawpal.data.model.User
import edu.northeastern.pawpal.domain.usecase.sitter.SearchSittersUseCase
import edu.northeastern.pawpal.domain.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SearchViewModel(
    private val searchSittersUseCase: SearchSittersUseCase
) : ViewModel() {

    private val _sittersState = MutableStateFlow<Resource<List<User>>?>(null)
    val sittersState: StateFlow<Resource<List<User>>?> = _sittersState.asStateFlow()

    private val _selectedServiceType = MutableStateFlow<ServiceType?>(null)
    val selectedServiceType: StateFlow<ServiceType?> = _selectedServiceType.asStateFlow()

    private val _searchRadius = MutableStateFlow(10.0) // Default 10km
    val searchRadius: StateFlow<Double> = _searchRadius.asStateFlow()

    private val _minRating = MutableStateFlow(0.0)
    val minRating: StateFlow<Double> = _minRating.asStateFlow()

    private val _sortBy = MutableStateFlow(SortOption.DISTANCE)
    val sortBy: StateFlow<SortOption> = _sortBy.asStateFlow()

    fun searchSitters(location: GeoPoint) {
        Log.e("SearchViewModel", "════════════════════════════")
        Log.e("SearchViewModel", "   searchSitters() called")
        Log.e("SearchViewModel", "════════════════════════════")
        _sittersState.value = Resource.Loading
        viewModelScope.launch {
            Log.e("SearchViewModel", " Launching coroutine...")
            when (val result = searchSittersUseCase(
                location = location,
                radiusKm = _searchRadius.value,
                serviceType = _selectedServiceType.value?.name
            )) {
                is Resource.Success -> {
                    var sitters = result.data

                    // Apply filters
                    val minRating = _minRating.value
                    if (minRating > 0) {
                        sitters = sitters.filter {
                            (it.sitterProfile?.rating ?: 0.0) >= minRating
                        }
                    }

                    // Apply sorting
                    sitters = when (_sortBy.value) {
                        SortOption.DISTANCE -> sitters // Already sorted by distance
                        SortOption.RATING -> sitters.sortedByDescending {
                            it.sitterProfile?.rating ?: 0.0
                        }
                        SortOption.PRICE_LOW_TO_HIGH -> sitters.sortedBy {
                            it.sitterProfile?.pricePerHour ?: Double.MAX_VALUE
                        }
                        SortOption.PRICE_HIGH_TO_LOW -> sitters.sortedByDescending {
                            it.sitterProfile?.pricePerHour ?: 0.0
                        }
                        SortOption.REVIEWS -> sitters.sortedByDescending {
                            it.sitterProfile?.totalReviews ?: 0
                        }
                    }

                    Log.e("SearchViewModel", " UseCase returned: ${result.data.size} sitters")
                    _sittersState.value = Resource.Success(sitters)
                }
                is Resource.Error -> {
                    Log.e("SearchViewModel", " UseCase error: ${result.message}")
                    _sittersState.value = Resource.Error(result.message)
                }
                is Resource.Loading -> {
                    Log.e("SearchViewModel", " Still loading...")
                }
            }
        }
    }

    fun setServiceTypeFilter(serviceType: ServiceType?) {
        _selectedServiceType.value = serviceType
    }

    fun setSearchRadius(radius: Double) {
        _searchRadius.value = radius.coerceIn(1.0, 50.0)
    }

    fun setMinRating(rating: Double) {
        _minRating.value = rating.coerceIn(0.0, 5.0)
    }

    fun setSortOption(option: SortOption) {
        _sortBy.value = option
    }

    enum class SortOption {
        DISTANCE,
        RATING,
        PRICE_LOW_TO_HIGH,
        PRICE_HIGH_TO_LOW,
        REVIEWS
    }
}