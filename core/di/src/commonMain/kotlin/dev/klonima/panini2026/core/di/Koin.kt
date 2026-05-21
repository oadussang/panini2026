package dev.klonima.panini2026.core.di

import org.koin.core.context.startKoin
import org.koin.dsl.KoinAppDeclaration
import org.koin.dsl.module

/**
 * Empty placeholder for the core Koin module. Cross-cutting bindings
 * (dispatchers, loggers, app-wide config) land here in later phases.
 */
val coreModule = module {
    // intentionally empty in Phase 0
}

/**
 * Single entry point invoked from each platform's bootstrap code:
 *   - Android: in `Application.onCreate` (or `MainActivity` if no Application class yet).
 *   - iOS: from Swift's `iOSApp.init`.
 *
 * Pass [appDeclaration] for platform-specific extras (e.g. `androidContext(...)`).
 */
fun initKoin(appDeclaration: KoinAppDeclaration = {}) = startKoin {
    appDeclaration()
    modules(coreModule)
}
