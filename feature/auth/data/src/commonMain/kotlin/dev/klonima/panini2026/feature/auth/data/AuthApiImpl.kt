package dev.klonima.panini2026.feature.auth.data

import dev.klonima.panini2026.core.result.AppResult
import dev.klonima.panini2026.feature.auth.api.AuthApi
import dev.klonima.panini2026.feature.auth.api.AuthUser
import dev.klonima.panini2026.feature.auth.domain.EnsureSignedInUseCase
import kotlinx.coroutines.flow.Flow

/**
 * Production [AuthApi] binding. Delegates the suspending call to
 * [EnsureSignedInUseCase] so the public surface stays plain (no `AppResult`),
 * while internal call sites still benefit from the structured error handling.
 *
 * On failure of [ensureSignedIn] we throw — callers at the screen layer (the
 * `OnboardingStore`) wrap the call in their own try/catch and map to UI state.
 */
class AuthApiImpl(
    private val repository: dev.klonima.panini2026.feature.auth.domain.AuthRepository,
    private val ensureSignedIn: EnsureSignedInUseCase,
) : AuthApi {

    override val currentUser: Flow<AuthUser?> = repository.currentUser

    override suspend fun ensureSignedIn(): AuthUser = when (val r = ensureSignedIn.invoke()) {
        is AppResult.Success -> r.value
        is AppResult.Failure -> throw r.error
    }

    override fun currentUserIdOrNull(): String? = repository.currentUserIdOrNull()
}
