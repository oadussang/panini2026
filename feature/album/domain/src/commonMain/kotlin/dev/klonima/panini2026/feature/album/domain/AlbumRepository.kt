package dev.klonima.panini2026.feature.album.domain

import kotlinx.coroutines.flow.Flow

/**
 * Domain-layer port for the album feature.
 *
 * The data module provides the implementation; the presentation module consumes
 * this through use cases. The public `AlbumApi` in `:feature:album:api` exposes
 * only the read-side projection (`observeOwned`) — writes live here because they
 * are an internal concern: only my own album should be mutable from the UI.
 *
 * The implementation in `:feature:album:data` satisfies both
 * [AlbumRepository] and [dev.klonima.panini2026.feature.album.api.AlbumApi].
 */
interface AlbumRepository {
    /**
     * Reactive stream of owned sticker ids for [userId]. Mirrors
     * [dev.klonima.panini2026.feature.album.api.AlbumApi.observeOwned] so internal code can
     * stay on the repository surface without crossing the api boundary.
     */
    fun observeOwned(userId: String): Flow<Set<String>>

    /**
     * Mark [stickerId] as owned ([owned] = true) or not owned ([owned] = false)
     * for the currently authenticated user.
     *
     * Implementations write to the current user's path only — security rules
     * enforce this server-side. The flow returned by [observeOwned] will emit
     * the new snapshot once the remote round-trips (or immediately if the
     * Firebase offline cache is on).
     */
    suspend fun setOwned(stickerId: String, owned: Boolean)
}
