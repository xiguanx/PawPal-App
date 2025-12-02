package edu.northeastern.pawpal.domain.usecase.pet

import edu.northeastern.pawpal.domain.repository.IPetRepository
import edu.northeastern.pawpal.domain.util.Resource

class DeletePetUseCase(
    private val petRepository: IPetRepository
) {
    suspend operator fun invoke(ownerId: String, petId: String): Resource<Unit> {
        if (ownerId.isBlank()) {
            return Resource.Error("Owner ID is required")
        }
        if (petId.isBlank()) {
            return Resource.Error("Pet ID is required")
        }
        return petRepository.deletePet(ownerId, petId)
    }
}