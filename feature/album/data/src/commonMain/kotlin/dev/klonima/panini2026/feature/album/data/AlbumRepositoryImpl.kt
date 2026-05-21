package dev.klonima.panini2026.feature.album.data

import dev.klonima.panini2026.feature.album.api.AlbumApi
import dev.klonima.panini2026.feature.album.domain.AlbumRepository
import kotlinx.coroutines.flow.Flow

/**
 * Single concrete implementation satisfying both the external [AlbumApi] port
 * (consumed by other features through `:feature:album:api`) and the internal
 * [AlbumRepository] (consumed by the album's own domain / presentation).
 *
 * The two interfaces are intentionally near-duplicates: one is the external
 * read-only adapter, the other is the internal full read/write surface. Same
 * class, two faces — Koin registers one instance under both bindings.
 *
 * @param myUserId the currently authenticated user. Writes always target this
 *   user — never another's path. Wired in Koin from
 *   `AuthApi.ensureSignedIn().id` so the value is captured after sign-in.
 */
class AlbumRepositoryImpl(
    private val remote: AlbumRemoteSource,
    private val myUserId: String,
) : AlbumRepository, AlbumApi {

    override fun observeOwned(userId: String): Flow<Set<String>> =
        remote.observeOwned(userId)

    override suspend fun setOwned(stickerId: String, owned: Boolean) {
        remote.setOwned(myUserId, stickerId, owned)
    }
}
