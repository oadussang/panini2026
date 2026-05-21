package dev.klonima.panini2026.feature.album.presentation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.klonima.panini2026.feature.album.presentation.resources.Res
import dev.klonima.panini2026.feature.album.presentation.resources.album_empty_catalog
import dev.klonima.panini2026.feature.album.presentation.resources.album_empty_group_not_drawn
import dev.klonima.panini2026.feature.album.presentation.resources.album_empty_no_match
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * Top-level Album composable. Composes:
 *  - [ViewModeChipsRow]  — top filter row (All / Coca-Cola / FWC / Alphabetic)
 *  - [GroupChipsRow]     — second filter row, visible only in All / Alphabetic
 *  - [StickerGrid]       — the actual grid of stickers + team headers
 *  - [ProgressFooter]    — sticky footer with overall + filtered progress
 *
 * Stateless: receives [state] and reports user intent via [onIntent]. The
 * store and any side effects live one layer up.
 */
@Composable
fun AlbumScreen(
    state: AlbumState,
    onIntent: (AlbumIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        ViewModeChipsRow(
            selected = state.viewMode,
            onSelect = { onIntent(AlbumIntent.SetViewMode(it)) },
        )
        // Confederation row hidden for now — `selectedConfederation` stays in
        // state in case we reintroduce the regional filter later.
        if (state.viewMode == AlbumViewMode.All || state.viewMode == AlbumViewMode.Alphabetic) {
            GroupChipsRow(
                selected = state.selectedGroup,
                onSelect = { onIntent(AlbumIntent.SelectGroup(it)) },
            )
        }

        val visible = remember(
            state.stickers,
            state.viewMode,
            state.selectedConfederation,
            state.selectedGroup,
        ) {
            applyFilters(
                stickers = state.stickers,
                viewMode = state.viewMode,
                confederation = state.selectedConfederation,
                group = state.selectedGroup,
            )
        }

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            when {
                state.loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                state.stickers.isEmpty() -> {
                    Text(
                        text = stringResource(Res.string.album_empty_catalog),
                        modifier = Modifier.align(Alignment.Center),
                    )
                }
                visible.isEmpty() -> {
                    val msg = if (state.selectedGroup != null) {
                        stringResource(Res.string.album_empty_group_not_drawn)
                    } else {
                        stringResource(Res.string.album_empty_no_match)
                    }
                    Text(
                        text = msg,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
                else -> {
                    StickerGrid(
                        grouped = remember(visible, state.viewMode) {
                            groupByTeam(visible, state.viewMode)
                        },
                        owned = state.owned,
                        showGroupInHeader = state.viewMode == AlbumViewMode.All,
                        onToggle = { onIntent(AlbumIntent.ToggleOwned(it)) },
                    )
                }
            }
        }

        ProgressFooter(
            totalAll = state.stickers.size,
            ownedAll = state.owned.count { id -> state.stickers.any { it.id == id } },
            filteredTotal = visible.size,
            filteredOwned = visible.count { it.id in state.owned },
            filterActive = state.viewMode != AlbumViewMode.All ||
                state.selectedConfederation != null ||
                state.selectedGroup != null,
        )
    }
}

// ───────────────────────────── Previews ─────────────────────────────

@Preview
@Composable
internal fun AlbumScreenPreview_All() {
    AlbumScreen(
        state = AlbumState(
            loading = false,
            stickers = sampleStickers(),
            owned = setOf("FWC_ARG_1", "FWC_INTRO_1", "FWC_MEX_1"),
        ),
        onIntent = {},
    )
}

@Preview
@Composable
internal fun AlbumScreenPreview_CocaCola() {
    AlbumScreen(
        state = AlbumState(
            loading = false,
            stickers = sampleStickers(),
            owned = setOf("FWC_CC_1"),
            viewMode = AlbumViewMode.CocaCola,
        ),
        onIntent = {},
    )
}

@Preview
@Composable
internal fun AlbumScreenPreview_Fwc() {
    AlbumScreen(
        state = AlbumState(
            loading = false,
            stickers = sampleStickers(),
            viewMode = AlbumViewMode.Fwc,
        ),
        onIntent = {},
    )
}

@Preview
@Composable
internal fun AlbumScreenPreview_Alphabetic_GroupJ() {
    AlbumScreen(
        state = AlbumState(
            loading = false,
            stickers = sampleStickers(),
            viewMode = AlbumViewMode.Alphabetic,
            selectedGroup = "J",
        ),
        onIntent = {},
    )
}

@Preview
@Composable
internal fun AlbumScreenPreview_Loading() {
    AlbumScreen(state = AlbumState(loading = true), onIntent = {})
}
