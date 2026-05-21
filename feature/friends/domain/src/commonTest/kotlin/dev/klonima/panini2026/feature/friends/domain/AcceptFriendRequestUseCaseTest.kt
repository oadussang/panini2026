package dev.klonima.panini2026.feature.friends.domain

import dev.klonima.panini2026.core.result.AppResult
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

class AcceptFriendRequestUseCaseTest {

    @Test
    fun writesBidirectionalEdgesAndDeletesRequest() = runTest {
        // The repository fake records that `acceptFriendRequest` was called with the
        // expected `(me, other)` pair. The actual multi-path map is asserted in the
        // FirebaseFriendsSource integration; here we only verify the use case routes
        // the call correctly.
        val repo = FakeFriendsRepository()
        val useCase = AcceptFriendRequestUseCase(repo, CurrentUserIdProvider { "me-uid" })

        val result = useCase.invoke(friendUserId = "friend-uid")

        assertIs<AppResult.Success<Unit>>(result)
        assertEquals(listOf("me-uid" to "friend-uid"), repo.acceptsWritten)
    }

    @Test
    fun rejectsSelfAccept() = runTest {
        val repo = FakeFriendsRepository()
        val useCase = AcceptFriendRequestUseCase(repo, CurrentUserIdProvider { "me-uid" })

        val result = useCase.invoke(friendUserId = "me-uid")

        val failure = assertIs<AppResult.Failure>(result)
        assertIs<IllegalStateException>(failure.error)
        assertEquals(emptyList(), repo.acceptsWritten)
    }

    @Test
    fun surfacesAuthFailure() = runTest {
        val repo = FakeFriendsRepository()
        val useCase = AcceptFriendRequestUseCase(repo, CurrentUserIdProvider { error("not signed in") })

        val result = useCase.invoke(friendUserId = "friend-uid")

        val failure = assertIs<AppResult.Failure>(result)
        assertEquals("not signed in", failure.error.message)
        assertEquals(emptyList(), repo.acceptsWritten)
    }
}
