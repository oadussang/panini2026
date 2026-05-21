package dev.klonima.panini2026.feature.duplicates.data

import kotlinx.coroutines.flow.Flow

/**
 * Internal abstraction over the remote backing store.
 *
 * Why an interface and not just [FirebaseDuplicatesSource]? Same reasoning as
 * `AlbumRemoteSource` in the album feature: lets us swap a fake in
 * `commonTest` without depending on the GitLive SDK's runtime requirements
 * (`google-services.json`, Firebase init).
 *
 * Production binding lives in `DuplicatesModule` (Koin).
 */
interface DuplicatesRemoteSource {
    /**
     * Reactive stream of `stickerId -> count` for [userId].
     *
     * The map is sparse: entries with no stored value are absent. Backends
     * that store a literal `0` should be considered buggy — writers should
     * delete instead. Readers defensively filter `<= 0` just in case.
     */
    fun observeDuplicates(userId: String): Flow<Map<String, Int>>

    /**
     * Write [count] (or delete if [count] <= 0) for [stickerId] under
     * [userId]'s subtree.
     */
    suspend fun setCount(userId: String, stickerId: String, count: Int)
}
