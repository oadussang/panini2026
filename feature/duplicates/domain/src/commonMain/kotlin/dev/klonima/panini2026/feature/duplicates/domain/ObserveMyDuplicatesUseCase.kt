package dev.klonima.panini2026.feature.duplicates.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow

/**
 * Observe my own duplicate counts.
 *
 * Takes a [currentUserId] provider rather than a direct `AuthApi` dependency.
 * Domain modules should not cross-import between features — the DI module
 * bridges this to `AuthApi.ensureSignedIn().id` at wiring time. Tests pass a
 * lambda returning a constant id.
 *
 * The returned flow emits an initial snapshot once auth resolves and updates
 * thereafter; it never throws on transient network problems (the underlying
 * source maps failures to an empty map).
 */
class ObserveMyDuplicatesUseCase(
    private val currentUserId: suspend () -> String,
    private val repository: DuplicatesRepository,
) {
    operator fun invoke(): Flow<Map<String, Int>> = flow {
        val uid = currentUserId()
        emitAll(repository.observeDuplicates(uid))
    }
}
