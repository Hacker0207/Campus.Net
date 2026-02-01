package com.example.campusnet.data

/**
 * Note approval status for display (status badges, color-coded).
 */
enum class NoteStatus {
    PENDING,
    APPROVED,
    REJECTED
}

/**
 * Note document in Firestore (e.g. /notes/{noteId}).
 */
data class Note(
    val id: String,
    val title: String,
    val subject: String?,
    val uploadedBy: String,
    val uploadedByName: String?,
    val downloadUrl: String?,
    val status: NoteStatus,
    val createdAt: Long,
    val reviewedBy: String? = null,
    val reviewedAt: Long? = null
)
