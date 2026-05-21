package dev.klonima.panini2026.app

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.klonima.panini2026.core.designsystem.PaniniTheme
import dev.klonima.panini2026.feature.auth.api.AuthApi
import dev.klonima.panini2026.feature.auth.presentation.OnboardingScreen
import dev.klonima.panini2026.feature.auth.presentation.OnboardingStore
import kotlinx.coroutines.launch
import org.koin.compose.getKoin
import org.koin.core.parameter.parametersOf

/**
 * Root composable shared between Android (`MainActivity`) and iOS
 * (`MainViewController`).
 *
 * The app has a single gate: until `AuthApi.currentUser` emits a non-null value
 * we show [OnboardingScreen], which kicks off `ensureSignedIn()` and renders the
 * generated friend code. As soon as the anonymous sign-in completes the gate
 * lifts and [AppNavHost] takes over with its four-tab bottom bar.
 *
 * Gating here matters: the album/duplicates Koin factories block on the
 * `panini.currentUserId` provider via `runBlocking { provider() }` when they
 * first resolve. Resolving them before auth is ready would suspend Main; by
 * the time AppNavHost is composed the provider returns the cached uid
 * synchronously.
 */
@Composable
fun App() {
    PaniniTheme {
        val koin = getKoin()
        val authApi = remember { koin.get<AuthApi>() }
        val user by authApi.currentUser.collectAsState(initial = null)

        if (user == null) {
            OnboardingGate(authApi = authApi)
        } else {
            AppNavHost()
        }
    }
}

/**
 * Shows the onboarding screen and eagerly kicks off `ensureSignedIn` so the
 * gating in [App] flips as soon as Firebase replies.
 */
@Composable
private fun OnboardingGate(authApi: AuthApi) {
    val scope = rememberCoroutineScope()
    val koin = getKoin()
    val store = remember(scope) { koin.get<OnboardingStore> { parametersOf(scope) } }

    LaunchedEffect(Unit) {
        scope.launch {
            runCatching { authApi.ensureSignedIn() }
        }
    }

    OnboardingScreen(store)
}

@Composable
internal fun LoadingPlaceholder(label: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            CircularProgressIndicator()
            Spacer(Modifier.height(16.dp))
            Text(text = label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(16.dp))
        }
    }
}
