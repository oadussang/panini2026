package dev.klonima.panini2026.feature.friends.domain

import dev.klonima.panini2026.core.result.AppResult
import dev.klonima.panini2026.feature.friends.api.Friend
import kotlinx.coroutines.flow.Flow

/**
 * Domain port for the friends feature. Data module supplies the impl; tests
 * use fakes.
 *
 * RTDB schema:
 *   /friends/{userId}/{friendUserId} = true
 *   /friendRequests/{toUserId}/{fromUserId} = <timestamp ms>
 *   /codes/{code} = userId
 *   /users/{userId}/{code|displayName}
 *   /friendsNicknames/{userId}/{friendUserId} = "nickname"   // local alias
 */
interface FriendsRepository {
    val friends: Flow<List<Friend>>
    val incomingRequests: Flow<List<Friend>>

    suspend fun lookupUserByCode(code: String): AppResult<String?>
    suspend fun writeFriendRequest(fromUid: String, toUid: String): AppResult<Unit>
    suspend fun acceptFriendRequest(me: String, other: String): AppResult<Unit>
    suspend fun removeFriend(me: String, other: String): AppResult<Unit>

    /** Writes `/friendsNicknames/{me}/{friendUid}` or removes when blank/null. */
    suspend fun setNickname(me: String, friendUid: String, nickname: String?): AppResult<Unit>
}
