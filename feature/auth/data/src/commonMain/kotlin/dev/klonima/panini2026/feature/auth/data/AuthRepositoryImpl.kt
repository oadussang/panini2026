package dev.klonima.panini2026.feature.auth.data

import dev.klonima.panini2026.core.result.AppResult
import dev.klonima.panini2026.core.result.appResultCatching
import dev.klonima.panini2026.feature.auth.api.AuthUser
import dev.klonima.panini2026.feature.auth.domain.AuthRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Wires [FirebaseAuthSource] + [FirebaseUserProfileSource] into the domain port.
 *
 * Caches the resolved friend code in memory (per process) once read, so the
 * onboarding screen does not refetch on every recomposition.
 */
class AuthRepositoryImpl(
    private val authSource: FirebaseAuthSource,
    private val profileSource: FirebaseUserProfileSource,
) : AuthRepository {

    // Process-local cache. Cleared implicitly on app restart, which is acceptable
    // because the code is also persisted to RTDB and to Firebase's local cache.
    private val codeMutex = Mutex()
    private var cachedCode: Pair<String, String>? = null // userId -> code

    /**
     * Reactive to both auth-state changes AND `/users/{uid}` writes. The
     * earlier single-shot `map { ... resolveFriendCode() }` pattern raced with
     * sign-in: the auth state flipped before `claimCodeAtomically` finished
     * writing the code, so the flow emitted `null` once and never recovered.
     * `flatMapLatest` swaps to a fresh per-user snapshot stream on every auth
     * change, and `observeUserSnapshot` re-emits whenever RTDB updates.
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    override val currentUser: Flow<AuthUser?> =
        authSource.authStateFlow.flatMapLatest { fbUser ->
            if (fbUser == null) {
                flowOf(null)
            } else {
                profileSource.observeUserSnapshot(fbUser.uid).map { snap ->
                    val code = snap?.code ?: return@map null
                    AuthUser(
                        id = fbUser.uid,
                        friendCode = code,
                        displayName = snap.displayName,
                        createdAtEpochSec = (snap.createdAtMs ?: 0L) / 1000L,
                    )
                }
            }
        }

    override suspend fun signInAnonymously(): AppResult<String> = appResultCatching {
        authSource.signInAnonymously().uid
    }

    override suspend fun currentUserId(): String? = authSource.currentUser()?.uid

    override fun currentUserIdOrNull(): String? = authSource.currentUser()?.uid

    override suspend fun readExistingFriendCode(userId: String): AppResult<String?> =
        appResultCatching { resolveFriendCode(userId) }

    override suspend fun readUserProfile(userId: String): AppResult<AuthUser> = appResultCatching {
        val code = resolveFriendCode(userId)
            ?: error("Profile read before code allocation for user $userId")
        val createdAtMs = profileSource.readCreatedAtMillis(userId) ?: 0L
        AuthUser(
            id = userId,
            friendCode = code,
            displayName = profileSource.readDisplayName(userId),
            createdAtEpochSec = createdAtMs / 1000L,
        )
    }

    private suspend fun resolveFriendCode(userId: String): String? = codeMutex.withLock {
        val cached = cachedCode
        if (cached != null && cached.first == userId) return@withLock cached.second
        val fresh = profileSource.readFriendCode(userId)
        if (fresh != null) cachedCode = userId to fresh
        fresh
    }
}
