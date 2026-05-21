package dev.klonima.panini2026.feature.friends.di

import dev.klonima.panini2026.feature.auth.api.AuthApi
import dev.klonima.panini2026.feature.friends.api.FriendsApi
import dev.klonima.panini2026.feature.friends.data.FirebaseFriendsSource
import dev.klonima.panini2026.feature.friends.data.FriendsApiImpl
import dev.klonima.panini2026.feature.friends.data.FriendsRepositoryImpl
import dev.klonima.panini2026.feature.friends.domain.AcceptFriendRequestUseCase
import dev.klonima.panini2026.feature.friends.domain.CurrentUserIdProvider
import dev.klonima.panini2026.feature.friends.domain.FriendsRepository
import dev.klonima.panini2026.feature.friends.domain.RemoveFriendUseCase
import dev.klonima.panini2026.feature.friends.domain.SendFriendRequestByCodeUseCase
import kotlinx.coroutines.flow.firstOrNull
import org.koin.dsl.module

/**
 * Koin module for the friends feature. Depends on `authModule` being loaded
 * first so `AuthApi` is available.
 *
 * [CurrentUserIdProvider] adapts the auth flow into a one-shot suspend call:
 * use cases need "who am I" once at action time, not as a stream.
 */
val friendsModule = module {
    single { FirebaseFriendsSource() }

    single<CurrentUserIdProvider> {
        val auth = get<AuthApi>()
        CurrentUserIdProvider {
            val user = auth.currentUser.firstOrNull()
                ?: error("No user signed in")
            user.id
        }
    }

    single<FriendsRepository> { FriendsRepositoryImpl(get(), get()) }

    factory { SendFriendRequestByCodeUseCase(get(), get()) }
    factory { AcceptFriendRequestUseCase(get(), get()) }
    factory { RemoveFriendUseCase(get(), get()) }

    // 5 args: repository, AuthApi, sendRequest, acceptRequest, removeUseCase.
    single<FriendsApi> { FriendsApiImpl(get(), get(), get(), get(), get()) }
}
