package dev.klonima.panini2026.feature.auth.di

import dev.klonima.panini2026.feature.auth.api.AuthApi
import dev.klonima.panini2026.feature.auth.data.AuthApiImpl
import dev.klonima.panini2026.feature.auth.data.AuthRepositoryImpl
import dev.klonima.panini2026.feature.auth.data.FirebaseAuthSource
import dev.klonima.panini2026.feature.auth.data.FirebaseUserProfileSource
import dev.klonima.panini2026.feature.auth.domain.AuthRepository
import dev.klonima.panini2026.feature.auth.domain.CodesSource
import dev.klonima.panini2026.feature.auth.domain.EnsureSignedInUseCase
import dev.klonima.panini2026.feature.auth.domain.GenerateFriendCodeUseCase
import org.koin.dsl.module

/**
 * Koin module for the auth feature. `composeApp` loads this in `initKoin()`.
 *
 * Bindings are top-down (sources → repository → use cases → api adapter), and
 * the only externally-visible type is [AuthApi]. Concrete classes are exposed
 * only when a downstream feature must read them directly (currently none).
 */
val authModule = module {
    single { FirebaseAuthSource() }
    single { FirebaseUserProfileSource() }
    // FirebaseUserProfileSource doubles as the CodesSource port implementation.
    single<CodesSource> { get<FirebaseUserProfileSource>() }

    single<AuthRepository> { AuthRepositoryImpl(get(), get()) }

    factory { GenerateFriendCodeUseCase(get()) }
    factory { EnsureSignedInUseCase(get(), get()) }

    single<AuthApi> { AuthApiImpl(get(), get()) }
}
