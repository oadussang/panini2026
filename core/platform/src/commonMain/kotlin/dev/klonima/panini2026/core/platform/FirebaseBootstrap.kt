package dev.klonima.panini2026.core.platform

/**
 * Platform-specific Firebase initialization handle.
 *
 * On Android the underlying `FirebaseApp.initializeApp(context)` requires a `Context`,
 * so the `actual class` takes it as a constructor parameter. iOS reads
 * `GoogleService-Info.plist` automatically — the actual is parameter-less.
 *
 * Phase 0 body is intentionally empty: Phase 1 wires the real SDKs.
 */
expect class FirebaseBootstrap {
    fun initialize()
}

/**
 * Platform-neutral UUID generator. Used for client-side IDs (e.g. friend request rows
 * before the server assigns canonical keys, local-only entities, log correlation).
 */
expect fun generateId(): String
