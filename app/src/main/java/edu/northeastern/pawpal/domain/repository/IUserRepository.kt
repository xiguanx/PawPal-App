package edu.northeastern.pawpal.domain.repository

import com.google.firebase.firestore.GeoPoint
import edu.northeastern.pawpal.data.model.User
import edu.northeastern.pawpal.domain.util.Resource

interface IUserRepository {
    suspend fun createUser(user: User): Resource<Unit>
    suspend fun getUser(userId: String): Resource<User>
    suspend fun updateUser(user: User): Resource<Unit>
    suspend fun searchSitters(
        location: GeoPoint,
        radiusKm: Double,
        serviceType: String? = null
    ): Resource<List<User>>
    suspend fun updateFcmToken(userId: String, token: String): Resource<Unit>
}