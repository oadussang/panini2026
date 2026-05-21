package dev.klonima.panini2026.feature.compare.domain

import dev.klonima.panini2026.feature.album.api.AlbumApi
import dev.klonima.panini2026.feature.catalog.api.CatalogApi
import dev.klonima.panini2026.feature.duplicates.api.DuplicatesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

/**
 * Computes the live list of stickers a friend could trade to the current user.
 *
 * Composes three reactive sources:
 *  - the full sticker catalog (so we have display data for each id),
 *  - the current user's owned-set (the stickers they have already pasted),
 *  - the friend's duplicates map (stickerId -> extra copies the friend holds).
 *
 * Inclusion rule per sticker `s`:
 *   `s.id !in myOwned && (friendDuplicates[s.id] ?: 0) >= 1`
 *
 * The output is sorted by `team` then by `number` so the UI can render a
 * deterministic, scannable list.
 *
 * The returned flow re-emits whenever any input flow emits a new value
 * (powered by [combine]). It does not throw on empty inputs — an empty
 * catalog, missing duplicates map, etc. all yield an empty list.
 *
 * Pure / side-effect-free: this use case lives in `domain` because it
 * encapsulates the cross-feature business rule, not a data source. The Phase 4
 * brief is explicit that `:feature:compare:data` has no source of its own.
 */
class ComputeTradeableUseCase(
    private val catalog: CatalogApi,
    private val album: AlbumApi,
    private val duplicates: DuplicatesApi,
) {
    operator fun invoke(myUserId: String, friendUserId: String): Flow<List<TradeableSticker>> =
        combine(
            catalog.stickers,
            album.observeOwned(myUserId),
            duplicates.observeDuplicates(friendUserId),
        ) { stickers, myOwned, friendDuplicates ->
            stickers
                .asSequence()
                .filter { it.id !in myOwned }
                .mapNotNull { sticker ->
                    val count = friendDuplicates[sticker.id] ?: 0
                    if (count >= 1) TradeableSticker(sticker, count) else null
                }
                .sortedWith(compareBy({ it.sticker.team }, { it.sticker.number }))
                .toList()
        }
}
