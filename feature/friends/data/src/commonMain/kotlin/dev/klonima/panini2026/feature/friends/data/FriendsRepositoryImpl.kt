package dev.klonima.panini2026.feature.friends.data

import dev.klonima.panini2026.core.result.AppResult
import dev.klonima.panini2026.core.result.appResultCatching
import dev.klonima.panini2026.feature.auth.api.AuthApi
import dev.klonima.panini2026.feature.friends.api.Friend
import dev.klonima.panini2026.feature.friends.domain.FriendsRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/**
 * Production [FriendsRepository] backed by [FirebaseFriendsSource]. Enriches
 * raw uid sets into [Friend] objects by joining with `/users/{uid}` data and
 * the caller's `/friendsNicknames/{me}` map.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class FriendsRepositoryImpl(
    private val source: FirebaseFriendsSource,
    private val authApi: AuthApi,
) : FriendsRepository {

    override val friends: Flow<List<Friend>> =
        currentUserIdFlow().flatMapLatest { uid ->
            if (uid == null) flowOf(emptyList())
            else combine(
                source.friendIdsFlow(uid),
                source.nicknamesFlow(uid),
            ) { ids, nicks -> ids to nicks }
                .map { (ids, nicks) -> enrich(ids, nicks) }
        }

    override val incomingRequests: Flow<List<Friend>> =
        currentUserIdFlow().flatMapLatest { uid ->
            if (uid == null) flowOf(emptyList())
            else source.incomingRequestSenderIdsFlow(uid).map { ids ->
                // Incoming requests don't have nicknames yet — they aren't
                // friends. Show them with the empty-nickname enrichment.
                enrich(ids, emptyMap())
            }
        }

    override suspend fun lookupUserByCode(code: String): AppResult<String?> =
        appResultCatching { source.lookupUserByCode(code) }

    override suspend fun writeFriendRequest(fromUid: String, toUid: String): AppResult<Unit> =
        appResultCatching { source.writeFriendRequest(fromUid, toUid) }

    override suspend fun acceptFriendRequest(me: String, other: String): AppResult<Unit> =
        appResultCatching { source.acceptFriendRequest(me, other) }

    override suspend fun removeFriend(me: String, other: String): AppResult<Unit> =
        appResultCatching { source.removeFriend(me, other) }

    override suspend fun setNickname(me: String, friendUid: String, nickname: String?): AppResult<Unit> =
        appResultCatching { source.writeNickname(me, friendUid, nickname) }

    private fun currentUserIdFlow(): Flow<String?> =
        authApi.currentUser.map { it?.id }.distinctUntilChanged()

    private suspend fun enrich(ids: Set<String>, nicknames: Map<String, String>): List<Friend> =
        ids.map { id ->
            Friend(
                userId = id,
                friendCode = source.readUserCode(id) ?: "",
                displayName = source.readUserDisplayName(id),
                nickname = nicknames[id],
            )
        }.sortedWith(
            // Stable: nickname-or-code, case-insensitive — so the user sees a
            // predictable list across recompositions.
            compareBy(String.CASE_INSENSITIVE_ORDER) { it.nickname ?: it.friendCode },
        )
}
