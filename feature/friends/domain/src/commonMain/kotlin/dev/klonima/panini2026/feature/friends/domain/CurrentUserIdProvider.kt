package dev.klonima.panini2026.feature.friends.domain

/**
 * Reads "who am I" without forcing the friends domain to depend on the full
 * `feature:auth:api` surface. Implementations adapt `AuthApi.currentUser` to
 * a one-shot suspend call.
 *
 * Keeping this in domain (rather than data) means the use-case tests can use
 * a trivial in-memory implementation without dragging in coroutines/Flow.
 */
fun interface CurrentUserIdProvider {
    /** Returns the current user id; throws if no one is signed in. */
    suspend operator fun invoke(): String
}
