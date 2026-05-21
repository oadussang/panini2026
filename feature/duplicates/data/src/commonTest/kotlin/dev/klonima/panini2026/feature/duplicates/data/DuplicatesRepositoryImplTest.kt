package dev.klonima.panini2026.feature.duplicates.data

import app.cash.turbine.test
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

private class FakeRemote : DuplicatesRemoteSource {
    val backing = MutableStateFlow<Map<String, Int>>(emptyMap())
    val writes = mutableListOf<Triple<String, String, Int>>()

    override fun observeDuplicates(userId: String): Flow<Map<String, Int>> = backing.asStateFlow()

    override suspend fun setCount(userId: String, stickerId: String, count: Int) {
        writes += Triple(userId, stickerId, count)
        backing.value = if (count <= 0) backing.value - stickerId else backing.value + (stickerId to count)
    }
}

class DuplicatesRepositoryImplTest {

    @Test
    fun observeDuplicatesDelegatesToRemote() = runTest {
        val remote = FakeRemote().apply { backing.value = mapOf("A" to 1, "B" to 3) }
        val sut = DuplicatesRepositoryImpl(remote = remote, myUserId = "me")

        sut.observeDuplicates("friend").test {
            assertEquals(mapOf("A" to 1, "B" to 3), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun setCountAlwaysWritesToMyUserId() = runTest {
        val remote = FakeRemote()
        val sut = DuplicatesRepositoryImpl(remote = remote, myUserId = "me")

        sut.setCount(stickerId = "S1", count = 5)
        sut.setCount(stickerId = "S1", count = 0)

        assertEquals(
            listOf(
                Triple("me", "S1", 5),
                Triple("me", "S1", 0),
            ),
            remote.writes,
        )
    }
}
