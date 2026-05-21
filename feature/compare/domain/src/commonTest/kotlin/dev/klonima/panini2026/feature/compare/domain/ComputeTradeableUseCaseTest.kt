package dev.klonima.panini2026.feature.compare.domain

import app.cash.turbine.test
import dev.klonima.panini2026.feature.compare.domain.fakes.FakeAlbumApi
import dev.klonima.panini2026.feature.compare.domain.fakes.FakeCatalogApi
import dev.klonima.panini2026.feature.compare.domain.fakes.FakeDuplicatesApi
import dev.klonima.panini2026.feature.compare.domain.fakes.sticker
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private const val ME = "me"
private const val FRIEND = "friend"

class ComputeTradeableUseCaseTest {

    @Test
    fun intersectionOfThreeFlowsIsComputedCorrectly() = runTest {
        val catalog = FakeCatalogApi(
            listOf(
                sticker("a", team = "ARG", number = 1),
                sticker("b", team = "BRA", number = 1),
                sticker("c", team = "ARG", number = 2),
            ),
        )
        val album = FakeAlbumApi(mapOf(ME to setOf("c"))) // I own only `c`
        val duplicates = FakeDuplicatesApi(
            mapOf(FRIEND to mapOf("a" to 2, "c" to 1)), // friend has dupes of `a` and `c`
        )

        val useCase = ComputeTradeableUseCase(catalog, album, duplicates)

        useCase(ME, FRIEND).test {
            val result = awaitItem()
            // Only `a` qualifies: I don't own it AND friend has it duplicated.
            // `b` excluded (friend has no dupe), `c` excluded (I own it).
            assertEquals(1, result.size)
            assertEquals("a", result[0].sticker.id)
            assertEquals(2, result[0].friendDuplicateCount)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun excludesStickersIAlreadyOwn() = runTest {
        val catalog = FakeCatalogApi(listOf(sticker("a"), sticker("b")))
        val album = FakeAlbumApi(mapOf(ME to setOf("a", "b")))
        val duplicates = FakeDuplicatesApi(mapOf(FRIEND to mapOf("a" to 5, "b" to 3)))

        val useCase = ComputeTradeableUseCase(catalog, album, duplicates)

        useCase(ME, FRIEND).test {
            assertEquals(emptyList(), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun excludesStickersFriendDoesNotDuplicate() = runTest {
        val catalog = FakeCatalogApi(listOf(sticker("a"), sticker("b")))
        val album = FakeAlbumApi(mapOf(ME to emptySet()))
        val duplicates = FakeDuplicatesApi(mapOf(FRIEND to emptyMap()))

        val useCase = ComputeTradeableUseCase(catalog, album, duplicates)

        useCase(ME, FRIEND).test {
            assertEquals(emptyList(), awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun includesOnlyWhenFriendDuplicateCountIsAtLeastOne() = runTest {
        val catalog = FakeCatalogApi(listOf(sticker("a"), sticker("b"), sticker("c")))
        val album = FakeAlbumApi(mapOf(ME to emptySet()))
        // Note: stickerId mapped to 0 should NOT qualify (per spec: >= 1).
        // In practice the data layer should not write 0, but the use case must be
        // defensive about it.
        val duplicates = FakeDuplicatesApi(
            mapOf(FRIEND to mapOf("a" to 1, "b" to 0, "c" to 4)),
        )

        val useCase = ComputeTradeableUseCase(catalog, album, duplicates)

        useCase(ME, FRIEND).test {
            val result = awaitItem()
            assertEquals(listOf("a", "c"), result.map { it.sticker.id })
            assertEquals(1, result[0].friendDuplicateCount)
            assertEquals(4, result[1].friendDuplicateCount)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun resultsSortedByTeamThenNumber() = runTest {
        val catalog = FakeCatalogApi(
            listOf(
                // Intentionally out of order.
                sticker("z", team = "MEX", number = 2),
                sticker("y", team = "ARG", number = 3),
                sticker("x", team = "ARG", number = 1),
                sticker("w", team = "MEX", number = 1),
            ),
        )
        val album = FakeAlbumApi(mapOf(ME to emptySet()))
        val duplicates = FakeDuplicatesApi(
            mapOf(FRIEND to mapOf("x" to 1, "y" to 1, "z" to 1, "w" to 1)),
        )

        val useCase = ComputeTradeableUseCase(catalog, album, duplicates)

        useCase(ME, FRIEND).test {
            val ids = awaitItem().map { it.sticker.id }
            // ARG#1, ARG#3, MEX#1, MEX#2
            assertEquals(listOf("x", "y", "w", "z"), ids)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun reactsWhenMyOwnedSetChanges() = runTest {
        val catalog = FakeCatalogApi(listOf(sticker("a"), sticker("b")))
        val album = FakeAlbumApi(mapOf(ME to emptySet()))
        val duplicates = FakeDuplicatesApi(mapOf(FRIEND to mapOf("a" to 1, "b" to 1)))

        val useCase = ComputeTradeableUseCase(catalog, album, duplicates)

        useCase(ME, FRIEND).test {
            assertEquals(listOf("a", "b"), awaitItem().map { it.sticker.id })

            // Now I pasted `a` — it should drop out of the tradeable list.
            album.flowFor(ME).value = setOf("a")
            assertEquals(listOf("b"), awaitItem().map { it.sticker.id })

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun reactsWhenFriendDuplicatesChange() = runTest {
        val catalog = FakeCatalogApi(listOf(sticker("a"), sticker("b")))
        val album = FakeAlbumApi(mapOf(ME to emptySet()))
        val duplicates = FakeDuplicatesApi(mapOf(FRIEND to mapOf("a" to 1)))

        val useCase = ComputeTradeableUseCase(catalog, album, duplicates)

        useCase(ME, FRIEND).test {
            assertEquals(listOf("a"), awaitItem().map { it.sticker.id })

            // Friend traded `a` away (count goes to 0) and now has a dupe of `b`.
            duplicates.flowFor(FRIEND).value = mapOf("a" to 0, "b" to 2)
            assertEquals(listOf("b"), awaitItem().map { it.sticker.id })

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun emptyInputsYieldEmptyListWithoutCrashing() = runTest {
        val catalog = FakeCatalogApi(initial = emptyList())
        val album = FakeAlbumApi()
        val duplicates = FakeDuplicatesApi()

        val useCase = ComputeTradeableUseCase(catalog, album, duplicates)

        useCase(ME, FRIEND).test {
            assertTrue(awaitItem().isEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
