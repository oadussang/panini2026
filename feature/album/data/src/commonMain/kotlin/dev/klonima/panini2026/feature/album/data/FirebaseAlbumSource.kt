package dev.klonima.panini2026.feature.album.data

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.database.database
import io.github.aakira.napier.Napier
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

/**
 * Firebase Realtime Database implementation of [AlbumRemoteSource].
 *
 * Path layout (matches the project's RTDB schema):
 * ```
 * /album/{userId}/{stickerId} = true
 * ```
 *
 * The presence of a child means "owned". We do not store a value bigger than
 * a boolean here — the [dev.klonima.panini2026.feature.duplicates.data.FirebaseDuplicatesSource]
 * tracks the count of dupes separately.
 *
 * Read path: subscribe to `valueEvents` on the user's subtree and project the
 * snapshot to the set of child keys.
 *
 * Write path: `setValue(true)` for owned, `removeValue()` for not-owned.
 */
class FirebaseAlbumSource : AlbumRemoteSource {

    private fun userRef(userId: String) =
        Firebase.database.reference("album/$userId")

    override fun observeOwned(userId: String): Flow<Set<String>> =
        userRef(userId).valueEvents
            .map { snapshot ->
                // Project every child key into the owned set. For a path with
                // no children (snapshot.exists == false on RTDB), this yields
                // an empty set — exactly what the UI wants for a fresh user.
                if (!snapshot.exists) {
                    emptySet()
                } else {
                    snapshot.children
                        .mapNotNull { it.key }
                        .toSet()
                }
            }
            .catch { t ->
                Napier.e("FirebaseAlbumSource.observeOwned($userId) failed", t)
                emit(emptySet())
            }

    override suspend fun setOwned(userId: String, stickerId: String, owned: Boolean) {
        val child = userRef(userId).child(stickerId)
        if (owned) {
            child.setValue(true)
        } else {
            child.removeValue()
        }
    }
}
