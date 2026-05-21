package dev.klonima.panini2026.feature.album.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.klonima.panini2026.feature.album.presentation.resources.Res
import dev.klonima.panini2026.feature.album.presentation.resources.album_mode_all
import dev.klonima.panini2026.feature.album.presentation.resources.album_mode_alphabetic
import dev.klonima.panini2026.feature.album.presentation.resources.album_mode_coca_cola
import dev.klonima.panini2026.feature.album.presentation.resources.album_mode_fwc
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * Top filter row of the Album: a horizontal chip strip with one selected
 * [AlbumViewMode]. Switching mode is the broadest filter the user can
 * apply — it can hide entire sections (CC, FWC) or change the sort order
 * (Alphabetic vs. group order).
 */
@Composable
internal fun ViewModeChipsRow(
    selected: AlbumViewMode,
    onSelect: (AlbumViewMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        contentPadding = PaddingValues(horizontal = 4.dp),
    ) {
        items(VIEW_MODE_CHIPS, key = { "mode_${it.mode.name}" }) { chip ->
            FilterChip(
                selected = selected == chip.mode,
                onClick = { onSelect(chip.mode) },
                label = { Text(stringResource(chip.label)) },
            )
        }
    }
}

private data class ViewModeChipSpec(val mode: AlbumViewMode, val label: StringResource)

private val VIEW_MODE_CHIPS = listOf(
    ViewModeChipSpec(AlbumViewMode.All,        Res.string.album_mode_all),
    ViewModeChipSpec(AlbumViewMode.CocaCola,   Res.string.album_mode_coca_cola),
    ViewModeChipSpec(AlbumViewMode.Fwc,        Res.string.album_mode_fwc),
    ViewModeChipSpec(AlbumViewMode.Alphabetic, Res.string.album_mode_alphabetic),
)

// ───────────────────────────── Previews ─────────────────────────────

@Preview
@Composable
internal fun ViewModeChipsRowPreview_All() {
    ViewModeChipsRow(selected = AlbumViewMode.All, onSelect = {})
}

@Preview
@Composable
internal fun ViewModeChipsRowPreview_CocaCola() {
    ViewModeChipsRow(selected = AlbumViewMode.CocaCola, onSelect = {})
}

@Preview
@Composable
internal fun ViewModeChipsRowPreview_Alphabetic() {
    ViewModeChipsRow(selected = AlbumViewMode.Alphabetic, onSelect = {})
}
