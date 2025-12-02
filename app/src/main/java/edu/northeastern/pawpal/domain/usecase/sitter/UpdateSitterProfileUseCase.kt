package edu.northeastern.pawpal.domain.usecase.sitter

import edu.northeastern.pawpal.data.model.User
import edu.northeastern.pawpal.domain.repository.IUserRepository
import edu.northeastern.pawpal.domain.util.Resource
import com.google.firebase.Timestamp

class UpdateSitterProfileUseCase(
    private val userRepository: IUserRepository
) {
    suspend operator fun invoke(user: User): Resource<Unit> {
        if (user.sitterProfile == null) {
            return Resource.Error("Sitter profile is required")
        }

        val profile = user.sitterProfile
        if (profile.bio.isBlank()) {
            return Resource.Error("Bio is required")
        }
        if (profile.experienceYears < 0) {
            return Resource.Error("Experience years cannot be negative")
        }
        if (profile.pricePerHour <= 0) {
            return Resource.Error("Price must be greater than 0")
        }
        if (profile.serviceTypes.isEmpty()) {
            return Resource.Error("Please select at least one service type")
        }

        val updatedUser = user.copy(updatedAt = Timestamp.now())
        return userRepository.updateUser(updatedUser)
    }
}