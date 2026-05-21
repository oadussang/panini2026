package dev.klonima.panini2026.feature.catalog.api

import kotlinx.coroutines.flow.Flow

/**
 * Public port for the catalog feature. This is the ONLY type other features should
 * import from `:feature:catalog:*` — everything else (domain/data/presentation/di)
 * is implementation detail.
 *
 * The catalog is a hybrid source: it always has a bundled JSON seed as a baseline,
 * and merges in remote overrides (Firebase RTDB `/catalog/stickers`) on top. Remote
 * always wins per `id`.
 *
 * Implementations are expected to:
 *  - Emit at least once with the bundled snapshot immediately on collection.
 *  - Continue to emit new merged snapshots when the remote source updates.
 *  - Never throw on the cold stream; failures degrade to "bundled only".
 */
interface CatalogApi {
    /**
     * Hot-ish reactive stream of the merged sticker catalog. Sorted by `id`.
     *
     * Collectors get a snapshot on subscription and updates thereafter. Safe to
     * collect from multiple call sites — implementations should share upstream work.
     */
    val stickers: Flow<List<Sticker>>

    /**
     * Force a refresh of the remote source. The bundled source is static, so this
     * is a no-op for it. Useful for pull-to-refresh affordances.
     *
     * Should never throw on transient network errors — failures are observed via
     * the [stickers] stream falling back to the last good value.
     */
    suspend fun refresh()
}
