package edu.northeastern.pawpal.domain.usecase.auth

import android.util.Patterns
import edu.northeastern.pawpal.data.model.User
import edu.northeastern.pawpal.data.model.UserRole
import edu.northeastern.pawpal.domain.repository.IAuthRepository
import edu.northeastern.pawpal.domain.repository.IUserRepository
import edu.northeastern.pawpal.domain.util.Resource
import com.google.firebase.Timestamp

class RegisterUseCase(
    private val authRepository: IAuthRepository,
    private val userRepository: IUserRepository
) {
    suspend operator fun invoke(
        email: String,
        password: String,
        name: String,
        phone: String,
        role: UserRole
    ): Resource<String> {
        // Validate name
        if (name.isBlank()) {
            return Resource.Error("Name is required")
        }
        if (name.length < 2) {
            return Resource.Error("Name must be at least 2 characters")
        }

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

        // Validate phone
        if (phone.isBlank()) {
            return Resource.Error("Phone number is required")
        }

        // Register user in Firebase Auth
        return when (val result = authRepository.register(email, password)) {
            is Resource.Success -> {
                val userId = result.data.uid

                // Create user profile in Firestore
                val user = User(
                    id = userId,
                    email = email,
                    name = name,
                    phone = phone,
                    role = role,
                    createdAt = Timestamp.now(),
                    updatedAt = Timestamp.now()
                )

                when (userRepository.createUser(user)) {
                    is Resource.Success -> Resource.Success(userId)
                    is Resource.Error -> Resource.Error("Failed to create user profile")
                    is Resource.Loading -> Resource.Loading
                }
            }
            is Resource.Error -> Resource.Error(result.message)
            is Resource.Loading -> Resource.Loading
        }
    }
}