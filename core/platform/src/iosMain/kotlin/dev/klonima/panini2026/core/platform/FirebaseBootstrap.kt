// iOS Firebase initialization.
//
// Contract: the iOS-native Firebase SDK reads `GoogleService-Info.plist` from the
// app bundle when `FIRApp.configure()` is called. That call is performed from
// Swift code (in `iosApp/iosApp/iOSApp.swift`, Phase 5) BEFORE the Compose entry
// point is mounted — Compose / Kotlin never touches `FIRApp`.
//
// Therefore, the Kotlin actual is a no-op: it exists so the expect signature is
// satisfied uniformly, but the real init has already happened by the time this
// runs. If Swift didn't configure Firebase, the GitLive `Firebase.database`
// accessor throws, and `RemoteCatalogSource` catches it and degrades to empty —
// no crash.
package dev.klonima.panini2026.core.platform

import platform.Foundation.NSUUID

actual class FirebaseBootstrap {
    actual fun initialize() {
        // Intentionally empty. See file header.
    }
}

actual fun generateId(): String = NSUUID().UUIDString()
