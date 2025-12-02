package edu.northeastern.pawpal.domain.usecase.pet

import edu.northeastern.pawpal.data.model.Pet
import edu.northeastern.pawpal.domain.repository.IPetRepository
import edu.northeastern.pawpal.domain.util.Resource

class GetPetsUseCase(
    private val petRepository: IPetRepository
) {
    suspend operator fun invoke(ownerId: String): Resource<List<Pet>> {
        if (ownerId.isBlank()) {
            return Resource.Error("Owner ID is required")
        }
        return petRepository.getPets(ownerId)
    }
}