package edu.northeastern.pawpal.domain.usecase.pet

import edu.northeastern.pawpal.data.model.Pet
import edu.northeastern.pawpal.data.model.PetSize
import edu.northeastern.pawpal.data.model.PetType
import edu.northeastern.pawpal.domain.repository.IPetRepository
import edu.northeastern.pawpal.domain.util.Resource
import com.google.firebase.Timestamp

class AddPetUseCase(
    private val petRepository: IPetRepository
) {
    suspend operator fun invoke(
        ownerId: String,
        name: String,
        type: PetType,
        breed: String,
        age: Int,
        size: PetSize,
        specialNeeds: String,
        photoUrl: String
    ): Resource<String> {
        // Validate inputs
        if (ownerId.isBlank()) {
            return Resource.Error("Owner ID is required")
        }
        if (name.isBlank()) {
            return Resource.Error("Pet name is required")
        }
        if (name.length < 2) {
            return Resource.Error("Pet name must be at least 2 characters")
        }
        if (age < 0) {
            return Resource.Error("Age cannot be negative")
        }
        if (age > 30) {
            return Resource.Error("Please enter a valid age")
        }

        val pet = Pet(
            ownerId = ownerId,
            name = name,
            type = type,
            breed = breed,
            age = age,
            size = size,
            specialNeeds = specialNeeds,
            photoUrl = photoUrl,
            createdAt = Timestamp.now()
        )

        return petRepository.addPet(pet)
    }
}