package dev.klonima.panini2026.app

import dev.klonima.panini2026.feature.album.api.AlbumApi
import dev.klonima.panini2026.feature.auth.api.AuthApi
import dev.klonima.panini2026.feature.auth.presentation.OnboardingStore
import dev.klonima.panini2026.feature.catalog.api.CatalogApi
import dev.klonima.panini2026.feature.catalog.di.CatalogSeedLoader
import dev.klonima.panini2026.feature.friends.api.FriendsApi
import dev.klonima.panini2026.feature.friends.presentation.FriendsStore
import kotlinx.coroutines.CoroutineScope
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.koin.core.qualifier.named
import org.koin.dsl.module
import dev.klonima.panini2026.app.resources.Res

/**
 * Host wiring that bridges feature modules.
 *
 * Two pieces only live here because they cross a boundary individual feature modules
 * cannot satisfy on their own:
 *
 *  1. The bundled catalog byte loader. Compose resources are generated per Gradle
 *     module — `Res` for the seed JSON only exists inside `:composeApp`, so the
 *     binding registered under [CatalogSeedLoader] must live here.
 *
 *  2. The "current user id" provider used by `:feature:album:di` and
 *     `:feature:duplicates:di`. Those modules deliberately avoid importing
 *     `:feature:auth:api` (port-adapter rule), so we adapt `AuthApi.currentUser`
 *     into the `suspend () -> String` shape they expect. The first non-null user is
 *     cached so repeated lookups are cheap and never re-suspend.
 *
 * Onboarding + Friends stores are registered here too because their `:di` modules
 * do not expose factories — the host owns scope lifecycle (`rememberCoroutineScope`
 * for Compose, custom for iOS).
 */
@OptIn(ExperimentalResourceApi::class)
val appModule = module {

    single<suspend () -> ByteArray>(named(CatalogSeedLoader)) {
        suspend { Res.readBytes("files/catalog_seed.json") }
    }

    single<suspend () -> String>(named("panini.currentUserId")) {
        val auth = get<AuthApi>()
        suspend {
            // Album/duplicates Koin factories invoke this from
            // `runBlocking { ... }` on Main. Subscribing to a Flow here would
            // deadlock with Firebase's Main-thread auth callbacks. The sync
            // getter returns from Firebase Auth's local cache, populated as
            // soon as signInAnonymously() resolves. App.kt's gate guarantees
            // we only resolve these factories after auth has completed.
            auth.currentUserIdOrNull()
                ?: error("currentUserIdOrNull called before sign-in completed")
        }
    }

    factory { (scope: CoroutineScope) ->
        OnboardingStore(scope = scope, authApi = get())
    }

    factory { (scope: CoroutineScope) ->
        FriendsStore(
            scope = scope,
            friendsApi = get<FriendsApi>(),
            authApi = get<AuthApi>(),
            albumApi = get<AlbumApi>(),
            catalogApi = get<CatalogApi>(),
        )
    }
}
