package edu.northeastern.pawpal.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import edu.northeastern.pawpal.domain.repository.IAuthRepository
import edu.northeastern.pawpal.domain.util.Resource
import kotlinx.coroutines.tasks.await

class AuthRepositoryImpl (
    private val firebaseAuth: FirebaseAuth
    ) : IAuthRepository {

        override val currentUser: FirebaseUser?
        get() = firebaseAuth.currentUser

        override fun isUserLoggedIn(): Boolean = currentUser != null

        override suspend fun register(email: String, password: String): Resource<FirebaseUser> {
            return try {
                val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
                result.user?.let {
                    Resource.Success(it)
                } ?: Resource.Error("Registration failed")
            } catch (e: Exception) {
                Resource.Error(e.message ?: "Unknown error occurred")
            }
        }

        override suspend fun login(email: String, password: String): Resource<FirebaseUser> {
            return try {
                val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
                result.user?.let {
                    Resource.Success(it)
                } ?: Resource.Error("Login failed")
            } catch (e: Exception) {
                Resource.Error(e.message ?: "Unknown error occurred")
            }
        }

        override fun logout() {
            firebaseAuth.signOut()
        }

        override suspend fun resetPassword(email: String): Resource<Unit> {
            return try {
                firebaseAuth.sendPasswordResetEmail(email).await()
                Resource.Success(Unit)
            } catch (e: Exception) {
                Resource.Error(e.message ?: "Failed to send reset email")
            }
        }
    }