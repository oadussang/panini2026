package dev.klonima.panini2026.app

import dev.klonima.panini2026.core.di.initKoin
import dev.klonima.panini2026.feature.album.di.albumModule
import dev.klonima.panini2026.feature.auth.di.authModule
import dev.klonima.panini2026.feature.catalog.di.catalogModule
import dev.klonima.panini2026.feature.compare.di.compareModule
import dev.klonima.panini2026.feature.duplicates.di.duplicatesModule
import dev.klonima.panini2026.feature.friends.di.friendsModule
import org.koin.dsl.KoinAppDeclaration

/**
 * Single Koin bootstrap shared by Android (`PaniniApplication.onCreate`) and
 * iOS (`IosKoin.doInitKoin`, called from `iOSApp.init`).
 *
 * Order matters in two places:
 *  - [appModule] supplies the `panini.currentUserId` provider that
 *    `albumModule` / `duplicatesModule` consume in their `single { ... }` blocks.
 *  - [authModule] must be loaded before `friendsModule`, which depends on
 *    `AuthApi`.
 *
 * Platform extras (`androidContext`, logger) are passed through [extra].
 */
fun initAppKoin(extra: KoinAppDeclaration = {}) {
    initKoin {
        extra()
        modules(
            appModule,
            catalogModule,
            authModule,
            friendsModule,
            albumModule(),
            duplicatesModule(),
            compareModule,
        )
    }
}
