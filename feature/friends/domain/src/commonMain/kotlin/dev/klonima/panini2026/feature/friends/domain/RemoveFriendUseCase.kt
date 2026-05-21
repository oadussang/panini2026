package dev.klonima.panini2026.feature.friends.domain

import dev.klonima.panini2026.core.result.AppResult

/**
 * Removes both directions of a friendship in a single atomic write.
 */
class RemoveFriendUseCase(
    private val repository: FriendsRepository,
    private val currentUserId: CurrentUserIdProvider,
) {
    suspend operator fun invoke(friendUserId: String): AppResult<Unit> {
        val me = try {
            currentUserId.invoke()
        } catch (t: Throwable) {
            return AppResult.Failure(t)
        }
        return repository.removeFriend(me = me, other = friendUserId)
    }
}
