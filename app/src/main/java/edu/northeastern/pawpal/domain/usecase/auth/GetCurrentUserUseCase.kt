package edu.northeastern.pawpal.domain.usecase.auth

import edu.northeastern.pawpal.domain.repository.IAuthRepository

class GetCurrentUserUseCase(
    private val authRepository: IAuthRepository
) {
    operator fun invoke() = authRepository.currentUser
}