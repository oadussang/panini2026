package dev.klonima.panini2026.feature.catalog.di

import dev.klonima.panini2026.feature.catalog.api.CatalogApi
import dev.klonima.panini2026.feature.catalog.data.BundledCatalogSource
import dev.klonima.panini2026.feature.catalog.data.CatalogRepositoryImpl
import dev.klonima.panini2026.feature.catalog.data.RemoteCatalogSource
import dev.klonima.panini2026.feature.catalog.domain.CatalogRepository
import dev.klonima.panini2026.feature.catalog.domain.GetCatalogUseCase
import dev.klonima.panini2026.feature.catalog.domain.RefreshCatalogUseCase
import org.koin.core.qualifier.named
import org.koin.dsl.module

/**
 * Qualifier for the byte-loader that feeds [BundledCatalogSource]. The actual
 * implementation lives in `:composeApp` (where compose resources are generated)
 * and is registered as `single<suspend () -> ByteArray>(named(CatalogSeedLoader))`.
 *
 * For tests, replace the binding with a constant byte array.
 */
const val CatalogSeedLoader: String = "catalog.seed.loader"

/**
 * Koin module wiring the catalog feature.
 *
 * Wiring contract:
 *  - `single<CatalogRepositoryImpl>` — concrete, owns the merged stream lifecycle.
 *  - Both [CatalogApi] and [CatalogRepository] resolve to the same instance, so
 *    consumers inside the feature and outside (via api) see one source of truth.
 *  - The bundled byte-loader MUST be registered by the host module
 *    (`composeApp`) before resolving any catalog binding.
 */
val catalogModule = module {
    single {
        @Suppress("UNCHECKED_CAST")
        val loader = get<suspend () -> ByteArray>(named(CatalogSeedLoader))
        BundledCatalogSource(byteLoader = loader)
    }
    single { RemoteCatalogSource() }

    single { CatalogRepositoryImpl(bundled = get(), remote = get()) }
    single<CatalogApi> { get<CatalogRepositoryImpl>() }
    single<CatalogRepository> { get<CatalogRepositoryImpl>() }

    factory { GetCatalogUseCase(repository = get()) }
    factory { RefreshCatalogUseCase(repository = get()) }
}
