package dev.klonima.panini2026.feature.catalog.data

import dev.klonima.panini2026.feature.catalog.api.CatalogApi
import dev.klonima.panini2026.feature.catalog.api.Sticker
import dev.klonima.panini2026.feature.catalog.domain.CatalogRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.onStart

/**
 * Production implementation. Merges bundled + remote into a single sorted stream.
 *
 * Merge semantics:
 *  - Start with the bundled snapshot (always present, ships with the binary).
 *  - Overlay every entry the remote source emits, keyed by [Sticker.id]. Remote
 *    wins on collisions — this is how we ship catalog hotfixes between releases.
 *  - Entries that exist only in bundle (remote silent) are preserved.
 *  - Entries that exist only in remote (new stickers added server-side) are added.
 *  - Output is sorted by `id` to keep emissions stable for diff-aware UIs.
 *
 * Satisfies both [CatalogApi] (external port) and [CatalogRepository] (internal
 * domain port). Wiring this single instance against both interfaces in DI keeps
 * the dependency graph tight.
 */
class CatalogRepositoryImpl(
    private val bundled: BundledCatalogSource,
    private val remote: RemoteCatalogSource,
) : CatalogApi, CatalogRepository {

    override val stickers: Flow<List<Sticker>> = combine(
        bundled.observe(),
        remote.observe().onStart { emit(emptyList()) },
    ) { bundle, remoteList ->
        val byId = bundle.associateBy { it.id }.toMutableMap()
        remoteList.forEach { byId[it.id] = it }
        byId.values.sortedBy { it.id }
    }

    override suspend fun refresh() {
        remote.refresh()
    }
}
