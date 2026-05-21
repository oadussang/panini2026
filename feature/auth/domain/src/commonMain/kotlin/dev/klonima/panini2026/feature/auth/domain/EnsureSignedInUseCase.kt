package dev.klonima.panini2026.feature.auth.domain

import dev.klonima.panini2026.core.result.AppResult
import dev.klonima.panini2026.core.result.flatMap
import dev.klonima.panini2026.feature.auth.api.AuthUser

/**
 * Idempotent app-start ritual:
 *  1. If we already have an anonymous user with a friend code, return that profile.
 *  2. Otherwise: sign in anonymously, generate a unique code, then return the
 *     newly-persisted profile.
 *
 * Wraps all failures in [AppResult.Failure] — callers (the OnboardingStore) render
 * the error rather than crashing.
 */
class EnsureSignedInUseCase(
    private val repository: AuthRepository,
    private val generateFriendCode: GenerateFriendCodeUseCase,
) {
    suspend operator fun invoke(): AppResult<AuthUser> {
        val existingId = repository.currentUserId()
        val signedInId: AppResult<String> = if (existingId != null) {
            AppResult.Success(existingId)
        } else {
            repository.signInAnonymously()
        }

        return signedInId.flatMap { userId ->
            val existingCodeResult = repository.readExistingFriendCode(userId)
            when (existingCodeResult) {
                is AppResult.Failure -> existingCodeResult
                is AppResult.Success -> {
                    if (existingCodeResult.value == null) {
                        // Code allocation is the only domain action that can fail with
                        // IllegalStateException after exhausting retries — surface that
                        // as an AppResult.Failure rather than propagating.
                        try {
                            generateFriendCode(userId)
                        } catch (t: Throwable) {
                            return@flatMap AppResult.Failure(t)
                        }
                    }
                    repository.readUserProfile(userId)
                }
            }
        }
    }
}
