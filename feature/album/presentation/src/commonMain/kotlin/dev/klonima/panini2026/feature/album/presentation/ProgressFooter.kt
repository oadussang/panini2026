package dev.klonima.panini2026.feature.album.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.klonima.panini2026.feature.album.presentation.resources.Res
import dev.klonima.panini2026.feature.album.presentation.resources.album_progress_filter_format
import dev.klonima.panini2026.feature.album.presentation.resources.album_progress_owned_total_format
import dev.klonima.panini2026.feature.album.presentation.resources.album_progress_percentage_format
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * Sticky footer showing overall progress. When a filter is active and the
 * filtered subset is smaller than the catalog, a second line reports the
 * progress within that subset.
 */
@Composable
internal fun ProgressFooter(
    totalAll: Int,
    ownedAll: Int,
    filteredTotal: Int,
    filteredOwned: Int,
    filterActive: Boolean,
    modifier: Modifier = Modifier,
) {
    val pctAll = if (totalAll == 0) 0 else ownedAll * 100 / totalAll
    val pctFiltered = if (filteredTotal == 0) 0 else filteredOwned * 100 / filteredTotal
    val progressFraction = if (totalAll == 0) 0f else ownedAll / totalAll.toFloat()

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surfaceVariant,
        shadowElevation = 6.dp,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = stringResource(Res.string.album_progress_owned_total_format, ownedAll, totalAll),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                LinearProgressIndicator(
                    progress = { progressFraction },
                    modifier = Modifier.weight(1f).height(8.dp),
                )
                Text(
                    // `%` appended here instead of in the resource — see the
                    // comment in strings.xml.
                    text = stringResource(Res.string.album_progress_percentage_format, pctAll) + "%",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
            }
            if (filterActive && filteredTotal != totalAll) {
                Text(
                    text = stringResource(
                        Res.string.album_progress_filter_format,
                        filteredOwned,
                        filteredTotal,
                        pctFiltered,
                    ) + "%",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

// ───────────────────────────── Previews ─────────────────────────────

@Preview
@Composable
internal fun ProgressFooterPreview_NoFilter_Empty() {
    ProgressFooter(totalAll = 993, ownedAll = 0, filteredTotal = 993, filteredOwned = 0, filterActive = false)
}

@Preview
@Composable
internal fun ProgressFooterPreview_NoFilter_Partial() {
    ProgressFooter(totalAll = 993, ownedAll = 245, filteredTotal = 993, filteredOwned = 245, filterActive = false)
}

@Preview
@Composable
internal fun ProgressFooterPreview_NoFilter_Full() {
    ProgressFooter(totalAll = 993, ownedAll = 993, filteredTotal = 993, filteredOwned = 993, filterActive = false)
}

@Preview
@Composable
internal fun ProgressFooterPreview_FilterActive() {
    ProgressFooter(totalAll = 993, ownedAll = 245, filteredTotal = 80, filteredOwned = 20, filterActive = true)
}
