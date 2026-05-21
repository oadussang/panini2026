package dev.klonima.panini2026.feature.friends.presentation

import dev.klonima.panini2026.core.mvi.Store
import dev.klonima.panini2026.core.result.AppResult
import dev.klonima.panini2026.feature.album.api.AlbumApi
import dev.klonima.panini2026.feature.auth.api.AuthApi
import dev.klonima.panini2026.feature.catalog.api.CatalogApi
import dev.klonima.panini2026.feature.friends.api.Friend
import dev.klonima.panini2026.feature.friends.api.FriendsApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

/**
 * Per-friend snapshot rendered by [FriendsScreen]. Bundles the friend identity
 * with their album fill counts so the screen can show a percentage badge
 * without doing its own observation logic.
 */
data class FriendStats(
    val friend: Friend,
    val ownedCount: Int,
    val totalCount: Int,
) {
    val percentage: Int get() = if (totalCount == 0) 0 else ownedCount * 100 / totalCount
}

data class FriendsState(
    val myCode: String? = null,
    val codeInput: String = "",
    val friends: List<FriendStats> = emptyList(),
    val incomingRequests: List<Friend> = emptyList(),
    val sending: Boolean = false,
    val error: String? = null,
    val editingNicknameFor: String? = null,   // friend userId or null
    val nicknameInput: String = "",
)

sealed interface FriendsIntent {
    data object Init : FriendsIntent
    data class CodeInputChanged(val value: String) : FriendsIntent
    data object SendRequest : FriendsIntent
    data class Accept(val friendUserId: String) : FriendsIntent
    data class Decline(val friendUserId: String) : FriendsIntent
    data class Remove(val friendUserId: String) : FriendsIntent

    data class StartEditNickname(val friendUserId: String, val initial: String?) : FriendsIntent
    data class NicknameInputChanged(val value: String) : FriendsIntent
    data object SaveNickname : FriendsIntent
    data object CancelNickname : FriendsIntent
}

sealed interface FriendsEffect {
    data object RequestSent : FriendsEffect
    data class ShowError(val message: String) : FriendsEffect
}

/**
 * MVI store for the friends screen.
 *
 * Observes three reactive streams and folds them into a single [FriendsState]:
 *  1. `authApi.currentUser` → "my code" panel.
 *  2. `friendsApi.friends` × per-friend `albumApi.observeOwned(uid)` × catalog
 *     size → [FriendStats] list (each friend's progress vs total stickers).
 *  3. `friendsApi.incomingRequests` → pending requests section.
 *
 * Nickname editing is local state driven by [FriendsIntent.StartEditNickname]
 * → [FriendsIntent.SaveNickname] / [FriendsIntent.CancelNickname]. The screen
 * shows a modal when `editingNicknameFor != null`.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class FriendsStore(
    private val scope: CoroutineScope,
    private val friendsApi: FriendsApi,
    private val authApi: AuthApi,
    private val albumApi: AlbumApi,
    private val catalogApi: CatalogApi,
) : Store<FriendsState, FriendsIntent, FriendsEffect>(FriendsState(), scope) {

    private var subscribed = false

    override suspend fun handle(intent: FriendsIntent) {
        when (intent) {
            FriendsIntent.Init -> startObserving()
            is FriendsIntent.CodeInputChanged -> update { it.copy(codeInput = intent.value) }
            FriendsIntent.SendRequest -> sendRequest()
            is FriendsIntent.Accept -> writeAction { friendsApi.accept(intent.friendUserId) }
            is FriendsIntent.Decline -> writeAction { friendsApi.remove(intent.friendUserId) }
            is FriendsIntent.Remove -> writeAction { friendsApi.remove(intent.friendUserId) }
            is FriendsIntent.StartEditNickname -> update {
                it.copy(editingNicknameFor = intent.friendUserId, nicknameInput = intent.initial.orEmpty())
            }
            is FriendsIntent.NicknameInputChanged -> update { it.copy(nicknameInput = intent.value) }
            FriendsIntent.CancelNickname -> update {
                it.copy(editingNicknameFor = null, nicknameInput = "")
            }
            FriendsIntent.SaveNickname -> saveNickname()
        }
    }

    private fun startObserving() {
        if (subscribed) return
        subscribed = true

        authApi.currentUser
            .onEach { user -> update { it.copy(myCode = user?.friendCode) } }
            .launchIn(scope)

        friendsApi.incomingRequests
            .onEach { list -> update { it.copy(incomingRequests = list) } }
            .launchIn(scope)

        observeFriendStats()
            .onEach { stats -> update { it.copy(friends = stats) } }
            .launchIn(scope)
    }

    private fun observeFriendStats(): Flow<List<FriendStats>> =
        combine(friendsApi.friends, catalogApi.stickers.map { it.size }) { friends, total ->
            friends to total
        }.flatMapLatest { (friends, total) ->
            if (friends.isEmpty()) flowOf(emptyList())
            else combine(
                friends.map { f ->
                    albumApi.observeOwned(f.userId)
                        .map { owned -> FriendStats(f, owned.size, total) }
                },
            ) { it.toList() }
        }

    private suspend fun sendRequest() {
        val code = state.value.codeInput.trim()
        if (code.isEmpty()) return
        update { it.copy(sending = true, error = null) }
        when (val result = friendsApi.sendRequest(code)) {
            is AppResult.Success -> {
                update { it.copy(sending = false, codeInput = "") }
                emit(FriendsEffect.RequestSent)
            }
            is AppResult.Failure -> {
                val msg = result.error.message ?: result.error::class.simpleName ?: "Unknown error"
                update { it.copy(sending = false, error = msg) }
                emit(FriendsEffect.ShowError(msg))
            }
        }
    }

    private suspend fun saveNickname() {
        val targetUid = state.value.editingNicknameFor ?: return
        val input = state.value.nicknameInput.trim()
        val nick: String? = input.ifBlank { null }
        when (val r = friendsApi.setNickname(targetUid, nick)) {
            is AppResult.Success -> update {
                it.copy(editingNicknameFor = null, nicknameInput = "")
            }
            is AppResult.Failure -> {
                val msg = r.error.message ?: r.error::class.simpleName ?: "No se pudo guardar"
                update { it.copy(error = msg) }
                emit(FriendsEffect.ShowError(msg))
            }
        }
    }

    private fun writeAction(block: suspend () -> AppResult<Unit>) {
        scope.launch {
            when (val r = block()) {
                is AppResult.Success -> { /* state will update via the live flow */ }
                is AppResult.Failure -> {
                    val msg = r.error.message ?: r.error::class.simpleName ?: "Unknown error"
                    update { it.copy(error = msg) }
                    emit(FriendsEffect.ShowError(msg))
                }
            }
        }
    }
}
