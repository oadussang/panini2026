package dev.klonima.panini2026.feature.album.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow

/**
 * Observe my own album: the set of sticker ids the currently authenticated
 * user owns.
 *
 * Takes a [currentUserId] provider rather than a direct `AuthApi` dependency.
 * Two reasons:
 *  1. **Clean architecture**: the domain module stays free of cross-feature
 *     imports. The DI module bridges to `AuthApi` at wiring time.
 *  2. **Testability**: in unit tests we pass `suspend { "uid-1" }` instead of
 *     constructing a fake AuthApi.
 *
 * On collection, the provider is called once to resolve the uid (anonymous
 * Auth caches the user after the first launch, so subsequent calls return
 * instantly). The flow then delegates to [AlbumRepository.observeOwned].
 *
 * If sign-in is not yet complete on subscription, the underlying suspend
 * call awaits it; the flow only starts emitting once a uid is known.
 */
class ObserveMyAlbumUseCase(
    private val currentUserId: suspend () -> String,
    private val repository: AlbumRepository,
) {
    operator fun invoke(): Flow<Set<String>> = flow {
        val uid = currentUserId()
        emitAll(repository.observeOwned(uid))
    }
}
