package edu.northeastern.pawpal.domain.usecase.auth

import android.util.Patterns
import edu.northeastern.pawpal.domain.repository.IAuthRepository
import edu.northeastern.pawpal.domain.repository.IUserRepository
import edu.northeastern.pawpal.domain.util.Resource

class LoginUseCase(
    private val authRepository: IAuthRepository,
    private val userRepository: IUserRepository
) {
    suspend operator fun invoke(email: String, password: String): Resource<String> {
        // Validate email
        if (email.isBlank()) {
            return Resource.Error("Email is required")
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return Resource.Error("Invalid email address")
        }

        // Validate password
        if (password.isBlank()) {
            return Resource.Error("Password is required")
        }
        if (password.length < 6) {
            return Resource.Error("Password must be at least 6 characters")
        }

        // Perform login
        return when (val result = authRepository.login(email, password)) {
            is Resource.Success -> Resource.Success(result.data.uid)
            is Resource.Error -> Resource.Error(result.message)
            is Resource.Loading -> Resource.Loading
        }
    }
}
