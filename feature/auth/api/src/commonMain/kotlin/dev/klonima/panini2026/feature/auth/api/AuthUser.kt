package dev.klonima.panini2026.feature.auth.api

/**
 * Authenticated user as visible to the rest of the app.
 *
 * `friendCode` is the 6-character uppercase alphanumeric code (without `0/O/1/I/L`)
 * displayed to the user and used by peers to send friend requests. `createdAtEpochSec`
 * is the server-assigned creation timestamp in seconds since Unix epoch.
 */
data class AuthUser(
    val id: String,
    val friendCode: String,
    val displayName: String?,
    val createdAtEpochSec: Long,
)
