package dev.klonima.panini2026.feature.duplicates.presentation

import app.cash.turbine.test
import dev.klonima.panini2026.feature.catalog.api.Category
import dev.klonima.panini2026.feature.catalog.api.CatalogApi
import dev.klonima.panini2026.feature.catalog.api.Sticker
import dev.klonima.panini2026.feature.duplicates.domain.DecrementDuplicateUseCase
import dev.klonima.panini2026.feature.duplicates.domain.DuplicatesRepository
import dev.klonima.panini2026.feature.duplicates.domain.IncrementDuplicateUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

// --- Fakes --------------------------------------------------------------

private class FakeCatalogApi(initial: List<Sticker>) : CatalogApi {
    val backing = MutableStateFlow(initial)
    override val stickers: Flow<List<Sticker>> = backing.asStateFlow()
    override suspend fun refresh() = Unit
}

private class FakeDuplicatesRepository(
    initial: Map<String, Int> = emptyMap(),
) : DuplicatesRepository {
    val state = MutableStateFlow(initial)
    val writes = mutableListOf<Pair<String, Int>>()
    override fun observeDuplicates(userId: String): Flow<Map<String, Int>> = state.asStateFlow()
    override suspend fun setCount(stickerId: String, count: Int) {
        writes += stickerId to count
        // Mimic real backend: 0 deletes, positive updates.
        state.value = if (count <= 0) {
            state.value - stickerId
        } else {
            state.value + (stickerId to count)
        }
    }
}

private fun sticker(id: String, team: String = "ARG", number: Int = 1, name: String = id) =
    Sticker(id = id, team = team, number = number, name = name, category = Category.PLAYER)

// --- Tests --------------------------------------------------------------

class DuplicatesStoreTest {

    @Test
    fun incrementIncreasesCountForRightSticker() = runTest {
        val catalog = FakeCatalogApi(listOf(sticker("S1"), sticker("S2", number = 2)))
        val repo = FakeDuplicatesRepository(initial = mapOf("S1" to 2))
        val store = DuplicatesStore(
            catalogApi = catalog,
            repository = repo,
            increment = IncrementDuplicateUseCase(repo),
            decrement = DecrementDuplicateUseCase(repo),
            myUserId = "uid-1",
            scope = TestScope(testScheduler),
        )

        store.state.test {
            awaitItem() // initial
            val merged = awaitItem()
            assertEquals(1, merged.items.size)
            assertEquals("S1" to 2, merged.items.single().let { it.first.id to it.second })

            store.dispatch(DuplicatesIntent.Increment("S1"))
            val afterInc = awaitItem()
            assertEquals(1, afterInc.items.size)
            assertEquals(3, afterInc.items.single().second)

            cancelAndIgnoreRemainingEvents()
        }

        assertTrue("S1" to 3 in repo.writes)
    }

    @Test
    fun decrementRemovesEntryWhenReachingZero() = runTest {
        val catalog = FakeCatalogApi(listOf(sticker("S1")))
        val repo = FakeDuplicatesRepository(initial = mapOf("S1" to 1))
        val store = DuplicatesStore(
            catalogApi = catalog,
            repository = repo,
            increment = IncrementDuplicateUseCase(repo),
            decrement = DecrementDuplicateUseCase(repo),
            myUserId = "uid-1",
            scope = TestScope(testScheduler),
        )

        store.state.test {
            awaitItem() // initial
            val merged = awaitItem()
            assertEquals(1, merged.items.size)

            store.dispatch(DuplicatesIntent.Decrement("S1"))
            val afterDec = awaitItem()
            // Reaching 0 must remove the entry from the visible list.
            assertEquals(emptyList(), afterDec.items)

            cancelAndIgnoreRemainingEvents()
        }

        // Repo received the delete signal (count = 0).
        assertEquals("S1" to 0, repo.writes.single())
    }
}
