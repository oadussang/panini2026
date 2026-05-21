package dev.klonima.panini2026.feature.catalog.domain

import dev.klonima.panini2026.feature.catalog.api.Sticker
import kotlinx.coroutines.flow.Flow

/**
 * Observe the merged catalog (bundled + remote overrides). Hot stream that emits
 * the current snapshot on subscription and on every catalog change.
 */
class GetCatalogUseCase(
    private val repository: CatalogRepository,
) {
    operator fun invoke(): Flow<List<Sticker>> = repository.stickers
}
