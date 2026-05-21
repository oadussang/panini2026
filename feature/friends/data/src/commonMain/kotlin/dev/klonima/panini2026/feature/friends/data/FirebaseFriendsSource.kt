package dev.klonima.panini2026.feature.friends.data

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.database.ServerValue
import dev.gitlive.firebase.database.database
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/**
 * RTDB wrapper for the friends feature.
 *
 * Owns:
 *   /friends/{userId}/{friendUid} = true
 *   /friendRequests/{toUserId}/{fromUserId} = <timestamp ms>
 *   /codes/{code} = userId (read-only here; writes are owned by auth)
 *   /users/{userId}/code, /users/{userId}/displayName (read-only here)
 *
 * Returns raw `Map<String, Any?>` snapshots / sets of ids; enrichment with
 * `Friend` profiles happens in [FriendsRepositoryImpl] so this class stays a
 * thin SDK wrapper that can be replaced with a fake in tests.
 */
class FirebaseFriendsSource {
    private val db get() = Firebase.database
    private val rootRef get() = db.reference()

    /** Stream of friend uids (keys of `/friends/{userId}`). */
    fun friendIdsFlow(userId: String): Flow<Set<String>> =
        db.reference("friends/$userId").valueEvents.map { snap ->
            if (!snap.exists) emptySet()
            else snap.children.mapNotNull { it.key }.toSet()
        }

    /** Stream of pending-request senders (keys of `/friendRequests/{userId}`). */
    fun incomingRequestSenderIdsFlow(userId: String): Flow<Set<String>> =
        db.reference("friendRequests/$userId").valueEvents.map { snap ->
            if (!snap.exists) emptySet()
            else snap.children.mapNotNull { it.key }.toSet()
        }

    suspend fun lookupUserByCode(code: String): String? {
        val snap = db.reference("codes/$code").valueEvents.first()
        return if (snap.exists) snap.value<String?>() else null
    }

    suspend fun readUserCode(userId: String): String? {
        val snap = db.reference("users/$userId/code").valueEvents.first()
        return if (snap.exists) snap.value<String?>() else null
    }

    suspend fun readUserDisplayName(userId: String): String? {
        val snap = db.reference("users/$userId/displayName").valueEvents.first()
        return if (snap.exists) snap.value<String?>() else null
    }

    suspend fun writeFriendRequest(fromUid: String, toUid: String) {
        // Single-path set — security rules enforce that auth.uid == fromUid (or toUid for
        // cleanup), so we cannot forge a request from someone else.
        db.reference("friendRequests/$toUid/$fromUid").setValue(ServerValue.TIMESTAMP)
    }

    suspend fun acceptFriendRequest(me: String, other: String) {
        // Atomic multi-path write.
        rootRef.updateChildren(
            mapOf(
                "friends/$me/$other" to true,
                "friends/$other/$me" to true,
                "friendRequests/$me/$other" to null,
            )
        )
    }

    suspend fun removeFriend(me: String, other: String) {
        rootRef.updateChildren(
            mapOf(
                "friends/$me/$other" to null,
                "friends/$other/$me" to null,
                // Also wipe my nickname for them — keeps /friendsNicknames in
                // sync with the friend list without a separate cleanup pass.
                "friendsNicknames/$me/$other" to null,
            )
        )
    }

    /**
     * Stream of `/friendsNicknames/{userId}` as a map of friendUid → nickname.
     * Re-emits on every server-side change.
     */
    fun nicknamesFlow(userId: String): Flow<Map<String, String>> =
        db.reference("friendsNicknames/$userId").valueEvents.map { snap ->
            if (!snap.exists) emptyMap()
            else snap.children.mapNotNull { child ->
                val key = child.key ?: return@mapNotNull null
                val value = runCatching { child.value<String?>() }.getOrNull()
                if (value.isNullOrBlank()) null else key to value
            }.toMap()
        }

    /** Writes (or clears via null/blank) `/friendsNicknames/{me}/{friendUid}`. */
    suspend fun writeNickname(me: String, friendUid: String, nickname: String?) {
        val clean = nickname?.trim()
        if (clean.isNullOrBlank()) {
            rootRef.updateChildren(mapOf("friendsNicknames/$me/$friendUid" to null))
        } else {
            db.reference("friendsNicknames/$me/$friendUid").setValue(clean)
        }
    }
}
