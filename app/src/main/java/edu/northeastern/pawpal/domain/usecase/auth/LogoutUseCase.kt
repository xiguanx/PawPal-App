package edu.northeastern.pawpal.domain.usecase.auth

import edu.northeastern.pawpal.domain.repository.IAuthRepository

class LogoutUseCase(
    private val authRepository: IAuthRepository
) {
    operator fun invoke() {
        authRepository.logout()
    }
}