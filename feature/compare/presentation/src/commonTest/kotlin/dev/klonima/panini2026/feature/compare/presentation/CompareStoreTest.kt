package dev.klonima.panini2026.feature.compare.presentation

import app.cash.turbine.test
import dev.klonima.panini2026.core.result.AppResult
import dev.klonima.panini2026.feature.album.api.AlbumApi
import dev.klonima.panini2026.feature.catalog.api.CatalogApi
import dev.klonima.panini2026.feature.catalog.api.Category
import dev.klonima.panini2026.feature.catalog.api.Sticker
import dev.klonima.panini2026.feature.compare.domain.ComputeTradeableUseCase
import dev.klonima.panini2026.feature.compare.presentation.mvi.CompareIntent
import dev.klonima.panini2026.feature.compare.presentation.mvi.CompareState
import dev.klonima.panini2026.feature.compare.presentation.mvi.CompareStore
import dev.klonima.panini2026.feature.duplicates.api.DuplicatesApi
import dev.klonima.panini2026.feature.friends.api.Friend
import dev.klonima.panini2026.feature.friends.api.FriendsApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

private const val ME = "me"

private fun sticker(id: String, team: String = "ARG", number: Int = 1) =
    Sticker(id, team, number, "Sticker $id", Category.PLAYER)

private class FakeCatalogApi(initial: List<Sticker>) : CatalogApi {
    val state = MutableStateFlow(initial)
    override val stickers: Flow<List<Sticker>> = state
    override suspend fun refresh() {}
}

private class FakeAlbumApi(private val owned: Map<String, Set<String>>) : AlbumApi {
    private val flows = mutableMapOf<String, MutableStateFlow<Set<String>>>()
    fun flowFor(userId: String): MutableStateFlow<Set<String>> =
        flows.getOrPut(userId) { MutableStateFlow(owned[userId] ?: emptySet()) }
    override fun observeOwned(userId: String): Flow<Set<String>> = flowFor(userId)
}

private class FakeDuplicatesApi(
    private val dupes: Map<String, Map<String, Int>>,
) : DuplicatesApi {
    private val flows = mutableMapOf<String, MutableStateFlow<Map<String, Int>>>()
    fun flowFor(userId: String): MutableStateFlow<Map<String, Int>> =
        flows.getOrPut(userId) { MutableStateFlow(dupes[userId] ?: emptyMap()) }
    override fun observeDuplicates(userId: String): Flow<Map<String, Int>> = flowFor(userId)
}

private class FakeFriendsApi(initial: List<Friend>) : FriendsApi {
    val state = MutableStateFlow(initial)
    override val friends: Flow<List<Friend>> = state
    override val incomingRequests: Flow<List<Friend>> = MutableStateFlow(emptyList())
    override suspend fun sendRequest(code: String): AppResult<Unit> = AppResult.Success(Unit)
    override suspend fun accept(friendUserId: String): AppResult<Unit> = AppResult.Success(Unit)
    override suspend fun remove(friendUserId: String): AppResult<Unit> = AppResult.Success(Unit)
    override suspend fun setNickname(friendUserId: String, nickname: String?): AppResult<Unit> = AppResult.Success(Unit)
}

class CompareStoreTest {

    @Test
    fun initialStateIsEmptyAndNotLoading() = runTest {
        val store = CompareStore(
            myUserId = ME,
            friends = FakeFriendsApi(emptyList()),
            computeTradeable = ComputeTradeableUseCase(
                FakeCatalogApi(emptyList()),
                FakeAlbumApi(emptyMap()),
                FakeDuplicatesApi(emptyMap()),
            ),
            scope = TestScope(testScheduler),
        )

        store.state.test {
            val initial = awaitItem()
            assertEquals(false, initial.loading)
            assertEquals(emptyList(), initial.friends)
            assertNull(initial.selectedFriendUid)
            assertTrue(initial.tradeables.isEmpty())
            assertNull(initial.error)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun selectFriendTriggersRecomputation() = runTest {
        val friend = Friend(userId = "f1", friendCode = "FRI001", displayName = "Friend One")
        val friends = FakeFriendsApi(listOf(friend))
        val catalog = FakeCatalogApi(listOf(sticker("a"), sticker("b")))
        val album = FakeAlbumApi(mapOf(ME to emptySet()))
        val duplicates = FakeDuplicatesApi(mapOf("f1" to mapOf("a" to 2)))

        val store = CompareStore(
            myUserId = ME,
            friends = friends,
            computeTradeable = ComputeTradeableUseCase(catalog, album, duplicates),
            scope = TestScope(testScheduler),
        )

        store.state.test {
            awaitInitialUntil { it.friends.isNotEmpty() }

            store.dispatch(CompareIntent.SelectFriend("f1"))

            val selected = awaitMatching { it.selectedFriendUid == "f1" }
            assertEquals("f1", selected.selectedFriendUid)

            val populated = awaitMatching { it.tradeables.isNotEmpty() }
            assertEquals(listOf("a"), populated.tradeables.map { it.sticker.id })
            assertEquals(2, populated.tradeables[0].friendDuplicateCount)
            assertEquals(false, populated.loading)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun switchingFriendsCancelsPreviousComputation() = runTest {
        val f1 = Friend("f1", "FRI001", "Friend One")
        val f2 = Friend("f2", "FRI002", "Friend Two")
        val friends = FakeFriendsApi(listOf(f1, f2))

        val catalog = FakeCatalogApi(
            listOf(
                sticker("a", team = "ARG", number = 1),
                sticker("b", team = "BRA", number = 1),
            ),
        )
        val album = FakeAlbumApi(mapOf(ME to emptySet()))
        val duplicates = FakeDuplicatesApi(
            mapOf(
                "f1" to mapOf("a" to 1),
                "f2" to mapOf("b" to 3),
            ),
        )

        val store = CompareStore(
            myUserId = ME,
            friends = friends,
            computeTradeable = ComputeTradeableUseCase(catalog, album, duplicates),
            scope = TestScope(testScheduler),
        )

        store.state.test {
            awaitInitialUntil { it.friends.size == 2 }

            store.dispatch(CompareIntent.SelectFriend("f1"))
            val first = awaitMatching {
                it.selectedFriendUid == "f1" && it.tradeables.map { t -> t.sticker.id } == listOf("a")
            }
            assertEquals(listOf("a"), first.tradeables.map { it.sticker.id })

            store.dispatch(CompareIntent.SelectFriend("f2"))
            val second = awaitMatching {
                it.selectedFriendUid == "f2" && it.tradeables.map { t -> t.sticker.id } == listOf("b")
            }
            assertEquals(listOf("b"), second.tradeables.map { it.sticker.id })
            assertEquals(3, second.tradeables[0].friendDuplicateCount)

            cancelAndIgnoreRemainingEvents()
        }
    }
}

private suspend fun app.cash.turbine.ReceiveTurbine<CompareState>.awaitMatching(
    predicate: (CompareState) -> Boolean,
): CompareState {
    while (true) {
        val item = awaitItem()
        if (predicate(item)) return item
    }
}

private suspend fun app.cash.turbine.ReceiveTurbine<CompareState>.awaitInitialUntil(
    predicate: (CompareState) -> Boolean,
): CompareState = awaitMatching(predicate)
