package dev.klonima.panini2026.feature.catalog.domain

/**
 * Trigger an explicit refresh of the remote catalog. Safe to invoke repeatedly —
 * implementations debounce / coalesce as appropriate. Never throws on transient
 * network errors.
 */
class RefreshCatalogUseCase(
    private val repository: CatalogRepository,
) {
    suspend operator fun invoke() {
        repository.refresh()
    }
}
