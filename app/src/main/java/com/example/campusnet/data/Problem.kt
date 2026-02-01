package com.example.campusnet.data

/**
 * Problem / help request status for peer-to-peer assistance.
 */
enum class ProblemStatus {
    OPEN,
    IN_PROGRESS,
    RESOLVED,
    CLOSED
}

/**
 * Problem submission for peer-to-peer assistance (Firestore).
 */
data class Problem(
    val id: String,
    val title: String,
    val description: String,
    val submittedBy: String,
    val submittedByName: String?,
    val status: ProblemStatus,
    val createdAt: Long,
    val category: String? = null,
    val assignedTo: String? = null,
    val resolvedAt: Long? = null
)
