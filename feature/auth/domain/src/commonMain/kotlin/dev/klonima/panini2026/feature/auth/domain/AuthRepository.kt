package dev.klonima.panini2026.feature.auth.domain

import dev.klonima.panini2026.core.result.AppResult
import dev.klonima.panini2026.feature.auth.api.AuthUser
import kotlinx.coroutines.flow.Flow

/**
 * Domain port for the auth feature. The data module provides the implementation.
 *
 * The repository owns the side-effecting Firebase interaction; use cases (e.g.
 * [EnsureSignedInUseCase], [GenerateFriendCodeUseCase]) coordinate higher-level
 * intent on top of it.
 */
interface AuthRepository {
    /** Mirrors the Firebase auth state. `null` when no user is signed in. */
    val currentUser: Flow<AuthUser?>

    /** Sign in anonymously. Returns the resulting Firebase user id. */
    suspend fun signInAnonymously(): AppResult<String>

    /**
     * Returns the user id of the currently signed-in user without triggering sign-in.
     * `null` if no user is currently signed in.
     */
    suspend fun currentUserId(): String?

    /**
     * Synchronous variant of [currentUserId]. Reads Firebase Auth's locally
     * cached user id without suspending; used by Koin factories that resolve
     * on Main thread inside `runBlocking { ... }` and cannot afford a
     * dispatch-and-wait round-trip.
     */
    fun currentUserIdOrNull(): String?

    /**
     * Reads the friend code already stored at `/users/{userId}/code`, or `null`
     * when no code has been allocated yet (fresh anonymous user).
     */
    suspend fun readExistingFriendCode(userId: String): AppResult<String?>

    /**
     * Reads the full [AuthUser] profile by combining auth identity with `/users/{userId}`.
     * Returns failure if the profile is missing.
     */
    suspend fun readUserProfile(userId: String): AppResult<AuthUser>
}
