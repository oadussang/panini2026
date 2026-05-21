package dev.klonima.panini2026.feature.auth.domain

/**
 * Domain-level port for atomic friend-code allocation.
 *
 * Decoupled from the Firebase SDK so [GenerateFriendCodeUseCase] can be unit-tested
 * with an in-memory fake. The real implementation lives in
 * `dev.klonima.panini2026.feature.auth.data.FirebaseUserProfileSource` and performs a multi-path
 * `updateChildren` write to `/codes/{code}` + `/users/{userId}`.
 */
interface CodesSource {
    /**
     * Returns the userId currently owning [code], or `null` if [code] is free.
     */
    suspend fun lookupCodeOwner(code: String): String?

    /**
     * Atomically claims [code] for [userId] and writes the user profile
     * (`code` + `createdAt` epoch seconds).
     *
     * Implementations MUST use a single multi-path write (Firebase `updateChildren`)
     * to prevent partial writes if the process dies mid-operation.
     *
     * @return `true` on successful claim, `false` if a concurrent writer beat us to
     *         the code (in which case the caller should retry with a fresh code).
     */
    suspend fun claimCodeAtomically(code: String, userId: String, createdAtEpochSec: Long): Boolean
}
