package dev.klonima.panini2026.feature.duplicates.data

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.database.database
import io.github.aakira.napier.Napier
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

/**
 * Firebase Realtime Database implementation of [DuplicatesRemoteSource].
 *
 * Path layout (matches the project's RTDB schema):
 * ```
 * /duplicates/{userId}/{stickerId} = <int count, always >= 1>
 * ```
 *
 * Read path: subscribe to `valueEvents` on the user's subtree and project the
 * snapshot into a `Map<String, Int>`. Children with non-positive values are
 * filtered out defensively (should never happen — writers delete instead).
 *
 * Write path:
 *  - `count > 0`: set the child to the integer value.
 *  - `count <= 0`: delete via `updateChildren(mapOf(stickerId to null))`.
 *
 * Multi-path delete via `updateChildren` is preferred over `child(...).removeValue()`
 * because it atomically composes with future batch operations (e.g. clearing
 * a whole team in one RTDB round-trip when that affordance lands).
 */
class FirebaseDuplicatesSource : DuplicatesRemoteSource {

    private fun userRef(userId: String) =
        Firebase.database.reference("duplicates/$userId")

    override fun observeDuplicates(userId: String): Flow<Map<String, Int>> =
        userRef(userId).valueEvents
            .map { snapshot ->
                if (!snapshot.exists) {
                    emptyMap()
                } else {
                    snapshot.children
                        .mapNotNull { child ->
                            val key = child.key ?: return@mapNotNull null
                            // Try Int first; fall back to Long (RTDB sometimes
                            // promotes small integers) and coerce down. Any
                            // other shape is treated as "no entry".
                            val count = runCatching { child.value<Int>() }.getOrNull()
                                ?: runCatching { child.value<Long>().toInt() }.getOrNull()
                            if (count != null && count > 0) key to count else null
                        }
                        .toMap()
                }
            }
            .catch { t ->
                Napier.e("FirebaseDuplicatesSource.observeDuplicates($userId) failed", t)
                emit(emptyMap())
            }

    override suspend fun setCount(userId: String, stickerId: String, count: Int) {
        if (count > 0) {
            userRef(userId).child(stickerId).setValue(count)
        } else {
            // null value in updateChildren deletes the path atomically.
            userRef(userId).updateChildren(mapOf(stickerId to null))
        }
    }
}
