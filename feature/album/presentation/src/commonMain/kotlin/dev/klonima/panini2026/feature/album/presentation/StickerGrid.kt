package dev.klonima.panini2026.feature.album.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.klonima.panini2026.feature.catalog.api.Sticker
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * Adaptive grid of [StickerCell] elements grouped by [TeamHeader] sections.
 *
 * @param grouped pre-sorted teams to render — see [groupByTeam].
 * @param owned   set of sticker ids that should render as filled.
 * @param showGroupInHeader if `true`, each [TeamHeader] prefixes the group
 *                          letter (used by the All view, hidden in Alphabetic
 *                          and single-section views).
 */
@Composable
internal fun StickerGrid(
    grouped: List<Pair<String, List<Sticker>>>,
    owned: Set<String>,
    showGroupInHeader: Boolean,
    onToggle: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 40.dp),
        state = rememberLazyGridState(),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        grouped.forEach { (team, stickers) ->
            val ownedInTeam = stickers.count { it.id in owned }
            val groupLetter = if (showGroupInHeader) stickers.firstOrNull()?.group else null
            item(
                key = "header_$team",
                span = { GridItemSpan(maxLineSpan) },
            ) {
                TeamHeader(
                    team = team,
                    groupLetter = groupLetter,
                    owned = ownedInTeam,
                    total = stickers.size,
                )
            }
            items(
                items = stickers,
                key = { sticker -> "cell_${sticker.id}" },
            ) { sticker ->
                StickerCell(
                    sticker = sticker,
                    owned = sticker.id in owned,
                    onClick = { onToggle(sticker.id) },
                )
            }
        }
    }
}

// ───────────────────────────── Previews ─────────────────────────────

@Preview
@Composable
internal fun StickerGridPreview_GroupedAllView() {
    val grouped = groupByTeam(sampleStickers(), AlbumViewMode.All)
    StickerGrid(
        grouped = grouped,
        owned = setOf("FWC_ARG_1", "FWC_ARG_3", "FWC_MEX_1"),
        showGroupInHeader = true,
        onToggle = {},
    )
}

@Preview
@Composable
internal fun StickerGridPreview_Alphabetic() {
    val grouped = groupByTeam(sampleStickers(), AlbumViewMode.Alphabetic)
    StickerGrid(
        grouped = grouped,
        owned = emptySet(),
        showGroupInHeader = false,
        onToggle = {},
    )
}
