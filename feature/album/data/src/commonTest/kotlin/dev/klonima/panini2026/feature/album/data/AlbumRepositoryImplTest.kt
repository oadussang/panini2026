package dev.klonima.panini2026.feature.album.data

import app.cash.turbine.test
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

private class FakeRemote : AlbumRemoteSource {
    val backing = MutableStateFlow<Set<String>>(emptySet())
    val writes = mutableListOf<Triple<String, String, Boolean>>()

    override fun observeOwned(userId: String): Flow<Set<String>> = backing.asStateFlow()

    override suspend fun setOwned(userId: String, stickerId: String, owned: Boolean) {
        writes += Triple(userId, stickerId, owned)
        backing.value = if (owned) backing.value + stickerId else backing.value - stickerId
    }
}

class AlbumRepositoryImplTest {

    @Test
    fun observeOwnedDelegatesToRemote() = runTest {
        val remote = FakeRemote().apply { backing.value = setOf("A", "B") }
        val sut = AlbumRepositoryImpl(remote = remote, myUserId = "me")

        sut.observeOwned("friend").test {
            assertEquals(setOf("A", "B"), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun setOwnedAlwaysTargetsMyUserIdEvenIfCalledFromAnotherContext() = runTest {
        val remote = FakeRemote()
        val sut = AlbumRepositoryImpl(remote = remote, myUserId = "me")

        sut.setOwned(stickerId = "FWC_ARG_01", owned = true)
        sut.setOwned(stickerId = "FWC_ARG_01", owned = false)

        // Writes always go to "me" — security boundary enforced by construction.
        assertEquals(
            listOf(
                Triple("me", "FWC_ARG_01", true),
                Triple("me", "FWC_ARG_01", false),
            ),
            remote.writes,
        )
    }
}
