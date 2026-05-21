package dev.klonima.panini2026.feature.album.presentation

import dev.klonima.panini2026.feature.catalog.api.Category
import dev.klonima.panini2026.feature.catalog.api.Confederation
import dev.klonima.panini2026.feature.catalog.api.Sticker

/**
 * Shared sample fixtures used by `@Preview` functions in this module. Kept
 * `internal` and out of the production source set's main pipeline (no
 * external consumers; tree-shaken by the Compose compiler in release builds).
 */

internal fun sampleSticker(
    id: String = "FWC_ARG_2",
    team: String = "ARG",
    number: Int = 2,
    name: String = "Lionel Messi",
    category: Category = Category.PLAYER,
    confederation: Confederation? = Confederation.CONMEBOL,
    group: String? = "J",
): Sticker = Sticker(
    id = id,
    team = team,
    number = number,
    name = name,
    category = category,
    confederation = confederation,
    group = group,
)

internal fun sampleStickers(): List<Sticker> {
    val arg = (1..6).map {
        sampleSticker(
            id = "FWC_ARG_$it",
            team = "ARG",
            number = it,
            name = if (it == 1) "Argentina - Team Photo" else "ARG sample $it",
            category = if (it == 1) Category.TEAM_BADGE else Category.PLAYER,
            confederation = Confederation.CONMEBOL,
            group = "J",
        )
    }
    val mex = (1..4).map {
        sampleSticker(
            id = "FWC_MEX_$it",
            team = "MEX",
            number = it,
            name = if (it == 1) "Mexico - Team Photo" else "MEX sample $it",
            category = if (it == 1) Category.TEAM_BADGE else Category.PLAYER,
            confederation = Confederation.CONCACAF,
            group = "A",
        )
    }
    val fwc = (1..4).map {
        sampleSticker(
            id = "FWC_INTRO_$it",
            team = "FWC",
            number = it,
            name = "Intro $it",
            category = Category.SPECIAL,
            confederation = null,
            group = null,
        )
    }
    val cc = (1..4).map {
        sampleSticker(
            id = "FWC_CC_$it",
            team = "CC",
            number = it,
            name = "Coca-Cola Legend $it",
            category = Category.LEGEND,
            confederation = null,
            group = null,
        )
    }
    return fwc + mex + arg + cc
}
