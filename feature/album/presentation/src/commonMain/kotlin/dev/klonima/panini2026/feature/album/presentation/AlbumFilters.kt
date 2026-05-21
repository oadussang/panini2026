package dev.klonima.panini2026.feature.album.presentation

import dev.klonima.panini2026.feature.catalog.api.Confederation
import dev.klonima.panini2026.feature.catalog.api.Sticker

/**
 * Pure helpers for the Album feature — filtering and sorting only. Kept in a
 * separate file (no `@Composable`) so they can be exercised by unit tests
 * without an Android / Compose runtime.
 */

/**
 * Order in which Panini lays out teams in the physical album insert. Each
 * line is one group (A→L), four teams per group in the order they appear on
 * the page. Used by [groupByTeam] in `All` mode so on-screen sequence mirrors
 * the booklet you're checking off from.
 */
val ALBUM_TEAM_ORDER: List<String> = listOf(
    "MEX", "RSA", "KOR", "CZE",   // A
    "CAN", "BIH", "QAT", "SUI",   // B
    "BRA", "MAR", "HAI", "SCO",   // C
    "USA", "PAR", "AUS", "TUR",   // D
    "GER", "CUW", "CIV", "ECU",   // E
    "NED", "JPN", "SWE", "TUN",   // F
    "BEL", "EGY", "IRN", "NZL",   // G
    "ESP", "CPV", "KSA", "URU",   // H
    "FRA", "SEN", "IRQ", "NOR",   // I
    "ARG", "ALG", "AUT", "JOR",   // J
    "POR", "COD", "UZB", "COL",   // K
    "ENG", "CRO", "GHA", "PAN",   // L
)

internal fun albumOrderRank(team: String): Int {
    if (team == "FWC") return -1                   // intro section first
    if (team == "CC") return Int.MAX_VALUE         // Coca-Cola legends last
    val idx = ALBUM_TEAM_ORDER.indexOf(team)
    return if (idx >= 0) idx else 9999             // unknown team → after known
}

internal fun applyFilters(
    stickers: List<Sticker>,
    viewMode: AlbumViewMode,
    confederation: Confederation?,
    group: String?,
): List<Sticker> = stickers.asSequence()
    .filter { sticker ->
        when (viewMode) {
            AlbumViewMode.All        -> true
            AlbumViewMode.CocaCola   -> sticker.team == "CC"
            AlbumViewMode.Fwc        -> sticker.team == "FWC"
            // Alphabetic hides FWC + CC, leaving only team stickers (which the
            // grid then sorts by team code = alphabetical).
            AlbumViewMode.Alphabetic -> sticker.team != "FWC" && sticker.team != "CC"
        }
    }
    .filter { confederation == null || it.confederation == confederation }
    .filter { group == null || it.group == group }
    .toList()

internal fun groupByTeam(
    stickers: List<Sticker>,
    viewMode: AlbumViewMode,
): List<Pair<String, List<Sticker>>> {
    val comparator: Comparator<Sticker> = when (viewMode) {
        AlbumViewMode.Alphabetic -> compareBy({ it.team }, { it.number })
        else -> compareBy<Sticker> { albumOrderRank(it.team) }.thenBy { it.number }
    }
    return stickers.asSequence()
        .sortedWith(comparator)
        .groupBy { it.team }
        .toList()
}
