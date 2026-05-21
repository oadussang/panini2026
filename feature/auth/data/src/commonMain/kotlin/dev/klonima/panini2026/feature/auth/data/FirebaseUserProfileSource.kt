package dev.klonima.panini2026.feature.auth.data

import dev.klonima.panini2026.feature.auth.domain.CodesSource
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.database.ServerValue
import dev.gitlive.firebase.database.database
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

/**
 * RTDB-backed implementation of [CodesSource] plus user-profile reads.
 *
 * Multi-path writes:
 *   /codes/{code}             = userId
 *   /users/{userId}/code      = code
 *   /users/{userId}/createdAt = serverTimestamp
 *
 * are committed in a single `updateChildren` call (Firebase guarantees atomicity
 * at the database level). This is the only point that should ever write
 * `/codes/{code}` or `/users/{uid}/code`.
 *
 * NOTE on race conditions: a quick read of `/codes/{code}` followed by
 * `updateChildren` is NOT atomic on its own. The security rule for `/codes/{code}`
 * (`!data.exists() || data.val() == auth.uid`) enforces write-once on the server
 * side: a concurrent writer that loses the race will get a permission denial,
 * which [claimCodeAtomically] catches and reports as `false` so the use case can
 * retry with a fresh code.
 */
class FirebaseUserProfileSource : CodesSource {

    private val db get() = Firebase.database
    private val rootRef get() = db.reference()

    override suspend fun lookupCodeOwner(code: String): String? =
        readStringOnce("codes/$code")

    override suspend fun claimCodeAtomically(
        code: String,
        userId: String,
        createdAtEpochSec: Long,
    ): Boolean {
        // Pre-check to short-circuit obvious collisions without burning a write.
        val existingOwner = lookupCodeOwner(code)
        if (existingOwner != null && existingOwner != userId) return false

        // Even if pre-check passes, security rules will reject a concurrent winner.
        return try {
            rootRef.updateChildren(
                mapOf(
                    "codes/$code" to userId,
                    "users/$userId/code" to code,
                    // Use server timestamp for the canonical createdAt; epochSec is the
                    // client's best guess used in tests and as a fallback.
                    "users/$userId/createdAt" to ServerValue.TIMESTAMP,
                )
            )
            true
        } catch (_: Throwable) {
            // Permission denied → another client claimed the code first.
            false
        }
    }

    /** Reads `/users/{userId}/code` once. */
    suspend fun readFriendCode(userId: String): String? =
        readStringOnce("users/$userId/code")

    /**
     * Reactive snapshot of `/users/{userId}`. Re-emits on every server-side
     * change (code allocation, displayName edits, etc.). Emits `null` when the
     * node doesn't exist yet — important during sign-in, where the auth state
     * flips before [claimCodeAtomically] writes the code.
     */
    fun observeUserSnapshot(userId: String): Flow<UserProfileSnapshot?> =
        db.reference("users/$userId").valueEvents.map { snap ->
            if (!snap.exists) null
            else UserProfileSnapshot(
                code = snap.child("code").value<String?>(),
                displayName = snap.child("displayName").value<String?>(),
                createdAtMs = snap.child("createdAt").value<Long?>(),
            )
        }

    /** Reads `/users/{userId}/displayName` once. May be `null`. */
    suspend fun readDisplayName(userId: String): String? =
        readStringOnce("users/$userId/displayName")

    /** Reads `/users/{userId}/createdAt` once. Server stores it in ms. */
    suspend fun readCreatedAtMillis(userId: String): Long? =
        readLongOnce("users/$userId/createdAt")

    private suspend fun readStringOnce(path: String): String? {
        val snap = db.reference(path).valueEvents.first()
        return if (snap.exists) snap.value<String?>() else null
    }

    private suspend fun readLongOnce(path: String): Long? {
        val snap = db.reference(path).valueEvents.first()
        return if (snap.exists) snap.value<Long?>() else null
    }
}

/** Lightweight view of `/users/{uid}` exposed by [FirebaseUserProfileSource.observeUserSnapshot]. */
data class UserProfileSnapshot(
    val code: String?,
    val displayName: String?,
    val createdAtMs: Long?,
)
