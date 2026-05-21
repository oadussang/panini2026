package dev.klonima.panini2026.feature.friends.domain

import dev.klonima.panini2026.core.result.AppResult

/**
 * Accepts a friend request by performing an atomic multi-path RTDB write that
 *  - sets `/friends/{me}/{other} = true`,
 *  - sets `/friends/{other}/{me} = true`,
 *  - deletes `/friendRequests/{me}/{other}`.
 *
 * Delegates the actual write to [FriendsRepository.acceptFriendRequest]; this
 * use case exists to keep the orchestration step (resolve `me`) out of data.
 */
class AcceptFriendRequestUseCase(
    private val repository: FriendsRepository,
    private val currentUserId: CurrentUserIdProvider,
) {
    suspend operator fun invoke(friendUserId: String): AppResult<Unit> {
        val me = try {
            currentUserId.invoke()
        } catch (t: Throwable) {
            return AppResult.Failure(t)
        }
        if (friendUserId == me) {
            return AppResult.Failure(IllegalStateException("Cannot accept self-request"))
        }
        return repository.acceptFriendRequest(me = me, other = friendUserId)
    }
}
