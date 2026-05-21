package dev.klonima.panini2026.feature.compare.presentation.mvi

import dev.klonima.panini2026.feature.compare.domain.TradeableSticker
import dev.klonima.panini2026.feature.friends.api.Friend

/**
 * UI state for the Compare screen.
 *
 * `friends` is the most recent snapshot from `FriendsApi.friends`. The user
 * picks one with [CompareIntent.SelectFriend]; the active selection is held
 * in [selectedFriendUid] and drives the [tradeables] list.
 *
 * `loading` is true while the tradeable computation is in flight for the
 * currently-selected friend — friends-list refreshes do NOT toggle it.
 *
 * `error` is the textual representation of the most recent failure (e.g.
 * a flow that threw); the Store falls back to `null` once a new successful
 * emission arrives.
 */
data class CompareState(
    val loading: Boolean = false,
    val friends: List<Friend> = emptyList(),
    val selectedFriendUid: String? = null,
    val tradeables: List<TradeableSticker> = emptyList(),
    val error: String? = null,
)

sealed interface CompareIntent {
    data class SelectFriend(val friendUserId: String) : CompareIntent
    data object Refresh : CompareIntent
}

sealed interface CompareEffect {
    data class ShowError(val message: String) : CompareEffect
}
