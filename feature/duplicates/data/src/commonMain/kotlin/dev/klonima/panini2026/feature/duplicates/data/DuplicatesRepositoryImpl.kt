package dev.klonima.panini2026.feature.duplicates.data

import dev.klonima.panini2026.feature.duplicates.api.DuplicatesApi
import dev.klonima.panini2026.feature.duplicates.domain.DuplicatesRepository
import kotlinx.coroutines.flow.Flow

/**
 * Single concrete implementation satisfying both [DuplicatesApi] (external)
 * and [DuplicatesRepository] (internal).
 *
 * Koin binds one instance under both interfaces so writes (via the repository)
 * and external reads (via the api) share state through the same backing
 * [DuplicatesRemoteSource].
 *
 * @param myUserId the currently authenticated user. Writes always target this
 *   user's subtree — never another's path. Wired in Koin from
 *   `AuthApi.ensureSignedIn().id` so the value is captured after sign-in.
 */
class DuplicatesRepositoryImpl(
    private val remote: DuplicatesRemoteSource,
    private val myUserId: String,
) : DuplicatesRepository, DuplicatesApi {

    override fun observeDuplicates(userId: String): Flow<Map<String, Int>> =
        remote.observeDuplicates(userId)

    override suspend fun setCount(stickerId: String, count: Int) {
        remote.setCount(myUserId, stickerId, count)
    }
}
