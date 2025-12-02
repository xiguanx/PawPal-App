package edu.northeastern.pawpal.domain.usecase.user

import edu.northeastern.pawpal.data.model.User
import edu.northeastern.pawpal.domain.repository.IUserRepository
import edu.northeastern.pawpal.domain.util.Resource
import com.google.firebase.Timestamp

class UpdateUserProfileUseCase(
    private val userRepository: IUserRepository
) {
    suspend operator fun invoke(user: User): Resource<Unit> {
        if (user.name.isBlank()) {
            return Resource.Error("Name is required")
        }
        if (user.phone.isBlank()) {
            return Resource.Error("Phone number is required")
        }

        val updatedUser = user.copy(updatedAt = Timestamp.now())
        return userRepository.updateUser(updatedUser)
    }
}