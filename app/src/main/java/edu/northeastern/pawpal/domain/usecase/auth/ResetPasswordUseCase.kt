package edu.northeastern.pawpal.domain.usecase.auth

import android.util.Patterns
import edu.northeastern.pawpal.domain.repository.IAuthRepository
import edu.northeastern.pawpal.domain.util.Resource

class ResetPasswordUseCase(
    private val authRepository: IAuthRepository
) {
    suspend operator fun invoke(email: String): Resource<Unit> {
        if (email.isBlank()) {
            return Resource.Error("Email is required")
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return Resource.Error("Invalid email address")
        }

        return authRepository.resetPassword(email)
    }
}