package dev.klonima.panini2026.feature.duplicates.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.klonima.panini2026.feature.catalog.api.Category
import dev.klonima.panini2026.feature.catalog.api.Confederation
import dev.klonima.panini2026.feature.catalog.api.Sticker
import dev.klonima.panini2026.feature.duplicates.presentation.resources.Res
import dev.klonima.panini2026.feature.duplicates.presentation.resources.duplicates_decrement_cd
import dev.klonima.panini2026.feature.duplicates.presentation.resources.duplicates_empty
import dev.klonima.panini2026.feature.duplicates.presentation.resources.duplicates_increment_cd
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun DuplicatesScreen(
    state: DuplicatesState,
    onIntent: (DuplicatesIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.fillMaxSize()) {
        when {
            state.loading -> {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
            }
            state.items.isEmpty() -> {
                Text(
                    text = stringResource(Res.string.duplicates_empty),
                    modifier = Modifier.align(Alignment.Center),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            else -> {
                LazyColumn(
                    state = rememberLazyListState(),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(
                        items = state.items,
                        key = { (sticker, _) -> "dup_${sticker.id}" },
                    ) { (sticker, count) ->
                        DuplicateRow(
                            sticker = sticker,
                            count = count,
                            onIncrement = { onIntent(DuplicatesIntent.Increment(sticker.id)) },
                            onDecrement = { onIntent(DuplicatesIntent.Decrement(sticker.id)) },
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

@Composable
private fun DuplicateRow(
    sticker: Sticker,
    count: Int,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit,
) {
    val decrementCd = stringResource(Res.string.duplicates_decrement_cd)
    val incrementCd = stringResource(Res.string.duplicates_increment_cd)
    ListItem(
        modifier = Modifier.fillMaxWidth(),
        headlineContent = {
            Text(
                text = "${sticker.number}. ${sticker.name}",
                style = MaterialTheme.typography.bodyLarge,
            )
        },
        trailingContent = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End,
            ) {
                FilledTonalIconButton(onClick = onDecrement) {
                    Text("−", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    text = count.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
                Spacer(Modifier.width(12.dp))
                FilledTonalIconButton(onClick = onIncrement) {
                    Text("+", style = MaterialTheme.typography.titleMedium)
                }
            }
        },
    )
}

// ───────────────────────────── Previews ─────────────────────────────

private fun sampleItems(): List<Pair<Sticker, Int>> = listOf(
    Sticker(
        id = "FWC_ARG_2", team = "ARG", number = 2, name = "Lionel Messi",
        category = Category.PLAYER, confederation = Confederation.CONMEBOL, group = "A",
    ) to 3,
    Sticker(
        id = "FWC_BRA_2", team = "BRA", number = 2, name = "Vinicius Junior",
        category = Category.PLAYER, confederation = Confederation.CONMEBOL, group = "B",
    ) to 1,
    Sticker(
        id = "FWC_BRA_4", team = "BRA", number = 4, name = "Endrick",
        category = Category.PLAYER, confederation = Confederation.CONMEBOL, group = "B",
    ) to 2,
)

@Preview
@Composable
fun DuplicatesScreenPreview_WithItems() {
    DuplicatesScreen(
        state = DuplicatesState(loading = false, items = sampleItems()),
        onIntent = {},
    )
}

@Preview
@Composable
fun DuplicatesScreenPreview_Empty() {
    DuplicatesScreen(
        state = DuplicatesState(loading = false, items = emptyList()),
        onIntent = {},
    )
}

@Preview
@Composable
fun DuplicatesScreenPreview_Loading() {
    DuplicatesScreen(state = DuplicatesState(loading = true), onIntent = {})
}
