package dev.klonima.panini2026.app

import dev.klonima.panini2026.core.platform.FirebaseBootstrap
import dev.klonima.panini2026.feature.auth.api.AuthApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.mp.KoinPlatform

/**
 * Single entry point called from Swift inside `iOSApp.init`. Mirrors
 * `PaniniApplication.onCreate` on Android:
 *  1. Firebase init is a no-op here — `FirebaseApp.configure()` runs first on
 *     the Swift side, which reads `GoogleService-Info.plist`. We still call
 *     [FirebaseBootstrap] to keep the contract symmetric.
 *  2. Koin starts with all feature modules.
 *  3. Auth handshake is kicked off eagerly so the `panini.currentUserId`
 *     provider has a cached uid by the time any tab is opened.
 */
fun doInitKoin() {
    FirebaseBootstrap().initialize()
    initAppKoin()

    val auth = KoinPlatform.getKoin().get<AuthApi>()
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    scope.launch { runCatching { auth.ensureSignedIn() } }
}
