package dev.klonima.panini2026.feature.friends.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.klonima.panini2026.feature.friends.api.Friend
import dev.klonima.panini2026.feature.friends.presentation.resources.Res
import dev.klonima.panini2026.feature.friends.presentation.resources.friends_action_edit
import dev.klonima.panini2026.feature.friends.presentation.resources.friends_action_remove
import dev.klonima.panini2026.feature.friends.presentation.resources.friends_add_code_label
import dev.klonima.panini2026.feature.friends.presentation.resources.friends_add_send
import dev.klonima.panini2026.feature.friends.presentation.resources.friends_add_sending
import dev.klonima.panini2026.feature.friends.presentation.resources.friends_add_title
import dev.klonima.panini2026.feature.friends.presentation.resources.friends_list_empty
import dev.klonima.panini2026.feature.friends.presentation.resources.friends_list_title
import dev.klonima.panini2026.feature.friends.presentation.resources.friends_my_code_title
import dev.klonima.panini2026.feature.friends.presentation.resources.friends_nickname_cancel
import dev.klonima.panini2026.feature.friends.presentation.resources.friends_nickname_dialog_body
import dev.klonima.panini2026.feature.friends.presentation.resources.friends_nickname_dialog_title
import dev.klonima.panini2026.feature.friends.presentation.resources.friends_nickname_label
import dev.klonima.panini2026.feature.friends.presentation.resources.friends_nickname_save
import dev.klonima.panini2026.feature.friends.presentation.resources.friends_owned_total_format
import dev.klonima.panini2026.feature.friends.presentation.resources.friends_pending_accept
import dev.klonima.panini2026.feature.friends.presentation.resources.friends_pending_decline
import dev.klonima.panini2026.feature.friends.presentation.resources.friends_pending_empty
import dev.klonima.panini2026.feature.friends.presentation.resources.friends_pending_title
import dev.klonima.panini2026.feature.friends.presentation.resources.friends_percentage_format
import dev.klonima.panini2026.feature.friends.presentation.resources.friends_placeholder_dash
import org.jetbrains.compose.resources.stringResource
import org.jetbrains.compose.ui.tooling.preview.Preview

/**
 * Store-aware wrapper. Owns the Init dispatch + state collection so the
 * stateless [FriendsScreen] below is fully driven by inputs (great for
 * previews and unit tests).
 */
@Composable
fun FriendsScreen(store: FriendsStore) {
    val state by store.state.collectAsState()
    LaunchedEffect(Unit) { store.dispatch(FriendsIntent.Init) }
    FriendsScreen(state = state, onIntent = store::dispatch)
}

@Composable
fun FriendsScreen(
    state: FriendsState,
    onIntent: (FriendsIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        MyCodeSection(code = state.myCode)
        AddFriendSection(
            code = state.codeInput,
            sending = state.sending,
            error = state.error,
            onChange = { onIntent(FriendsIntent.CodeInputChanged(it)) },
            onSend = { onIntent(FriendsIntent.SendRequest) },
        )
        PendingRequestsSection(
            requests = state.incomingRequests,
            onAccept = { onIntent(FriendsIntent.Accept(it)) },
            onDecline = { onIntent(FriendsIntent.Decline(it)) },
        )
        FriendsListSection(
            friends = state.friends,
            onEdit = { fr -> onIntent(FriendsIntent.StartEditNickname(fr.userId, fr.nickname)) },
            onRemove = { onIntent(FriendsIntent.Remove(it)) },
        )
    }

    if (state.editingNicknameFor != null) {
        NicknameDialog(
            value = state.nicknameInput,
            onChange = { onIntent(FriendsIntent.NicknameInputChanged(it)) },
            onSave = { onIntent(FriendsIntent.SaveNickname) },
            onCancel = { onIntent(FriendsIntent.CancelNickname) },
        )
    }
}

@Composable
private fun MyCodeSection(code: String?) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(stringResource(Res.string.friends_my_code_title), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Text(
                text = code ?: stringResource(Res.string.friends_placeholder_dash),
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
            )
        }
    }
}

@Composable
private fun AddFriendSection(
    code: String,
    sending: Boolean,
    error: String?,
    onChange: (String) -> Unit,
    onSend: () -> Unit,
) {
    Column {
        Text(stringResource(Res.string.friends_add_title), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = code,
                onValueChange = onChange,
                modifier = Modifier.weight(1f),
                label = { Text(stringResource(Res.string.friends_add_code_label)) },
                singleLine = true,
            )
            Spacer(Modifier.width(8.dp))
            Button(onClick = onSend, enabled = !sending && code.isNotBlank()) {
                Text(
                    if (sending) stringResource(Res.string.friends_add_sending)
                    else stringResource(Res.string.friends_add_send),
                )
            }
        }
        if (error != null) {
            Spacer(Modifier.height(4.dp))
            Text(error, color = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
private fun PendingRequestsSection(
    requests: List<Friend>,
    onAccept: (String) -> Unit,
    onDecline: (String) -> Unit,
) {
    Column {
        Text(stringResource(Res.string.friends_pending_title), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        if (requests.isEmpty()) {
            Text(
                stringResource(Res.string.friends_pending_empty),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(requests, key = { it.userId }) { req ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = req.displayName ?: req.friendCode,
                            modifier = Modifier.weight(1f),
                        )
                        TextButton(onClick = { onAccept(req.userId) }) {
                            Text(stringResource(Res.string.friends_pending_accept))
                        }
                        TextButton(onClick = { onDecline(req.userId) }) {
                            Text(stringResource(Res.string.friends_pending_decline))
                        }
                    }
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun FriendsListSection(
    friends: List<FriendStats>,
    onEdit: (Friend) -> Unit,
    onRemove: (String) -> Unit,
) {
    Column {
        Text(stringResource(Res.string.friends_list_title), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        if (friends.isEmpty()) {
            Text(
                stringResource(Res.string.friends_list_empty),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(friends, key = { it.friend.userId }) { stats ->
                    FriendRow(stats = stats, onEdit = onEdit, onRemove = onRemove)
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
private fun FriendRow(
    stats: FriendStats,
    onEdit: (Friend) -> Unit,
    onRemove: (String) -> Unit,
) {
    val friend = stats.friend
    val label = friend.nickname ?: friend.displayName ?: friend.friendCode
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Text(
                    text = friend.friendCode,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            AssistChip(
                onClick = {},
                enabled = false,
                // `%` appended here instead of in the resource — see comment
                // in strings.xml about iOS Compose MP and `%%`.
                label = {
                    Text(stringResource(Res.string.friends_percentage_format, stats.percentage) + "%")
                },
                colors = AssistChipDefaults.assistChipColors(),
            )
            Spacer(Modifier.width(4.dp))
            TextButton(onClick = { onEdit(friend) }) { Text(stringResource(Res.string.friends_action_edit)) }
            TextButton(onClick = { onRemove(friend.userId) }) {
                Text(stringResource(Res.string.friends_action_remove))
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            LinearProgressIndicator(
                progress = { if (stats.totalCount == 0) 0f else stats.ownedCount.toFloat() / stats.totalCount },
                modifier = Modifier.weight(1f).height(6.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(Res.string.friends_owned_total_format, stats.ownedCount, stats.totalCount),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun NicknameDialog(
    value: String,
    onChange: (String) -> Unit,
    onSave: () -> Unit,
    onCancel: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onCancel,
        confirmButton = {
            TextButton(onClick = onSave) { Text(stringResource(Res.string.friends_nickname_save)) }
        },
        dismissButton = {
            TextButton(onClick = onCancel) { Text(stringResource(Res.string.friends_nickname_cancel)) }
        },
        title = { Text(stringResource(Res.string.friends_nickname_dialog_title)) },
        text = {
            Column {
                Text(
                    stringResource(Res.string.friends_nickname_dialog_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = value,
                    onValueChange = onChange,
                    label = { Text(stringResource(Res.string.friends_nickname_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
    )
}

// ───────────────────────────── Previews ─────────────────────────────

private fun sampleFriends(): List<FriendStats> = listOf(
    FriendStats(
        friend = Friend(userId = "u1", friendCode = "ABC123", displayName = null, nickname = "Carlos"),
        ownedCount = 240,
        totalCount = 933,
    ),
    FriendStats(
        friend = Friend(userId = "u2", friendCode = "XYZ789", displayName = null, nickname = null),
        ownedCount = 56,
        totalCount = 933,
    ),
)

@Preview
@Composable
fun FriendsScreenPreview_Populated() {
    FriendsScreen(
        state = FriendsState(
            myCode = "9GTXFZ",
            codeInput = "",
            friends = sampleFriends(),
            incomingRequests = listOf(
                Friend(userId = "u3", friendCode = "REQ001", displayName = null),
            ),
        ),
        onIntent = {},
    )
}

@Preview
@Composable
fun FriendsScreenPreview_Empty() {
    FriendsScreen(
        state = FriendsState(myCode = "9GTXFZ", friends = emptyList(), incomingRequests = emptyList()),
        onIntent = {},
    )
}

@Preview
@Composable
fun FriendsScreenPreview_NicknameDialog() {
    FriendsScreen(
        state = FriendsState(
            myCode = "9GTXFZ",
            friends = sampleFriends(),
            editingNicknameFor = "u1",
            nicknameInput = "Carlos",
        ),
        onIntent = {},
    )
}
