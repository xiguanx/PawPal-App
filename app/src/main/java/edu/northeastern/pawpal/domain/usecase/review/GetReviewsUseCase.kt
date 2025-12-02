package edu.northeastern.pawpal.domain.usecase.review

import edu.northeastern.pawpal.data.model.Review
import edu.northeastern.pawpal.domain.repository.IReviewRepository
import edu.northeastern.pawpal.domain.util.Resource

class GetReviewsUseCase(
    private val reviewRepository: IReviewRepository
) {
    suspend operator fun invoke(sitterId: String): Resource<List<Review>> {
        if (sitterId.isBlank()) {
            return Resource.Error("Sitter ID is required")
        }
        return reviewRepository.getReviewsForSitter(sitterId)
    }
}