package dev.klonima.panini2026.feature.compare.presentation.mvi

import dev.klonima.panini2026.core.mvi.Store
import dev.klonima.panini2026.feature.compare.domain.ComputeTradeableUseCase
import dev.klonima.panini2026.feature.friends.api.FriendsApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

/**
 * MVI Store for the Compare screen.
 *
 * Two long-lived collectors are launched on construction:
 *
 *  1. `friends.friends` — refreshes the dropdown contents in state. If the
 *     currently-selected friend disappears from the list, the selection is
 *     cleared (and tradeables emptied).
 *
 *  2. `selectedFriendUidFlow.flatMapLatest { uid -> useCase(myUserId, uid) }`
 *     — the heart of the screen. Whenever the user picks a new friend, we
 *     cancel the previous compute (that's the whole point of flatMapLatest)
 *     and start observing the new one. If no friend is selected, we emit an
 *     empty list immediately.
 *
 * The Store is single-purpose and stateless from the caller's point of view:
 * everything it needs comes through constructor injection.
 *
 * @property myUserId The current authenticated user. Captured at construction
 *   time because Compare is always scoped to "me"; if auth flips, we expect
 *   the host to recreate the Store.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class CompareStore(
    private val myUserId: String,
    private val friends: FriendsApi,
    private val computeTradeable: ComputeTradeableUseCase,
    scope: CoroutineScope,
) : Store<CompareState, CompareIntent, CompareEffect>(
    initialState = CompareState(),
    scope = scope,
) {
    private val selectedFriendUidFlow = MutableStateFlow<String?>(null)

    init {
        // Sync friends list into state and reconcile the current selection.
        scope.launch {
            friends.friends.collect { list ->
                update { current ->
                    val stillThere = current.selectedFriendUid != null &&
                        list.any { it.userId == current.selectedFriendUid }
                    current.copy(
                        friends = list,
                        selectedFriendUid = if (stillThere) current.selectedFriendUid else null,
                        // If selection just got cleared, the tradeables flow below
                        // will also emit an empty list — but updating state here
                        // eagerly keeps the UI consistent.
                        tradeables = if (stillThere) current.tradeables else emptyList(),
                    )
                }
                // Mirror the selection clearing into the local flow so the
                // tradeable pipeline below cancels its previous compute.
                if (selectedFriendUidFlow.value != null &&
                    list.none { it.userId == selectedFriendUidFlow.value }
                ) {
                    selectedFriendUidFlow.value = null
                }
            }
        }

        // Reactive tradeable pipeline.
        scope.launch {
            selectedFriendUidFlow
                .onEach { uid ->
                    // Toggle loading whenever a new friend is picked. Clearing
                    // selection should immediately drop loading.
                    update { it.copy(loading = uid != null, error = null) }
                }
                .flatMapLatest { uid ->
                    if (uid == null) flowOf(emptyList())
                    else computeTradeable(myUserId, uid)
                }
                .collect { tradeables ->
                    update { it.copy(loading = false, tradeables = tradeables) }
                }
        }
    }

    override suspend fun handle(intent: CompareIntent) {
        when (intent) {
            is CompareIntent.SelectFriend -> {
                update { it.copy(selectedFriendUid = intent.friendUserId) }
                selectedFriendUidFlow.value = intent.friendUserId
            }
            CompareIntent.Refresh -> {
                // Re-trigger the current pipeline by re-emitting the selection.
                val current = selectedFriendUidFlow.value
                if (current != null) {
                    selectedFriendUidFlow.value = null
                    selectedFriendUidFlow.value = current
                }
            }
        }
    }
}
