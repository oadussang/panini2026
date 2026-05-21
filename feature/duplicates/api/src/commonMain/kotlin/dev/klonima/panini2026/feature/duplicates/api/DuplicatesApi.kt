package dev.klonima.panini2026.feature.duplicates.api

import kotlinx.coroutines.flow.Flow

/**
 * Public port for the duplicates feature.
 *
 * This is the ONLY type other features should import from
 * `:feature:duplicates:*`. Everything in `domain`, `data`, `presentation`,
 * and `di` is implementation detail.
 *
 * Used by [feature:compare] to read a friend's duplicate counts and propose
 * trades ("they have N copies of a sticker you are missing").
 */
interface DuplicatesApi {
    /**
     * Reactive stream of duplicate counts for [userId].
     *
     * The map is sparse: only sticker ids with count >= 1 are present. A count
     * of 0 collapses to "no entry" — the data source removes the node entirely
     * when a user decrements past their last copy.
     *
     * - Emits an initial snapshot on subscription.
     * - Emits updated snapshots on every remote change.
     *
     * @param userId uid of the album owner. Pass your own uid for your dupes,
     *   or a friend's uid when computing tradeable stickers.
     */
    fun observeDuplicates(userId: String): Flow<Map<String, Int>>
}
