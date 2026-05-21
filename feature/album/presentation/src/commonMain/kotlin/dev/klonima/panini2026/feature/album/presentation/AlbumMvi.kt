package dev.klonima.panini2026.feature.album.presentation

import dev.klonima.panini2026.feature.catalog.api.Confederation
import dev.klonima.panini2026.feature.catalog.api.Sticker

/**
 * Top-level mode of the Album screen. Mutually exclusive — only one chip is
 * selected at a time. Combines with [AlbumState.selectedGroup] (and the hidden
 * [AlbumState.selectedConfederation]) for filtering.
 *
 *  - [All]:        every sticker (teams + FWC + CC), grouped by team code.
 *  - [CocaCola]:   only Coca-Cola legend stickers (team == "CC").
 *  - [Fwc]:        only tournament intro/history stickers (team == "FWC").
 *  - [Alphabetic]: only team stickers, sorted A→Z by `Sticker.name`,
 *                  bypassing the album's group-page layout.
 */
enum class AlbumViewMode {
    All,
    CocaCola,
    Fwc,
    Alphabetic,
}

/**
 * UI state for [AlbumScreen].
 *
 * `selectedConfederation` is currently always `null` (UI chip row hidden) but
 * the field stays so we can reintroduce regional filtering later without
 * breaking the store/reducer surface.
 */
data class AlbumState(
    val loading: Boolean = true,
    val stickers: List<Sticker> = emptyList(),
    val owned: Set<String> = emptySet(),
    val viewMode: AlbumViewMode = AlbumViewMode.All,
    val selectedConfederation: Confederation? = null,
    val selectedGroup: String? = null,
    val error: String? = null,
)

sealed interface AlbumIntent {
    data object Refresh : AlbumIntent
    data class ToggleOwned(val stickerId: String) : AlbumIntent
    data class SetViewMode(val mode: AlbumViewMode) : AlbumIntent
    data class SelectConfederation(val confederation: Confederation?) : AlbumIntent
    data class SelectGroup(val group: String?) : AlbumIntent
}

sealed interface AlbumEffect {
    data class ShowError(val message: String) : AlbumEffect
}
