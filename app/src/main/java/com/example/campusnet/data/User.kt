package com.example.campusnet.data

/**
 * User role in Campus Net - Poornima University.
 */
enum class UserRole {
    STUDENT,
    FACULTY,
    ADMIN
}

/**
 * Approval status for user accounts (real-time from Firestore).
 */
enum class ApprovalStatus {
    PENDING,
    APPROVED,
    REJECTED
}

/**
 * User profile stored in Firestore under /users/{uid}.
 */
data class CampusUser(
    val uid: String,
    val email: String,
    val displayName: String?,
    val role: UserRole,
    val approvalStatus: ApprovalStatus,
    val createdAt: Long = System.currentTimeMillis()
) {
    val isApproved: Boolean get() = approvalStatus == ApprovalStatus.APPROVED
    val isPending: Boolean get() = approvalStatus == ApprovalStatus.PENDING
}
