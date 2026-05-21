package dev.klonima.panini2026.feature.album.di

import dev.klonima.panini2026.feature.album.api.AlbumApi
import dev.klonima.panini2026.feature.album.data.AlbumRemoteSource
import dev.klonima.panini2026.feature.album.data.AlbumRepositoryImpl
import dev.klonima.panini2026.feature.album.data.FirebaseAlbumSource
import dev.klonima.panini2026.feature.album.domain.AlbumRepository
import dev.klonima.panini2026.feature.album.domain.ObserveMyAlbumUseCase
import dev.klonima.panini2026.feature.album.domain.ToggleStickerOwnedUseCase
import dev.klonima.panini2026.feature.album.presentation.AlbumStore
import dev.klonima.panini2026.feature.catalog.api.CatalogApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.runBlocking
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.binds
import org.koin.dsl.module

/**
 * Qualifier used by both `albumModule` and `duplicatesModule` to look up a
 * `suspend () -> String` provider that returns the currently authenticated
 * user id. The composeApp (Phase 5 wiring) binds this once to
 * `{ authApi.ensureSignedIn().id }` — neither feature module imports
 * `:feature:auth:api` directly, keeping the adapter boundary clean.
 */
val CurrentUserIdProvider = named("panini.currentUserId")

/**
 * Koin module for the album feature.
 *
 * Bindings:
 *  - [AlbumRemoteSource] -> [FirebaseAlbumSource] (single).
 *  - [AlbumRepository] and [AlbumApi] both resolve to the same
 *    [AlbumRepositoryImpl] instance — Koin's `binds(...)` registers a single
 *    object behind multiple interfaces.
 *  - Use cases are factory-scoped: cheap, stateless, one per call site.
 *  - [AlbumStore] is a factory — the caller provides the [CoroutineScope]
 *    (typically `viewModelScope` on Android, a custom scope on iOS).
 *
 * External wiring contract: the composeApp must register a
 * `suspend () -> String` under [CurrentUserIdProvider] before either feature
 * module's bindings are resolved. The block is awaited inside `runBlocking`
 * on first repository creation; in production the auth handshake caches its
 * result, so the call returns instantly after the first launch.
 */
fun albumModule(): Module = module {

    single<AlbumRemoteSource> { FirebaseAlbumSource() }

    single {
        val provider = get<suspend () -> String>(CurrentUserIdProvider)
        val myUserId = runBlocking { provider() }
        AlbumRepositoryImpl(
            remote = get(),
            myUserId = myUserId,
        )
    } binds arrayOf(AlbumRepository::class, AlbumApi::class)

    factory { ToggleStickerOwnedUseCase(repository = get()) }
    factory {
        ObserveMyAlbumUseCase(
            currentUserId = get(CurrentUserIdProvider),
            repository = get(),
        )
    }

    factory { (scope: CoroutineScope) ->
        val provider = get<suspend () -> String>(CurrentUserIdProvider)
        val myUserId = runBlocking { provider() }
        AlbumStore(
            catalogApi = get<CatalogApi>(),
            repository = get<AlbumRepository>(),
            toggleOwned = get(),
            myUserId = myUserId,
            scope = scope,
        )
    }
}
