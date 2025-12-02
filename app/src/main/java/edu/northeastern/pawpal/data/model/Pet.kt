package edu.northeastern.pawpal.data.model

import com.google.firebase.Timestamp

data class Pet(
    val id: String = "",
    val ownerId: String = "",
    val name: String = "",
    val type: PetType = PetType.DOG,
    val breed: String = "",
    val age: Int = 0,
    val size: PetSize = PetSize.MEDIUM,
    val specialNeeds: String = "",
    val photoUrl: String = "",
    val createdAt: Timestamp = Timestamp.now()
)

enum class PetType {
    DOG,
    CAT,
    BIRD,
    RABBIT,
    OTHER
}

enum class PetSize {
    SMALL,
    MEDIUM,
    LARGE
}