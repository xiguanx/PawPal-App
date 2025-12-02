package edu.northeastern.pawpal.domain.usecase.sitter

import com.google.firebase.firestore.GeoPoint
import edu.northeastern.pawpal.data.model.User
import edu.northeastern.pawpal.domain.repository.IUserRepository
import edu.northeastern.pawpal.domain.util.Resource

class SearchSittersUseCase(
    private val userRepository: IUserRepository
) {
    suspend operator fun invoke(
        location: GeoPoint,
        radiusKm: Double,
        serviceType: String? = null
    ): Resource<List<User>> {
        if (radiusKm <= 0) {
            return Resource.Error("Invalid search radius")
        }
        if (radiusKm > 100) {
            return Resource.Error("Search radius cannot exceed 100 km")
        }

        return userRepository.searchSitters(location, radiusKm, serviceType)
    }
}