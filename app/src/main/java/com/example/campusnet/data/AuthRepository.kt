package com.example.campusnet.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/** Allowed email domain for Poornima University. */
const val POORNIMA_EMAIL_DOMAIN = "@poornima.edu.in"

/**
 * Handles Firebase Authentication with strict @poornima.edu.in validation.
 */
interface AuthRepository {
    val currentUser: FirebaseUser?
    val currentUserFlow: Flow<FirebaseUser?>
    fun isPoornimaEmail(email: String): Boolean
    suspend fun signIn(email: String, password: String): Result<FirebaseUser>
    suspend fun signUp(email: String, password: String, displayName: String?): Result<FirebaseUser>
    fun signOut()
}

class AuthRepositoryImpl @Inject constructor() : AuthRepository {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()

    override val currentUser: FirebaseUser?
        get() = auth.currentUser

    override val currentUserFlow: Flow<FirebaseUser?>
        get() = callbackFlow {
            val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser) }
            auth.addAuthStateListener(listener)
            awaitClose { auth.removeAuthStateListener(listener) }
        }

    override fun isPoornimaEmail(email: String): Boolean =
        email.trim().lowercase().endsWith(POORNIMA_EMAIL_DOMAIN)

    override suspend fun signIn(email: String, password: String): Result<FirebaseUser> = runCatching {
        if (!isPoornimaEmail(email)) {
            throw IllegalArgumentException("Only @poornima.edu.in email addresses are allowed.")
        }
        auth.signInWithEmailAndPassword(email.trim(), password).await().user!!
    }

    override suspend fun signUp(email: String, password: String, displayName: String?): Result<FirebaseUser> = runCatching {
        if (!isPoornimaEmail(email)) {
            throw IllegalArgumentException("Only @poornima.edu.in email addresses are allowed.")
        }
        auth.createUserWithEmailAndPassword(email.trim(), password).await().user!!
    }

    override fun signOut() = auth.signOut()
}
