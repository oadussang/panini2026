package dev.klonima.panini2026.feature.friends.domain

import dev.klonima.panini2026.core.result.AppResult
import dev.klonima.panini2026.feature.friends.api.Friend
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

class SendFriendRequestByCodeUseCaseTest {

    @Test
    fun rejectsSelfFriending() = runTest {
        val repo = FakeFriendsRepository().apply {
            codeToUser["ABC123"] = "me"
        }
        val useCase = SendFriendRequestByCodeUseCase(repo, CurrentUserIdProvider { "me" })

        val result = useCase.invoke("ABC123")

        val failure = assertIs<AppResult.Failure>(result)
        assertEquals(CannotFriendYourselfException, failure.error)
        assertTrue(repo.requestsWritten.isEmpty())
    }

    @Test
    fun successOnValidCode() = runTest {
        val repo = FakeFriendsRepository().apply {
            codeToUser["XYZ789"] = "friend-uid"
        }
        val useCase = SendFriendRequestByCodeUseCase(repo, CurrentUserIdProvider { "me" })

        val result = useCase.invoke("XYZ789")

        assertIs<AppResult.Success<Unit>>(result)
        assertEquals(listOf("me" to "friend-uid"), repo.requestsWritten)
    }

    @Test
    fun normalizesInputBeforeLookup() = runTest {
        val repo = FakeFriendsRepository().apply {
            codeToUser["XYZ789"] = "friend-uid"
        }
        val useCase = SendFriendRequestByCodeUseCase(repo, CurrentUserIdProvider { "me" })

        // Lower-case + whitespace should still resolve.
        val result = useCase.invoke("  xyz789  ")
        assertIs<AppResult.Success<Unit>>(result)
    }

    @Test
    fun errorOnUnknownCode() = runTest {
        val repo = FakeFriendsRepository()
        val useCase = SendFriendRequestByCodeUseCase(repo, CurrentUserIdProvider { "me" })

        val result = useCase.invoke("NOPE99")

        val failure = assertIs<AppResult.Failure>(result)
        assertIs<UnknownFriendCodeException>(failure.error)
        assertEquals("NOPE99", (failure.error as UnknownFriendCodeException).code)
    }

    @Test
    fun rejectsBlankInput() = runTest {
        val repo = FakeFriendsRepository()
        val useCase = SendFriendRequestByCodeUseCase(repo, CurrentUserIdProvider { "me" })

        val result = useCase.invoke("   ")

        val failure = assertIs<AppResult.Failure>(result)
        assertIs<IllegalArgumentException>(failure.error)
    }
}

/** In-memory fake — implements all repository ops to keep the surface single-purpose. */
internal class FakeFriendsRepository : FriendsRepository {
    val codeToUser = mutableMapOf<String, String>()
    val requestsWritten = mutableListOf<Pair<String, String>>() // (from, to)
    val acceptsWritten = mutableListOf<Pair<String, String>>() // (me, other)
    val removesWritten = mutableListOf<Pair<String, String>>() // (me, other)

    private val _friends = MutableStateFlow<List<Friend>>(emptyList())
    override val friends: StateFlow<List<Friend>> = _friends

    private val _incoming = MutableStateFlow<List<Friend>>(emptyList())
    override val incomingRequests: StateFlow<List<Friend>> = _incoming

    override suspend fun lookupUserByCode(code: String): AppResult<String?> =
        AppResult.Success(codeToUser[code])

    override suspend fun writeFriendRequest(fromUid: String, toUid: String): AppResult<Unit> {
        requestsWritten += fromUid to toUid
        return AppResult.Success(Unit)
    }

    override suspend fun acceptFriendRequest(me: String, other: String): AppResult<Unit> {
        acceptsWritten += me to other
        return AppResult.Success(Unit)
    }

    override suspend fun removeFriend(me: String, other: String): AppResult<Unit> {
        removesWritten += me to other
        return AppResult.Success(Unit)
    }

    override suspend fun setNickname(me: String, friendUid: String, nickname: String?): AppResult<Unit> {
        return AppResult.Success(Unit)
    }
}
