package dev.klonima.panini2026.feature.compare.di

import dev.klonima.panini2026.feature.compare.domain.ComputeTradeableUseCase
import dev.klonima.panini2026.feature.compare.presentation.mvi.CompareStore
import dev.klonima.panini2026.feature.friends.api.FriendsApi
import kotlinx.coroutines.CoroutineScope
import org.koin.core.module.Module
import org.koin.core.parameter.parametersOf
import org.koin.core.qualifier.named
import org.koin.dsl.module

/**
 * Koin module wiring the compare feature.
 *
 * Compare is a pure consumer: it does not register any data sources of its
 * own. We expect the host (`composeApp`) to register implementations of
 * `CatalogApi`, `AlbumApi`, `DuplicatesApi`, `FriendsApi` from the respective
 * feature modules' `:di` modules. This module then composes them into the
 * use case and the Store factory.
 *
 * `CompareStore` requires a `myUserId` and a `CoroutineScope` that are only
 * known at the call site (typically a ViewModel / platform wrapper), so it
 * is provided via `factory` with parameter injection.
 *
 * Usage:
 *   val store: CompareStore = get { parametersOf(currentUserId, viewModelScope) }
 */
val compareModule: Module = module {

    factory {
        ComputeTradeableUseCase(
            catalog = get(),
            album = get(),
            duplicates = get(),
        )
    }

    factory { (myUserId: String, scope: CoroutineScope) ->
        CompareStore(
            myUserId = myUserId,
            friends = get<FriendsApi>(),
            computeTradeable = get(),
            scope = scope,
        )
    }

    // Convenience marker: lets the host app verify the module was registered.
    single(named("compareModuleLoaded")) { true }
}
