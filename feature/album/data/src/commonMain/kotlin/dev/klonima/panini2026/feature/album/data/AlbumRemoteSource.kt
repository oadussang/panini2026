package dev.klonima.panini2026.feature.album.data

import kotlinx.coroutines.flow.Flow

/**
 * Thin abstraction over the remote backing store for an album.
 *
 * Why an interface and not just the concrete [FirebaseAlbumSource]?
 *  1. Lets us swap a fake in `commonTest` without touching the GitLive SDK
 *     (which only initializes on a real device with `google-services.json`).
 *  2. Keeps the repository implementation platform-neutral — every method here
 *     is suspend or `Flow`, so it composes with the rest of the stack.
 *
 * Production wiring lives in `AlbumDataModule` (Koin), which binds this
 * interface to [FirebaseAlbumSource].
 */
interface AlbumRemoteSource {
    /**
     * Reactive stream of owned sticker ids for [userId]. Implementations
     * convert backend events (RTDB child events on `/album/{userId}`) into a
     * full snapshot per emission.
     */
    fun observeOwned(userId: String): Flow<Set<String>>

    /**
     * Persist `setValue(true)` when [owned] is true, `removeValue()` otherwise.
     * Writes always target the current user's subtree.
     */
    suspend fun setOwned(userId: String, stickerId: String, owned: Boolean)
}
