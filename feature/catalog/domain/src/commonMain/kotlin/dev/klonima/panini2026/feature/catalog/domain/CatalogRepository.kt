package dev.klonima.panini2026.feature.catalog.domain

import dev.klonima.panini2026.feature.catalog.api.Sticker
import kotlinx.coroutines.flow.Flow

/**
 * Domain-layer port. The data module provides the implementation; presentation
 * and other features consume this through use cases (or the [dev.klonima.panini2026.feature.catalog.api.CatalogApi]
 * facade if outside the catalog feature).
 *
 * Identical surface to [dev.klonima.panini2026.feature.catalog.api.CatalogApi] — the api type
 * is intentionally a re-statement so external consumers depend only on `:api`
 * while internal callers can use either. The implementation satisfies both.
 */
interface CatalogRepository {
    val stickers: Flow<List<Sticker>>
    suspend fun refresh()
}
