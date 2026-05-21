package dev.klonima.panini2026.feature.auth.presentation

import dev.klonima.panini2026.core.mvi.Store
import dev.klonima.panini2026.feature.auth.api.AuthApi
import kotlinx.coroutines.CoroutineScope

/**
 * MVI state for the onboarding screen.
 *
 * `loading` covers both the initial sign-in roundtrip and explicit retries.
 * `code` becomes non-null once sign-in succeeds and the friend code is known.
 */
data class OnboardingState(
    val loading: Boolean = false,
    val code: String? = null,
    val error: String? = null,
)

sealed interface OnboardingIntent {
    /** Fired once on first composition; idempotent if called repeatedly. */
    data object Init : OnboardingIntent
    /** Re-runs the sign-in flow after a failure. */
    data object Retry : OnboardingIntent
    /** User tapped the copy button. */
    data object Copy : OnboardingIntent
}

sealed interface OnboardingEffect {
    /** Tell the UI layer that the code was copied (so it can show a snackbar/toast). */
    data object Copied : OnboardingEffect
}

class OnboardingStore(
    scope: CoroutineScope,
    private val authApi: AuthApi,
) : Store<OnboardingState, OnboardingIntent, OnboardingEffect>(OnboardingState(), scope) {

    override suspend fun handle(intent: OnboardingIntent) {
        when (intent) {
            OnboardingIntent.Init,
            OnboardingIntent.Retry -> {
                // Init is idempotent: skip the work if we already have a code.
                if (intent === OnboardingIntent.Init && state.value.code != null) return
                update { it.copy(loading = true, error = null) }
                try {
                    val user = authApi.ensureSignedIn()
                    update { it.copy(loading = false, code = user.friendCode, error = null) }
                } catch (t: Throwable) {
                    update { it.copy(loading = false, error = t.message ?: t::class.simpleName) }
                }
            }

            OnboardingIntent.Copy -> emit(OnboardingEffect.Copied)
        }
    }
}
