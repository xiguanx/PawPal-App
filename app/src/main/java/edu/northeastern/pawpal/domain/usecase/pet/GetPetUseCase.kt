package edu.northeastern.pawpal.domain.usecase.pet

import edu.northeastern.pawpal.data.model.Pet
import edu.northeastern.pawpal.domain.repository.IPetRepository
import edu.northeastern.pawpal.domain.util.Resource

class GetPetUseCase(
    private val petRepository: IPetRepository
) {
    suspend operator fun invoke(ownerId: String, petId: String): Resource<Pet> {
        if (ownerId.isBlank()) {
            return Resource.Error("Owner ID is required")
        }
        if (petId.isBlank()) {
            return Resource.Error("Pet ID is required")
        }
        return petRepository.getPet(ownerId, petId)
    }
}