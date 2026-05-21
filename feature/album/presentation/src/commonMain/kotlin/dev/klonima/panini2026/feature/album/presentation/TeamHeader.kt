package dev.klonima.panini2026.feature.album.presentation

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.klonima.panini2026.feature.album.presentation.resources.Res
import dev.klonima.panini2026.feature.album.presentation.resources.album_team_header_format
import dev.klonima.panini2026.feature.album.presentation.resources.album_team_header_with_group_format
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * Section header that opens each team's block of stickers in the grid.
 *
 * When [groupLetter] is non-null the header reads `Grp X · TEAM · owned/total`
 * (used in the `All` view, where teams are sorted in group order). When it's
 * null the header omits the group prefix — appropriate for the Alphabetic
 * view, and for the single-section CC / FWC views.
 */
@Composable
internal fun TeamHeader(
    team: String,
    groupLetter: String?,
    owned: Int,
    total: Int,
    modifier: Modifier = Modifier,
) {
    val label = if (groupLetter != null) {
        stringResource(Res.string.album_team_header_with_group_format, groupLetter, team, owned, total)
    } else {
        stringResource(Res.string.album_team_header_format, team, owned, total)
    }
    Surface(
        modifier = modifier.fillMaxWidth().padding(top = 8.dp, bottom = 2.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(8.dp),
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

// ───────────────────────────── Previews ─────────────────────────────

@Preview
@Composable
internal fun TeamHeaderPreview_WithGroup() {
    TeamHeader(team = "ARG", groupLetter = "J", owned = 3, total = 20)
}

@Preview
@Composable
internal fun TeamHeaderPreview_NoGroup() {
    TeamHeader(team = "CC", groupLetter = null, owned = 0, total = 14)
}

@Preview
@Composable
internal fun TeamHeaderPreview_FullyOwned() {
    TeamHeader(team = "MEX", groupLetter = "A", owned = 20, total = 20)
}
