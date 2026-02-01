package com.example.campusnet.data

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

/**
 * Real-time user profile and approval status from Firestore.
 */
class UserRepository {

    private val firestore = FirebaseFirestore.getInstance()

    fun userFlow(uid: String): Flow<CampusUser?> = callbackFlow {
        val ref = firestore.collection(FirestorePaths.USERS).document(uid)
        val registration: ListenerRegistration = ref.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(null)
                return@addSnapshotListener
            }
            val user = snapshot?.toObject(FirestoreUser::class.java)?.toCampusUser(uid)
            trySend(user)
        }
        awaitClose { registration.remove() }
    }

    suspend fun getCurrentUser(uid: String): CampusUser? = firestore
        .collection(FirestorePaths.USERS)
        .document(uid)
        .get()
        .await()
        .toObject(FirestoreUser::class.java)
        ?.toCampusUser(uid)

    suspend fun createOrUpdateUser(user: CampusUser): Result<Unit> = runCatching {
        firestore.collection(FirestorePaths.USERS).document(user.uid).set(
            mapOf(
                FirestorePaths.UserFields.EMAIL to user.email,
                FirestorePaths.UserFields.DISPLAY_NAME to user.displayName,
                FirestorePaths.UserFields.ROLE to user.role.name,
                FirestorePaths.UserFields.APPROVAL_STATUS to user.approvalStatus.name,
                FirestorePaths.UserFields.CREATED_AT to user.createdAt
            )
        ).await()
    }

    suspend fun setApprovalStatus(uid: String, status: ApprovalStatus): Result<Unit> = runCatching {
        firestore.collection(FirestorePaths.USERS).document(uid).update(
            mapOf(FirestorePaths.UserFields.APPROVAL_STATUS to status.name)
        ).await()
    }

    /** Pending users for admin queue (real-time). */
    fun pendingUsersFlow(): Flow<List<CampusUser>> = callbackFlow {
        val ref = firestore.collection(FirestorePaths.USERS)
            .whereEqualTo(FirestorePaths.UserFields.APPROVAL_STATUS, ApprovalStatus.PENDING.name)
        val registration = ref.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(emptyList())
                return@addSnapshotListener
            }
            val users = snapshot?.documents?.mapNotNull { doc ->
                doc.toObject(FirestoreUser::class.java)?.toCampusUser(doc.id)
            } ?: emptyList()
            trySend(users)
        }
        awaitClose { registration.remove() }
    }

    data class FirestoreUser(
        val email: String? = null,
        val displayName: String? = null,
        val role: String? = UserRole.STUDENT.name,
        val approvalStatus: String? = ApprovalStatus.PENDING.name,
        val createdAt: Long? = null
    ) {
        fun toCampusUser(uid: String) = CampusUser(
            uid = uid,
            email = email ?: "",
            displayName = displayName,
            role = UserRole.valueOf(role ?: UserRole.STUDENT.name),
            approvalStatus = ApprovalStatus.valueOf(approvalStatus ?: ApprovalStatus.PENDING.name),
            createdAt = createdAt ?: 0L
        )
    }
}
