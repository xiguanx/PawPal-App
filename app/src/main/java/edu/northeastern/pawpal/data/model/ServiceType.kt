package edu.northeastern.pawpal.data.model

enum class ServiceType(val displayName: String) {
    PET_SITTING("Pet Sitting"),
    DOG_WALKING("Dog Walking"),
    OVERNIGHT_CARE("Overnight Care"),
    DROP_IN_VISITS("Drop-in Visits"),
    GROOMING("Grooming");

    companion object {
        fun fromDisplayName(name: String): ServiceType {
            return values().find { it.displayName == name } ?: PET_SITTING
        }
    }
}