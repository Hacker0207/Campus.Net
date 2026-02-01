package com.example.campusnet.data

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * Firestore-backed problems for peer-to-peer assistance.
 */
class ProblemsRepository {

    private val firestore = FirebaseFirestore.getInstance()
    private val problemsRef = firestore.collection(FirestorePaths.PROBLEMS)

    fun problemsByUserFlow(uid: String): Flow<List<Problem>> = callbackFlow {
        val registration = problemsRef
            .whereEqualTo(FirestorePaths.ProblemFields.SUBMITTED_BY, uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.mapNotNull { doc ->
                    doc.toProblem(doc.id)
                } ?: emptyList()
                trySend(list)
            }
        awaitClose { registration.remove() }
    }
}

private fun DocumentSnapshot.toProblem(id: String): Problem? {
    val title = getString(FirestorePaths.ProblemFields.TITLE) ?: return null
    val description = getString(FirestorePaths.ProblemFields.DESCRIPTION) ?: return null
    val submittedBy = getString(FirestorePaths.ProblemFields.SUBMITTED_BY) ?: return null
    val createdAt = getLong(FirestorePaths.ProblemFields.CREATED_AT) ?: 0L
    val status = (getString(FirestorePaths.ProblemFields.STATUS) ?: ProblemStatus.OPEN.name).let {
        try { ProblemStatus.valueOf(it) } catch (_: Exception) { ProblemStatus.OPEN }
    }
    return Problem(
        id = id,
        title = title,
        description = description,
        submittedBy = submittedBy,
        submittedByName = getString(FirestorePaths.ProblemFields.SUBMITTED_BY_NAME),
        status = status,
        createdAt = createdAt,
        category = getString(FirestorePaths.ProblemFields.CATEGORY),
        assignedTo = getString(FirestorePaths.ProblemFields.ASSIGNED_TO),
        resolvedAt = getLong(FirestorePaths.ProblemFields.RESOLVED_AT)
    )
}
