package dev.klonima.panini2026.feature.friends.api

import dev.klonima.panini2026.core.result.AppResult
import kotlinx.coroutines.flow.Flow

/**
 * Public port for the friends feature.
 *
 * Consumers (compare feature, the FriendsScreen) only depend on this API. All
 * Firebase RTDB interaction is hidden behind the implementation in
 * `feature:friends:data`.
 */
interface FriendsApi {
    /**
     * Emits the current user's accepted friends. Bidirectional: a friend
     * appears here only when both `/friends/{me}/{other}` and
     * `/friends/{other}/{me}` exist. Items include the friend code and the
     * caller's locally-set [Friend.nickname] (read from
     * `/friendsNicknames/{me}/{other}`).
     */
    val friends: Flow<List<Friend>>

    /** Incoming friend requests that have not yet been accepted or declined. */
    val incomingRequests: Flow<List<Friend>>

    suspend fun sendRequest(code: String): AppResult<Unit>
    suspend fun accept(friendUserId: String): AppResult<Unit>
    suspend fun remove(friendUserId: String): AppResult<Unit>

    /**
     * Sets (or clears, via `null`/blank) the calling user's local nickname for
     * [friendUserId]. Persists at `/friendsNicknames/{me}/{friendUserId}`.
     * Re-emits through [friends] on success.
     */
    suspend fun setNickname(friendUserId: String, nickname: String?): AppResult<Unit>
}
