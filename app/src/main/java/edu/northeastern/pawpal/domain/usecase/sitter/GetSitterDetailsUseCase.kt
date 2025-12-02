package edu.northeastern.pawpal.domain.usecase.sitter

import edu.northeastern.pawpal.data.model.User
import edu.northeastern.pawpal.domain.repository.IUserRepository
import edu.northeastern.pawpal.domain.util.Resource

class GetSitterDetailsUseCase(
    private val userRepository: IUserRepository
) {
    suspend operator fun invoke(sitterId: String): Resource<User> {
        if (sitterId.isBlank()) {
            return Resource.Error("Sitter ID is required")
        }

        return when (val result = userRepository.getUser(sitterId)) {
            is Resource.Success -> {
                val user = result.data
                if (user.sitterProfile == null) {
                    Resource.Error("This user is not a sitter")
                } else {
                    Resource.Success(user)
                }
            }
            is Resource.Error -> result
            is Resource.Loading -> result
        }
    }
}