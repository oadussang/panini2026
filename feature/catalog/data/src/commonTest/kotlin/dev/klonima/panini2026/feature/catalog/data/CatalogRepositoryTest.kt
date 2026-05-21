package dev.klonima.panini2026.feature.catalog.data

import app.cash.turbine.test
import dev.klonima.panini2026.feature.catalog.api.Category
import dev.klonima.panini2026.feature.catalog.api.Sticker
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class CatalogRepositoryTest {

    private val seedArg = Sticker("FWC_ARG_01", "ARG", 1, "Argentina - Team Photo", Category.TEAM_BADGE)
    private val seedBra = Sticker("FWC_BRA_01", "BRA", 1, "Brazil - Team Photo", Category.TEAM_BADGE)
    private val seedMex = Sticker("FWC_MEX_01", "MEX", 1, "Mexico - Team Photo", Category.TEAM_BADGE)

    @Test
    fun bundled_only_emits_seed_sorted_by_id() = runTest {
        val repo = CatalogRepositoryImpl(
            bundled = bundledWith(listOf(seedBra, seedArg, seedMex)),
            remote = remoteWith(emptyList()),
        )

        repo.stickers.test {
            // First emission: bundle x remote(emptyList from onStart) = sorted bundle.
            val first = awaitItem()
            assertEquals(listOf(seedArg, seedBra, seedMex), first)
            // remote flow emits its real empty value, but value is the same — no
            // new distinct emission required. Cancel to end the cold combine.
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun remote_only_emits_remote_when_bundle_is_empty() = runTest {
        val remoteOnly = Sticker("FWC_USA_01", "USA", 1, "USA Team Photo", Category.TEAM_BADGE)

        val repo = CatalogRepositoryImpl(
            bundled = bundledWith(emptyList()),
            remote = remoteWith(listOf(remoteOnly)),
        )

        repo.stickers.test {
            // Walk emissions until non-empty appears (combine may emit [] first
            // due to onStart fallback before remote produces its real value).
            var observed = awaitItem()
            while (observed.isEmpty()) {
                observed = awaitItem()
            }
            assertEquals(listOf(remoteOnly), observed)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun merge_remote_overrides_bundle_for_matching_ids() = runTest {
        val bundledArg = seedArg.copy(name = "Argentina OLD")
        val remoteArg = seedArg.copy(name = "Argentina NEW (remote override)")

        val repo = CatalogRepositoryImpl(
            bundled = bundledWith(listOf(bundledArg, seedBra)),
            remote = remoteWith(listOf(remoteArg)),
        )

        repo.stickers.test {
            var observed = awaitItem()
            while (observed.none { it.id == "FWC_ARG_01" && it.name.contains("NEW") }) {
                observed = awaitItem()
            }
            // ARG is overridden by remote; BRA is preserved from bundle.
            assertEquals(listOf(remoteArg, seedBra), observed)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun merge_bundle_only_ids_preserved_and_remote_only_ids_added() = runTest {
        val onlyInBundle = seedMex
        val onlyInRemote = Sticker("FWC_USA_01", "USA", 1, "USA Team Photo", Category.TEAM_BADGE)

        val repo = CatalogRepositoryImpl(
            bundled = bundledWith(listOf(onlyInBundle)),
            remote = remoteWith(listOf(onlyInRemote)),
        )

        repo.stickers.test {
            var observed = awaitItem()
            while (observed.size < 2) {
                observed = awaitItem()
            }
            // Sorted by id alphabetically: FWC_MEX_01 < FWC_USA_01.
            assertEquals(listOf(onlyInBundle, onlyInRemote), observed)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun merge_sort_by_id_is_stable() = runTest {
        val mid = Sticker("FWC_BRA_02", "BRA", 2, "Vinicius", Category.PLAYER)
        val last = Sticker("ZZZ_LAST", "ZZZ", 1, "Last", Category.SPECIAL)
        val first = Sticker("AAA_FIRST", "AAA", 1, "First", Category.SPECIAL)

        val repo = CatalogRepositoryImpl(
            bundled = bundledWith(listOf(last, mid)),
            remote = remoteWith(listOf(first)),
        )

        repo.stickers.test {
            var observed = awaitItem()
            while (observed.size < 3) {
                observed = awaitItem()
            }
            assertEquals(listOf("AAA_FIRST", "FWC_BRA_02", "ZZZ_LAST"), observed.map { it.id })
            cancelAndIgnoreRemainingEvents()
        }
    }

    // ----- helpers -----

    /**
     * Build a real [BundledCatalogSource] backed by an in-memory JSON ByteArray.
     * Exercises the parser path as a bonus.
     */
    private fun bundledWith(items: List<Sticker>): BundledCatalogSource =
        BundledCatalogSource(byteLoader = { encodeSeed(items) })

    /**
     * Build a [RemoteCatalogSource] whose `observe()` returns a fixed list flow,
     * bypassing Firebase entirely.
     */
    private fun remoteWith(items: List<Sticker>): RemoteCatalogSource =
        RemoteCatalogSource(
            referenceProvider = { null },
            observeFn = { flowOf(items) },
        )

    private fun encodeSeed(items: List<Sticker>): ByteArray {
        val stickerJson = items.joinToString(",") {
            """{"id":"${it.id}","team":"${it.team}","number":${it.number},"name":"${escape(it.name)}","category":"${it.category.name}"}"""
        }
        return """{"version":"test","stickers":[$stickerJson]}""".encodeToByteArray()
    }

    private fun escape(s: String) = s.replace("\\", "\\\\").replace("\"", "\\\"")
}
