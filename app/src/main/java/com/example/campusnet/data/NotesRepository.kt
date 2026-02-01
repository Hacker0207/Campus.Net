package com.example.campusnet.data

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Firestore-backed notes: approved list for students, pending for faculty.
 */
class NotesRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val notesRef = firestore.collection(FirestorePaths.NOTES)

    fun approvedNotesFlow(): Flow<List<Note>> = callbackFlow {
        val registration = notesRef
            .whereEqualTo(FirestorePaths.NoteFields.STATUS, NoteStatus.APPROVED.name)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    doc.toNote(doc.id)
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { registration.remove() }
    }

    fun pendingNotesFlow(): Flow<List<Note>> = callbackFlow {
        val registration = notesRef
            .whereEqualTo(FirestorePaths.NoteFields.STATUS, NoteStatus.PENDING.name)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    doc.toNote(doc.id)
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { registration.remove() }
    }

    suspend fun setNoteStatus(noteId: String, status: NoteStatus, reviewedBy: String?): Result<Unit> = runCatching {
        firestore.collection(FirestorePaths.NOTES).document(noteId).update(
            mapOf(
                FirestorePaths.NoteFields.STATUS to status.name,
                FirestorePaths.NoteFields.REVIEWED_BY to (reviewedBy ?: ""),
                FirestorePaths.NoteFields.REVIEWED_AT to System.currentTimeMillis()
            )
        ).await()
    }
}

private fun DocumentSnapshot.toNote(id: String): Note? {
    val title = getString(FirestorePaths.NoteFields.TITLE) ?: return null
    val uploadedBy = getString(FirestorePaths.NoteFields.UPLOADED_BY) ?: ""
    val createdAt = getLong(FirestorePaths.NoteFields.CREATED_AT) ?: 0L
    val status = (getString(FirestorePaths.NoteFields.STATUS) ?: NoteStatus.PENDING.name).let {
        try { NoteStatus.valueOf(it) } catch (_: Exception) { NoteStatus.PENDING }
    }
    return Note(
        id = id,
        title = title,
        subject = getString(FirestorePaths.NoteFields.SUBJECT),
        uploadedBy = uploadedBy,
        uploadedByName = getString(FirestorePaths.NoteFields.UPLOADED_BY_NAME),
        downloadUrl = getString(FirestorePaths.NoteFields.DOWNLOAD_URL),
        status = status,
        createdAt = createdAt,
        reviewedBy = getString(FirestorePaths.NoteFields.REVIEWED_BY),
        reviewedAt = getLong(FirestorePaths.NoteFields.REVIEWED_AT)
    )
}
