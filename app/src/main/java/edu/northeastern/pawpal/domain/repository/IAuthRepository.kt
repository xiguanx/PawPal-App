package edu.northeastern.pawpal.domain.repository

import com.google.firebase.auth.FirebaseUser
import edu.northeastern.pawpal.domain.util.Resource

interface IAuthRepository {
    val currentUser: FirebaseUser?
    fun isUserLoggedIn(): Boolean
    suspend fun register(email: String, password: String): Resource<FirebaseUser>
    suspend fun login(email: String, password: String): Resource<FirebaseUser>
    fun logout()
    suspend fun resetPassword(email: String): Resource<Unit>
}