package edu.northeastern.pawpal.data.repository

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.GeoPoint
import edu.northeastern.pawpal.data.model.User
import edu.northeastern.pawpal.data.model.UserRole
import edu.northeastern.pawpal.domain.repository.IUserRepository
import edu.northeastern.pawpal.domain.util.Resource
import kotlinx.coroutines.tasks.await
import kotlin.math.*

class UserRepositoryImpl(
    private val firestore: FirebaseFirestore
) : IUserRepository {

    private val usersCollection = firestore.collection("users")

    override suspend fun createUser(user: User): Resource<Unit> {
        return try {
            usersCollection.document(user.id).set(user).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to create user")
        }
    }

    override suspend fun getUser(userId: String): Resource<User> {
        return try {
            val snapshot = usersCollection.document(userId).get().await()
            val user = snapshot.toObject(User::class.java)
            user?.let {
                Resource.Success(it.copy(id = snapshot.id))
            } ?: Resource.Error("User not found")
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to fetch user")
        }
    }

    override suspend fun updateUser(user: User): Resource<Unit> {
        return try {
            usersCollection.document(user.id).set(user).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to update user")
        }
    }

    override suspend fun searchSitters(
        location: GeoPoint,
        radiusKm: Double,
        serviceType: String?
    ): Resource<List<User>> {
        return try {
            Log.e("UserRepo", "═══════════════════════════════")
            Log.e("UserRepo", "   SEARCH SITTERS CALLED")
            Log.e("UserRepo", "   Location: ${location.latitude}, ${location.longitude}")
            Log.e("UserRepo", "   Radius: $radiusKm km")
            Log.e("UserRepo", "═══════════════════════════════")

            Log.e("UserRepo", "   Building query...")
            Log.e("UserRepo", "   Querying role IN [${UserRole.SITTER.name}, ${UserRole.BOTH.name}]")
            Log.e("UserRepo", "   Querying sitterProfile.isActive == true")

            val query = usersCollection
                .whereIn("role", listOf(UserRole.SITTER.name, UserRole.BOTH.name))
                .whereEqualTo("sitterProfile.active", true)

            Log.e("UserRepo", "📡 Executing Firebase query...")

            val snapshot = query.get().await()

            Log.e("UserRepo", "Firebase returned ${snapshot.documents.size} documents")

            // Log each raw document
            snapshot.documents.forEach { doc ->
                Log.e("UserRepo", "      Document ID: ${doc.id}")
                Log.e("UserRepo", "      role: ${doc.getString("role")}")
                Log.e("UserRepo", "      name: ${doc.getString("name")}")
                Log.e("UserRepo", "      location: ${doc.getGeoPoint("location")}")
                Log.e("UserRepo", "      sitterProfile.isActive: ${doc.get("sitterProfile.isActive")}")
            }

            Log.e("UserRepo", "  Parsing documents to User objects...")

            val allUsers = snapshot.documents.mapNotNull { doc ->
                try {
                    val user = doc.toObject(User::class.java)?.copy(id = doc.id)
                    if (user != null) {
                        Log.e("UserRepo", "      Parsed: ${user.name}")
                        Log.e("UserRepo", "      Role: ${user.role}")
                        Log.e("UserRepo", "      Location: ${user.location}")
                        Log.e("UserRepo", "      SitterProfile: ${user.sitterProfile}")
                        Log.e("UserRepo", "      IsActive: ${user.sitterProfile?.active}")
                    } else {
                        Log.e("UserRepo", "      Failed to parse document ${doc.id}")
                    }
                    user
                } catch (e: Exception) {
                    Log.e("UserRepo", "      Exception parsing ${doc.id}: ${e.message}", e)
                    null
                }
            }

            Log.e("UserRepo", "  Total parsed users: ${allUsers.size}")

            Log.e("UserRepo", "  Filtering by distance...")

            val sitters = allUsers.filter { sitter ->
                val sitterLocation = sitter.location

                if (sitterLocation == null) {
                    Log.e("UserRepo", "      ${sitter.name}: location is NULL - FILTERED OUT")
                    false
                } else {
                    val distance = calculateDistance(location, sitterLocation)
                    val withinRadius = distance <= radiusKm

                    Log.e("UserRepo", "   ${if(withinRadius) "✅" else "❌"} ${sitter.name}:")
                    Log.e("UserRepo", "      Distance: $distance km")
                    Log.e("UserRepo", "      Limit: $radiusKm km")
                    Log.e("UserRepo", "      Within radius: $withinRadius")

                    withinRadius
                }
            }

            Log.e("UserRepo", "═══════════════════════════════")
            Log.e("UserRepo", " FINAL RESULT: ${sitters.size} sitters found")
            sitters.forEach { sitter ->
                Log.e("UserRepo", "    ${sitter.name} - ${sitter.email}")
            }
            Log.e("UserRepo", "═══════════════════════════════")

            Resource.Success(sitters)

        } catch (e: Exception) {
            Log.e("UserRepo", " EXCEPTION: ${e.message}", e)
            Resource.Error(e.message ?: "Failed to search sitters")
        }
    }

    override suspend fun updateFcmToken(userId: String, token: String): Resource<Unit> {
        return try {
            usersCollection.document(userId).update("fcmToken", token).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to update FCM token")
        }
    }

    private fun calculateDistance(point1: GeoPoint, point2: GeoPoint): Double {
        val earthRadius = 6371.0 // km
        val dLat = Math.toRadians(point2.latitude - point1.latitude)
        val dLon = Math.toRadians(point2.longitude - point1.longitude)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(point1.latitude)) *
                cos(Math.toRadians(point2.latitude)) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadius * c
    }
}