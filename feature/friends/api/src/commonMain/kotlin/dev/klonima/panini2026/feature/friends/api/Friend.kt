package dev.klonima.panini2026.feature.friends.api

/**
 * A peer the current user is connected to (or pending connection with).
 *
 * `displayName` is the friend's own profile name (currently unused since
 * anonymous users do not set one). `nickname` is an alias the CURRENT user
 * sets locally for THIS friend — stored at `/friendsNicknames/{me}/{them}` so
 * it follows the user across devices. Both can be null; UI should prefer
 * `nickname ?: displayName ?: friendCode` when rendering.
 */
data class Friend(
    val userId: String,
    val friendCode: String,
    val displayName: String?,
    val nickname: String? = null,
)
