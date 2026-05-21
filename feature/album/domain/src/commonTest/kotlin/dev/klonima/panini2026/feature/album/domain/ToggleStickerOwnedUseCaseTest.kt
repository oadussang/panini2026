package dev.klonima.panini2026.feature.album.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private class FakeAlbumRepository : AlbumRepository {
    val writes = mutableListOf<Pair<String, Boolean>>()
    private val owned = MutableStateFlow<Set<String>>(emptySet())
    override fun observeOwned(userId: String): Flow<Set<String>> = owned.asStateFlow()
    override suspend fun setOwned(stickerId: String, owned: Boolean) {
        writes += stickerId to owned
    }
}

class ToggleStickerOwnedUseCaseTest {

    @Test
    fun togglingFromOwnedFlipsToFalse() = runTest {
        val repo = FakeAlbumRepository()
        val sut = ToggleStickerOwnedUseCase(repo)

        sut(stickerId = "FWC_ARG_01", currentlyOwned = true)

        assertEquals(1, repo.writes.size)
        assertEquals("FWC_ARG_01" to false, repo.writes.single())
    }

    @Test
    fun togglingFromUnownedFlipsToTrue() = runTest {
        val repo = FakeAlbumRepository()
        val sut = ToggleStickerOwnedUseCase(repo)

        sut(stickerId = "FWC_BRA_02", currentlyOwned = false)

        assertTrue(repo.writes.single() == ("FWC_BRA_02" to true))
    }
}
