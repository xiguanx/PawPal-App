package edu.northeastern.pawpal.util

import com.google.firebase.firestore.GeoPoint
import kotlin.math.*

object DistanceCalculator {

    private const val EARTH_RADIUS_KM = 6371.0
    private const val EARTH_RADIUS_MILES = 3959.0

    /**
     * Calculate distance between two GeoPoints using Haversine formula
     * Returns distance in kilometers
     */
    fun calculateDistance(point1: GeoPoint, point2: GeoPoint): Double {
        val lat1 = Math.toRadians(point1.latitude)
        val lon1 = Math.toRadians(point1.longitude)
        val lat2 = Math.toRadians(point2.latitude)
        val lon2 = Math.toRadians(point2.longitude)

        val dLat = lat2 - lat1
        val dLon = lon2 - lon1

        val a = sin(dLat / 2).pow(2) +
                cos(lat1) * cos(lat2) *
                sin(dLon / 2).pow(2)

        val c = 2 * atan2(sqrt(a), sqrt(1 - a))

        return EARTH_RADIUS_KM * c
    }

    /**
     * Calculate distance in miles
     */
    fun calculateDistanceMiles(point1: GeoPoint, point2: GeoPoint): Double {
        val lat1 = Math.toRadians(point1.latitude)
        val lon1 = Math.toRadians(point1.longitude)
        val lat2 = Math.toRadians(point2.latitude)
        val lon2 = Math.toRadians(point2.longitude)

        val dLat = lat2 - lat1
        val dLon = lon2 - lon1

        val a = sin(dLat / 2).pow(2) +
                cos(lat1) * cos(lat2) *
                sin(dLon / 2).pow(2)

        val c = 2 * atan2(sqrt(a), sqrt(1 - a))

        return EARTH_RADIUS_MILES * c
    }

    /**
     * Format distance for display (km)
     */
    fun formatDistance(distanceKm: Double): String {
        return when {
            distanceKm < 0.1 -> "< 100 m"
            distanceKm < 1.0 -> "${(distanceKm * 1000).roundToInt()} m"
            distanceKm < 10.0 -> String.format("%.1f km", distanceKm)
            else -> "${distanceKm.roundToInt()} km"
        }
    }

    /**
     * Format distance for display (miles)
     */
    fun formatDistanceMiles(distanceMiles: Double): String {
        return when {
            distanceMiles < 0.1 -> "< 500 ft"
            distanceMiles < 1.0 -> "${(distanceMiles * 5280).roundToInt()} ft"
            distanceMiles < 10.0 -> String.format("%.1f mi", distanceMiles)
            else -> "${distanceMiles.roundToInt()} mi"
        }
    }

    /**
     * Check if a point is within a radius of another point
     */
    fun isWithinRadius(center: GeoPoint, point: GeoPoint, radiusKm: Double): Boolean {
        return calculateDistance(center, point) <= radiusKm
    }

    /**
     * Get bounding box for a given center and radius
     * Useful for geo queries
     */
    fun getBoundingBox(center: GeoPoint, radiusKm: Double): BoundingBox {
        val lat = Math.toRadians(center.latitude)
        val lon = Math.toRadians(center.longitude)
        val radiusRad = radiusKm / EARTH_RADIUS_KM

        val minLat = lat - radiusRad
        val maxLat = lat + radiusRad

        val deltaLon = asin(sin(radiusRad) / cos(lat))
        val minLon = lon - deltaLon
        val maxLon = lon + deltaLon

        return BoundingBox(
            minLatitude = Math.toDegrees(minLat),
            maxLatitude = Math.toDegrees(maxLat),
            minLongitude = Math.toDegrees(minLon),
            maxLongitude = Math.toDegrees(maxLon)
        )
    }

    data class BoundingBox(
        val minLatitude: Double,
        val maxLatitude: Double,
        val minLongitude: Double,
        val maxLongitude: Double
    )
}