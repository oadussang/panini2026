package dev.klonima.panini2026.feature.duplicates.di

import dev.klonima.panini2026.feature.catalog.api.CatalogApi
import dev.klonima.panini2026.feature.duplicates.api.DuplicatesApi
import dev.klonima.panini2026.feature.duplicates.data.DuplicatesRemoteSource
import dev.klonima.panini2026.feature.duplicates.data.DuplicatesRepositoryImpl
import dev.klonima.panini2026.feature.duplicates.data.FirebaseDuplicatesSource
import dev.klonima.panini2026.feature.duplicates.domain.DecrementDuplicateUseCase
import dev.klonima.panini2026.feature.duplicates.domain.DuplicatesRepository
import dev.klonima.panini2026.feature.duplicates.domain.IncrementDuplicateUseCase
import dev.klonima.panini2026.feature.duplicates.domain.ObserveMyDuplicatesUseCase
import dev.klonima.panini2026.feature.duplicates.presentation.DuplicatesStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.runBlocking
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.binds
import org.koin.dsl.module

/**
 * Qualifier used to look up the current-user-id provider. Must match the one
 * registered by the composeApp wiring (Phase 5). Declared here too so both
 * features can be assembled independently in tests / previews without pulling
 * in `:feature:album:di`.
 */
private val CurrentUserIdProvider = named("panini.currentUserId")

/**
 * Koin module for the duplicates feature.
 *
 * Bindings mirror `albumModule`:
 *  - [DuplicatesRemoteSource] -> [FirebaseDuplicatesSource] (single).
 *  - [DuplicatesRepository] and [DuplicatesApi] resolve to one
 *    [DuplicatesRepositoryImpl] instance behind two interfaces.
 *  - Use cases factory-scoped.
 *  - [DuplicatesStore] factory takes a [CoroutineScope] parameter.
 *
 * Depends on a `suspend () -> String` provider registered under
 * [CurrentUserIdProvider] (set by the composeApp from
 * `AuthApi.ensureSignedIn().id` once Phase 2 lands).
 */
fun duplicatesModule(): Module = module {

    single<DuplicatesRemoteSource> { FirebaseDuplicatesSource() }

    single {
        val provider = get<suspend () -> String>(CurrentUserIdProvider)
        val myUserId = runBlocking { provider() }
        DuplicatesRepositoryImpl(
            remote = get(),
            myUserId = myUserId,
        )
    } binds arrayOf(DuplicatesRepository::class, DuplicatesApi::class)

    factory { IncrementDuplicateUseCase(repository = get()) }
    factory { DecrementDuplicateUseCase(repository = get()) }
    factory {
        ObserveMyDuplicatesUseCase(
            currentUserId = get(CurrentUserIdProvider),
            repository = get(),
        )
    }

    factory { (scope: CoroutineScope) ->
        val provider = get<suspend () -> String>(CurrentUserIdProvider)
        val myUserId = runBlocking { provider() }
        DuplicatesStore(
            catalogApi = get<CatalogApi>(),
            repository = get<DuplicatesRepository>(),
            increment = get(),
            decrement = get(),
            myUserId = myUserId,
            scope = scope,
        )
    }
}
