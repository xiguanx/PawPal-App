package edu.northeastern.pawpal.domain.repository

import edu.northeastern.pawpal.data.model.Pet
import edu.northeastern.pawpal.domain.util.Resource

interface IPetRepository {
    suspend fun addPet(pet: Pet): Resource<String>
    suspend fun getPets(ownerId: String): Resource<List<Pet>>
    suspend fun getPet(ownerId: String, petId: String): Resource<Pet>
    suspend fun updatePet(pet: Pet): Resource<Unit>
    suspend fun deletePet(ownerId: String, petId: String): Resource<Unit>
}