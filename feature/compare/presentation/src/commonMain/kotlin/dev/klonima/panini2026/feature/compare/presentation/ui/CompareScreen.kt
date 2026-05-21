package dev.klonima.panini2026.feature.compare.presentation.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.klonima.panini2026.feature.catalog.api.Category
import dev.klonima.panini2026.feature.catalog.api.Confederation
import dev.klonima.panini2026.feature.catalog.api.Sticker
import dev.klonima.panini2026.feature.compare.domain.TradeableSticker
import dev.klonima.panini2026.feature.compare.presentation.mvi.CompareIntent
import dev.klonima.panini2026.feature.compare.presentation.mvi.CompareState
import dev.klonima.panini2026.feature.compare.presentation.resources.Res
import dev.klonima.panini2026.feature.compare.presentation.resources.compare_count_format
import dev.klonima.panini2026.feature.compare.presentation.resources.compare_empty_friends_body
import dev.klonima.panini2026.feature.compare.presentation.resources.compare_empty_friends_title
import dev.klonima.panini2026.feature.compare.presentation.resources.compare_friend_label
import dev.klonima.panini2026.feature.compare.presentation.resources.compare_loading_body
import dev.klonima.panini2026.feature.compare.presentation.resources.compare_loading_title
import dev.klonima.panini2026.feature.compare.presentation.resources.compare_nothing_to_trade_body
import dev.klonima.panini2026.feature.compare.presentation.resources.compare_nothing_to_trade_title
import dev.klonima.panini2026.feature.compare.presentation.resources.compare_pick_friend_body
import dev.klonima.panini2026.feature.compare.presentation.resources.compare_pick_friend_hint
import dev.klonima.panini2026.feature.compare.presentation.resources.compare_pick_friend_title
import dev.klonima.panini2026.feature.friends.api.Friend
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun CompareScreen(
    state: CompareState,
    onIntent: (CompareIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        when {
            state.friends.isEmpty() -> EmptyFriendsState()
            else -> {
                FriendDropdown(
                    friends = state.friends,
                    selectedFriendUid = state.selectedFriendUid,
                    onSelect = { onIntent(CompareIntent.SelectFriend(it.userId)) },
                )
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                when {
                    state.selectedFriendUid == null -> PickFriendPrompt()
                    state.loading && state.tradeables.isEmpty() -> LoadingState()
                    state.tradeables.isEmpty() -> NothingToTradeState()
                    else -> TradeableList(state.tradeables)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FriendDropdown(
    friends: List<Friend>,
    selectedFriendUid: String?,
    onSelect: (Friend) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedFriend = friends.firstOrNull { it.userId == selectedFriendUid }
    val hint = stringResource(Res.string.compare_pick_friend_hint)
    val label = selectedFriend?.nickname
        ?: selectedFriend?.displayName
        ?: selectedFriend?.friendCode
        ?: hint

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
    ) {
        TextField(
            value = label,
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(Res.string.compare_friend_label)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
        ) {
            friends.forEach { friend ->
                DropdownMenuItem(
                    text = {
                        Text(friend.nickname ?: friend.displayName ?: friend.friendCode)
                    },
                    onClick = {
                        onSelect(friend)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun TradeableList(items: List<TradeableSticker>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        items(items = items, key = { it.sticker.id }) { tradeable ->
            TradeableRow(tradeable)
        }
    }
}

@Composable
private fun TradeableRow(tradeable: TradeableSticker) {
    val s = tradeable.sticker
    ListItem(
        headlineContent = {
            Text(
                text = "#${s.number}  ${s.name}",
                fontWeight = FontWeight.Medium,
            )
        },
        leadingContent = {
            AssistChip(
                onClick = {},
                enabled = false,
                label = { Text(s.team) },
                colors = AssistChipDefaults.assistChipColors(),
            )
        },
        trailingContent = {
            Text(
                text = stringResource(Res.string.compare_count_format, tradeable.friendDuplicateCount),
                style = MaterialTheme.typography.titleMedium,
            )
        },
    )
}

@Composable
private fun EmptyFriendsState() {
    CenteredMessage(
        title = stringResource(Res.string.compare_empty_friends_title),
        body = stringResource(Res.string.compare_empty_friends_body),
    )
}

@Composable
private fun PickFriendPrompt() {
    CenteredMessage(
        title = stringResource(Res.string.compare_pick_friend_title),
        body = stringResource(Res.string.compare_pick_friend_body),
    )
}

@Composable
private fun NothingToTradeState() {
    CenteredMessage(
        title = stringResource(Res.string.compare_nothing_to_trade_title),
        body = stringResource(Res.string.compare_nothing_to_trade_body),
    )
}

@Composable
private fun LoadingState() {
    CenteredMessage(
        title = stringResource(Res.string.compare_loading_title),
        body = stringResource(Res.string.compare_loading_body),
    )
}

@Composable
private fun CenteredMessage(title: String, body: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = title, style = MaterialTheme.typography.titleLarge)
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

// ───────────────────────────── Previews ─────────────────────────────

private fun sampleFriends(): List<Friend> = listOf(
    Friend(userId = "u1", friendCode = "ABC123", displayName = null, nickname = "Carlos"),
    Friend(userId = "u2", friendCode = "XYZ789", displayName = null),
)

private fun sampleTradeables(): List<TradeableSticker> = listOf(
    TradeableSticker(
        sticker = Sticker(
            id = "FWC_ARG_2", team = "ARG", number = 2, name = "Lionel Messi",
            category = Category.PLAYER, confederation = Confederation.CONMEBOL, group = "A",
        ),
        friendDuplicateCount = 3,
    ),
    TradeableSticker(
        sticker = Sticker(
            id = "FWC_BRA_2", team = "BRA", number = 2, name = "Vinicius Junior",
            category = Category.PLAYER, confederation = Confederation.CONMEBOL, group = "B",
        ),
        friendDuplicateCount = 1,
    ),
)

@Preview
@Composable
fun CompareScreenPreview_EmptyFriends() {
    CompareScreen(state = CompareState(), onIntent = {})
}

@Preview
@Composable
fun CompareScreenPreview_PickFriend() {
    CompareScreen(
        state = CompareState(friends = sampleFriends()),
        onIntent = {},
    )
}

@Preview
@Composable
fun CompareScreenPreview_HasTradeables() {
    CompareScreen(
        state = CompareState(
            friends = sampleFriends(),
            selectedFriendUid = "u1",
            tradeables = sampleTradeables(),
        ),
        onIntent = {},
    )
}

@Preview
@Composable
fun CompareScreenPreview_NothingToTrade() {
    CompareScreen(
        state = CompareState(
            friends = sampleFriends(),
            selectedFriendUid = "u1",
            tradeables = emptyList(),
            loading = false,
        ),
        onIntent = {},
    )
}
