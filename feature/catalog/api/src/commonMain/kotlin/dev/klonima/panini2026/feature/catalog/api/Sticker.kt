package dev.klonima.panini2026.feature.catalog.api

import kotlinx.serialization.Serializable

/**
 * A single sticker in the FIFA World Cup 2026 Panini album.
 *
 * Identity is the canonical `id`. All other fields are display data and may be
 * overridden by the remote catalog. The `id` format convention is
 * `FWC_<TEAM_OR_GROUP>_<NN>`. Stable across catalog versions — never recycle.
 *
 * `confederation` and `group` are `null` for non-team stickers (MASCOT, LEGEND,
 * SPECIAL). The album UI uses them to drive two horizontal filter rows; when
 * either filter is active, stickers with `null` in that field are hidden.
 */
@Serializable
data class Sticker(
    val id: String,
    val team: String,
    val number: Int,
    val name: String,
    val category: Category,
    val confederation: Confederation? = null,
    val group: String? = null,
)

@Serializable
enum class Category {
    PLAYER,
    TEAM_BADGE,
    STADIUM,
    MASCOT,
    LEGEND,
    SPECIAL,
}

/**
 * FIFA confederation a team belongs to. The album UI shows these as a
 * horizontal chip row using the localized [region] label.
 */
@Serializable
enum class Confederation(val region: String) {
    CONMEBOL("Sudamérica"),
    UEFA("Europa"),
    CAF("África"),
    AFC("Asia"),
    CONCACAF("Norteamérica"),
    OFC("Oceanía"),
}
