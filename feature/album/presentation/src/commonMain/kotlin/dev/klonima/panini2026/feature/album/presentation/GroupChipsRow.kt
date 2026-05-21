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
import dev.klonima.panini2026.feature.album.presentation.resources.album_chip_all_groups
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * Secondary filter row: 12 group letters A→L plus an "All groups" chip.
 * Hidden by the parent screen when [AlbumViewMode.CocaCola] or
 * [AlbumViewMode.Fwc] is active (those sections have no group context).
 *
 * `null` represents the "All" selection.
 */
@Composable
internal fun GroupChipsRow(
    selected: String?,
    onSelect: (String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        contentPadding = PaddingValues(horizontal = 4.dp),
    ) {
        item(key = "group_all") {
            FilterChip(
                selected = selected == null,
                onClick = { onSelect(null) },
                label = { Text(stringResource(Res.string.album_chip_all_groups)) },
            )
        }
        items(GROUP_LETTERS, key = { "group_$it" }) { letter ->
            FilterChip(
                selected = selected == letter,
                onClick = { onSelect(if (selected == letter) null else letter) },
                label = { Text(letter) },
            )
        }
    }
}

internal val GROUP_LETTERS: List<String> = ('A'..'L').map(Char::toString)

// ───────────────────────────── Previews ─────────────────────────────

@Preview
@Composable
internal fun GroupChipsRowPreview_None() {
    GroupChipsRow(selected = null, onSelect = {})
}

@Preview
@Composable
internal fun GroupChipsRowPreview_GroupJ() {
    GroupChipsRow(selected = "J", onSelect = {})
}
