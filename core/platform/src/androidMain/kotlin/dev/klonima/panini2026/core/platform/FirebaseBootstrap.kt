// Android Firebase initialization.
//
// Requires `google-services.json` at `composeApp/google-services.json` AND the
// `com.google.gms.google-services` Gradle plugin applied to `:composeApp` for
// `FirebaseApp.initializeApp(context)` to find the default options. Until the
// plugin is wired (Phase 2 / Firebase project provisioning), `initialize()` falls
// back to a no-op rather than crashing — this lets us run the app in development
// without Firebase configured.
package dev.klonima.panini2026.core.platform

import android.content.Context
import com.google.firebase.FirebaseApp
import io.github.aakira.napier.Napier
import java.util.UUID

actual class FirebaseBootstrap(
    private val context: Context,
) {
    actual fun initialize() {
        try {
            if (FirebaseApp.getApps(context).isNotEmpty()) {
                // Already initialized (e.g. by the google-services plugin auto-init
                // ContentProvider).
                return
            }
            FirebaseApp.initializeApp(context)
        } catch (t: Throwable) {
            // No google-services.json on disk yet — degrade gracefully. Catalog
            // remote source will detect this and emit empty list.
            Napier.w("FirebaseBootstrap.android: initializeApp failed (likely missing google-services.json); continuing without Firebase.", t)
        }
    }
}

actual fun generateId(): String = UUID.randomUUID().toString()
