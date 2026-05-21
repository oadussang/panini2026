package dev.klonima.panini2026.feature.auth.data

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.auth.FirebaseUser
import dev.gitlive.firebase.auth.auth
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Thin wrapper around `Firebase.auth` so the rest of the auth feature does not
 * import GitLive types directly. Keeps the seam testable: data tests can fake
 * this interface; only `FirebaseAuthSource` itself talks to the real SDK.
 */
class FirebaseAuthSource {
    /** Emits the current FirebaseUser (or null) and re-emits on every auth state change. */
    val authStateFlow: Flow<FirebaseUser?> = Firebase.auth.authStateChanged.map { it }

    /** Returns the cached current user without going through the auth-state flow. */
    fun currentUser(): FirebaseUser? = Firebase.auth.currentUser

    /**
     * Signs in anonymously and returns the resulting user. Surfaces SDK exceptions
     * directly so callers can wrap them in `AppResult.Failure`.
     */
    suspend fun signInAnonymously(): FirebaseUser {
        val result = Firebase.auth.signInAnonymously()
        return result.user ?: error("signInAnonymously returned no user")
    }
}
