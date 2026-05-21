package dev.klonima.panini2026.feature.friends.data

import dev.klonima.panini2026.core.result.AppResult
import dev.klonima.panini2026.feature.auth.api.AuthApi
import dev.klonima.panini2026.feature.friends.api.Friend
import dev.klonima.panini2026.feature.friends.api.FriendsApi
import dev.klonima.panini2026.feature.friends.domain.AcceptFriendRequestUseCase
import dev.klonima.panini2026.feature.friends.domain.FriendsRepository
import dev.klonima.panini2026.feature.friends.domain.RemoveFriendUseCase
import dev.klonima.panini2026.feature.friends.domain.SendFriendRequestByCodeUseCase
import kotlinx.coroutines.flow.Flow

/**
 * Production [FriendsApi] binding. Routes flow accessors to the repository and
 * delegates write actions to the corresponding use cases.
 *
 * `setNickname` goes directly to the repository (no use case) because it has
 * no domain logic beyond "who am I + write" — the use case layer would add
 * indirection without value.
 */
class FriendsApiImpl(
    private val repository: FriendsRepository,
    private val authApi: AuthApi,
    private val sendRequest: SendFriendRequestByCodeUseCase,
    private val acceptRequest: AcceptFriendRequestUseCase,
    private val removeUseCase: RemoveFriendUseCase,
) : FriendsApi {

    override val friends: Flow<List<Friend>> = repository.friends
    override val incomingRequests: Flow<List<Friend>> = repository.incomingRequests

    override suspend fun sendRequest(code: String): AppResult<Unit> = sendRequest.invoke(code)
    override suspend fun accept(friendUserId: String): AppResult<Unit> = acceptRequest.invoke(friendUserId)
    override suspend fun remove(friendUserId: String): AppResult<Unit> = removeUseCase.invoke(friendUserId)

    override suspend fun setNickname(friendUserId: String, nickname: String?): AppResult<Unit> {
        val me = authApi.currentUserIdOrNull()
            ?: return AppResult.Failure(IllegalStateException("Not signed in"))
        return repository.setNickname(me, friendUserId, nickname)
    }
}
