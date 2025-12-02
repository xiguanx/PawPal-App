package edu.northeastern.pawpal.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import edu.northeastern.pawpal.data.model.Pet
import edu.northeastern.pawpal.domain.repository.IPetRepository
import edu.northeastern.pawpal.domain.util.Resource
import kotlinx.coroutines.tasks.await

class PetRepositoryImpl (
    private val firestore: FirebaseFirestore
) : IPetRepository {

    private val usersCollection = firestore.collection("users")

    private fun getPetsCollection(ownerId: String) =
        usersCollection.document(ownerId).collection("pets")

    override suspend fun addPet(pet: Pet): Resource<String> {
        return try {
            val docRef = getPetsCollection(pet.ownerId).add(pet).await()
            Resource.Success(docRef.id)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to add pet")
        }
    }

    override suspend fun getPets(ownerId: String): Resource<List<Pet>> {
        return try {
            val snapshot = getPetsCollection(ownerId).get().await()
            val pets = snapshot.documents.mapNotNull { doc ->
                doc.toObject(Pet::class.java)?.copy(id = doc.id)
            }
            Resource.Success(pets)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to fetch pets")
        }
    }

    override suspend fun getPet(ownerId: String, petId: String): Resource<Pet> {
        return try {
            val snapshot = getPetsCollection(ownerId).document(petId).get().await()
            val pet = snapshot.toObject(Pet::class.java)
            pet?.let {
                Resource.Success(it.copy(id = snapshot.id))
            } ?: Resource.Error("Pet not found")
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to fetch pet")
        }
    }

    override suspend fun updatePet(pet: Pet): Resource<Unit> {
        return try {
            getPetsCollection(pet.ownerId).document(pet.id).set(pet).await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to update pet")
        }
    }

    override suspend fun deletePet(ownerId: String, petId: String): Resource<Unit> {
        return try {
            getPetsCollection(ownerId).document(petId).delete().await()
            Resource.Success(Unit)
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Failed to delete pet")
        }
    }
}