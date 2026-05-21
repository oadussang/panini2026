package dev.klonima.panini2026.feature.album.presentation

import app.cash.turbine.test
import dev.klonima.panini2026.feature.album.domain.AlbumRepository
import dev.klonima.panini2026.feature.album.domain.ToggleStickerOwnedUseCase
import dev.klonima.panini2026.feature.catalog.api.Category
import dev.klonima.panini2026.feature.catalog.api.CatalogApi
import dev.klonima.panini2026.feature.catalog.api.Sticker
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

private class FakeAlbumRepository(initialOwned: Set<String> = emptySet()) : AlbumRepository {
    val owned = MutableStateFlow(initialOwned)
    val writes = mutableListOf<Pair<String, Boolean>>()
    override fun observeOwned(userId: String): Flow<Set<String>> = owned.asStateFlow()
    override suspend fun setOwned(stickerId: String, owned: Boolean) {
        writes += stickerId to owned
        // Mimic the real backend: the next observeOwned snapshot includes the change.
        this.owned.value = if (owned) this.owned.value + stickerId else this.owned.value - stickerId
    }
}

private fun sticker(id: String, team: String = "ARG", number: Int = 1, name: String = id) =
    Sticker(id = id, team = team, number = number, name = name, category = Category.PLAYER)

// --- Tests --------------------------------------------------------------

class AlbumStoreTest {

    @Test
    fun stateMergesCatalogAndOwnedSet() = runTest {
        val catalog = FakeCatalogApi(listOf(sticker("S1"), sticker("S2")))
        val repo = FakeAlbumRepository(initialOwned = setOf("S2"))
        val store = AlbumStore(
            catalogApi = catalog,
            repository = repo,
            toggleOwned = ToggleStickerOwnedUseCase(repo),
            myUserId = "uid-1",
            scope = TestScope(testScheduler),
        )

        store.state.test {
            // Initial empty state; merged state follows once the combine fires.
            assertEquals(AlbumState(), awaitItem())
            val merged = awaitItem()
            assertEquals(false, merged.loading)
            assertEquals(2, merged.stickers.size)
            assertEquals(setOf("S2"), merged.owned)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun toggleOwnedFlipsTheRightStickerId() = runTest {
        val catalog = FakeCatalogApi(listOf(sticker("S1"), sticker("S2")))
        val repo = FakeAlbumRepository(initialOwned = setOf("S1"))
        val store = AlbumStore(
            catalogApi = catalog,
            repository = repo,
            toggleOwned = ToggleStickerOwnedUseCase(repo),
            myUserId = "uid-1",
            scope = TestScope(testScheduler),
        )

        store.state.test {
            // Drain the initial + first merged emission.
            awaitItem() // initial
            awaitItem() // merged with S1 owned

            store.dispatch(AlbumIntent.ToggleOwned("S1"))
            // After toggle, S1 should no longer be owned.
            val afterToggleOff = awaitItem()
            assertEquals(emptySet(), afterToggleOff.owned)

            store.dispatch(AlbumIntent.ToggleOwned("S2"))
            val afterToggleOn = awaitItem()
            assertEquals(setOf("S2"), afterToggleOn.owned)

            cancelAndIgnoreRemainingEvents()
        }

        assertTrue("S1" to false in repo.writes)
        assertTrue("S2" to true in repo.writes)
    }
}
