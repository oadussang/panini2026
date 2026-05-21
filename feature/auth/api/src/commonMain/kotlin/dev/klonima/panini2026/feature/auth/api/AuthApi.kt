package dev.klonima.panini2026.feature.auth.api

import kotlinx.coroutines.flow.Flow

/**
 * Public port for the auth feature.
 *
 * Consumers (other features, `composeApp`) only depend on this API; the implementation
 * is bound by [dev.klonima.panini2026.feature.auth.di.authModule]. Phase 4's compare feature reads
 * [currentUser] to obtain `id`, used when querying friend/album state.
 */
interface AuthApi {
    /**
     * Emits the currently signed-in user, or `null` when no user is authenticated yet.
     *
     * The flow stays subscribed for the lifetime of the collector and re-emits whenever
     * Firebase's auth state changes (sign-in, sign-out, anonymous upgrade).
     */
    val currentUser: Flow<AuthUser?>

    /**
     * Idempotent: returns the existing anonymous user if one is signed in, otherwise
     * performs anonymous sign-in and ensures a unique friend code is allocated.
     *
     * Should be the first call on app launch (typically from the onboarding screen).
     */
    suspend fun ensureSignedIn(): AuthUser

    /**
     * Synchronous read of the currently signed-in user's id, straight from
     * Firebase Auth's local cache. `null` when no user is signed in. Safe on
     * Main thread — critical for Koin factories that resolve on Main inside
     * `runBlocking { ... }` (album/duplicates) and cannot afford to subscribe
     * to a Flow that would re-enter Main via Firebase callbacks → deadlock.
     */
    fun currentUserIdOrNull(): String?
}
