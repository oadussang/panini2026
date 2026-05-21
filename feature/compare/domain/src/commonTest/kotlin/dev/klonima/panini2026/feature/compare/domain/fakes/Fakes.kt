package dev.klonima.panini2026.feature.compare.domain.fakes

import dev.klonima.panini2026.feature.album.api.AlbumApi
import dev.klonima.panini2026.feature.catalog.api.CatalogApi
import dev.klonima.panini2026.feature.catalog.api.Category
import dev.klonima.panini2026.feature.catalog.api.Sticker
import dev.klonima.panini2026.feature.duplicates.api.DuplicatesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

internal fun sticker(
    id: String,
    team: String = "ARG",
    number: Int = 1,
    name: String = "Sticker $id",
    category: Category = Category.PLAYER,
) = Sticker(id = id, team = team, number = number, name = name, category = category)

internal class FakeCatalogApi(
    initial: List<Sticker> = emptyList(),
) : CatalogApi {
    val state = MutableStateFlow(initial)
    override val stickers: Flow<List<Sticker>> = state
    override suspend fun refresh() { /* no-op */ }
}

internal class FakeAlbumApi(
    initialByUser: Map<String, Set<String>> = emptyMap(),
) : AlbumApi {
    private val flows = mutableMapOf<String, MutableStateFlow<Set<String>>>()
    init {
        initialByUser.forEach { (uid, owned) -> flows[uid] = MutableStateFlow(owned) }
    }
    fun flowFor(userId: String): MutableStateFlow<Set<String>> =
        flows.getOrPut(userId) { MutableStateFlow(emptySet()) }
    override fun observeOwned(userId: String): Flow<Set<String>> = flowFor(userId)
}

internal class FakeDuplicatesApi(
    initialByUser: Map<String, Map<String, Int>> = emptyMap(),
) : DuplicatesApi {
    private val flows = mutableMapOf<String, MutableStateFlow<Map<String, Int>>>()
    init {
        initialByUser.forEach { (uid, dupes) -> flows[uid] = MutableStateFlow(dupes) }
    }
    fun flowFor(userId: String): MutableStateFlow<Map<String, Int>> =
        flows.getOrPut(userId) { MutableStateFlow(emptyMap()) }
    override fun observeDuplicates(userId: String): Flow<Map<String, Int>> = flowFor(userId)
}
