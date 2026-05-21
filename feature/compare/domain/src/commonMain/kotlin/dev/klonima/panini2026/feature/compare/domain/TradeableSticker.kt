package dev.klonima.panini2026.feature.compare.domain

import dev.klonima.panini2026.feature.catalog.api.Sticker

/**
 * A sticker the current user is missing (not in their album) that a specific
 * friend has duplicated (count >= 1) and would therefore be willing to trade.
 *
 * Both halves are exposed: the full [Sticker] (so the UI can render team /
 * number / name without re-joining against the catalog) and the friend's
 * duplicate count (so the UI can hint "x3" badges).
 */
data class TradeableSticker(
    val sticker: Sticker,
    val friendDuplicateCount: Int,
)
