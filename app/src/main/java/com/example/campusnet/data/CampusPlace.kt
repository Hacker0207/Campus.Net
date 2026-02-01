package com.example.campusnet.data

/**
 * Campus location for navigation (admin-managed).
 */
data class CampusPlace(
    val id: String,
    val name: String,
    val description: String?,
    val latitude: Double,
    val longitude: Double,
    val floor: String? = null,
    val building: String? = null,
    val order: Int = 0
)
