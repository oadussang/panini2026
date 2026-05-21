package dev.klonima.panini2026.feature.album.api

import kotlinx.coroutines.flow.Flow

/**
 * Public port for the album feature.
 *
 * This is the ONLY type that other features should import from
 * `:feature:album:*`. Everything in `domain`, `data`, `presentation`, and `di`
 * is implementation detail.
 *
 * Used by [feature:compare] to read another user's owned set and detect
 * tradeable stickers (I miss it, friend has it).
 */
interface AlbumApi {
    /**
     * Reactive stream of the set of sticker ids the given user currently owns.
     *
     * - Emits an initial snapshot on subscription.
     * - Emits updated snapshots as remote data changes.
     * - The set keys are canonical sticker ids (see `Sticker.id` in
     *   `:feature:catalog:api`).
     *
     * @param userId the user whose album we observe. Pass the current user's
     *   uid to observe my own album, or a friend's uid when checking trades.
     */
    fun observeOwned(userId: String): Flow<Set<String>>
}
