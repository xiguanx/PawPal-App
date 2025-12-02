package edu.northeastern.pawpal.domain.usecase.user

import edu.northeastern.pawpal.data.model.User
import edu.northeastern.pawpal.domain.repository.IUserRepository
import edu.northeastern.pawpal.domain.util.Resource

class GetUserProfileUseCase(
    private val userRepository: IUserRepository
) {
    suspend operator fun invoke(userId: String): Resource<User> {
        if (userId.isBlank()) {
            return Resource.Error("User ID is required")
        }
        return userRepository.getUser(userId)
    }
}