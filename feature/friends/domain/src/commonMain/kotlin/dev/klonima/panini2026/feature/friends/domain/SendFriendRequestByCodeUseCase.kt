package dev.klonima.panini2026.feature.friends.domain

import dev.klonima.panini2026.core.result.AppResult
import dev.klonima.panini2026.core.result.flatMap

/**
 * Resolves [code] → user id and sends a friend request to that user, rejecting:
 *  - unknown codes (`UnknownFriendCodeException`),
 *  - self-friending (`CannotFriendYourselfException`).
 *
 * The actual RTDB write is delegated to [FriendsRepository.writeFriendRequest]
 * which uses a single-path set with a server timestamp.
 */
class SendFriendRequestByCodeUseCase(
    private val repository: FriendsRepository,
    private val currentUserId: CurrentUserIdProvider,
) {
    suspend operator fun invoke(code: String): AppResult<Unit> {
        val normalized = code.trim().uppercase()
        if (normalized.isEmpty()) {
            return AppResult.Failure(IllegalArgumentException("Friend code cannot be empty"))
        }

        val me = try {
            currentUserId.invoke()
        } catch (t: Throwable) {
            return AppResult.Failure(t)
        }

        return repository.lookupUserByCode(normalized).flatMap { resolvedUid ->
            when {
                resolvedUid == null -> AppResult.Failure(UnknownFriendCodeException(normalized))
                resolvedUid == me -> AppResult.Failure(CannotFriendYourselfException)
                else -> repository.writeFriendRequest(fromUid = me, toUid = resolvedUid)
            }
        }
    }
}

class UnknownFriendCodeException(val code: String) :
    NoSuchElementException("No user is registered with friend code '$code'")

object CannotFriendYourselfException :
    IllegalStateException("You cannot send a friend request to yourself")
