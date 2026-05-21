package dev.klonima.panini2026.feature.duplicates.domain

import kotlinx.coroutines.flow.Flow

/**
 * Domain-layer port for the duplicates feature.
 *
 * Mirrors [dev.klonima.panini2026.feature.duplicates.api.DuplicatesApi] on the read side
 * and adds a single mutator [setCount]. Writes only target the current user's
 * subtree — the implementation captures the uid at construction time so
 * callers cannot accidentally write into another user's data.
 */
interface DuplicatesRepository {

    /**
     * Reactive map of sticker id -> count (always >= 1) for [userId].
     */
    fun observeDuplicates(userId: String): Flow<Map<String, Int>>

    /**
     * Set the duplicate count for [stickerId] for the current user.
     *
     * If [count] is 0 (or negative — treated as 0), the entry is deleted from
     * the remote store rather than written as a literal `0`. Sparse storage
     * keeps the map small and makes "no entry" and "zero" indistinguishable
     * for downstream consumers.
     */
    suspend fun setCount(stickerId: String, count: Int)
}
