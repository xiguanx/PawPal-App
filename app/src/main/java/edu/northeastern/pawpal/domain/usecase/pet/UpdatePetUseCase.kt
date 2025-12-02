package edu.northeastern.pawpal.domain.usecase.pet

import edu.northeastern.pawpal.data.model.Pet
import edu.northeastern.pawpal.domain.repository.IPetRepository
import edu.northeastern.pawpal.domain.util.Resource

class UpdatePetUseCase(
    private val petRepository: IPetRepository
) {
    suspend operator fun invoke(pet: Pet): Resource<Unit> {
        if (pet.name.isBlank()) {
            return Resource.Error("Pet name is required")
        }
        if (pet.age < 0) {
            return Resource.Error("Age cannot be negative")
        }
        return petRepository.updatePet(pet)
    }
}