package dev.klonima.panini2026.feature.duplicates.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

private class DecrementFakeRepo : DuplicatesRepository {
    val writes = mutableListOf<Pair<String, Int>>()
    private val store = MutableStateFlow<Map<String, Int>>(emptyMap())
    override fun observeDuplicates(userId: String): Flow<Map<String, Int>> = store.asStateFlow()
    override suspend fun setCount(stickerId: String, count: Int) {
        writes += stickerId to count
    }
}

class DecrementDuplicateUseCaseTest {

    @Test
    fun decrementsByOne() = runTest {
        val repo = DecrementFakeRepo()
        val sut = DecrementDuplicateUseCase(repo)

        sut(stickerId = "S1", currentCount = 3)

        assertEquals("S1" to 2, repo.writes.single())
    }

    @Test
    fun decrementingFromOneWritesZeroSoRepoCanDelete() = runTest {
        val repo = DecrementFakeRepo()
        val sut = DecrementDuplicateUseCase(repo)

        sut(stickerId = "S1", currentCount = 1)

        // Writing 0 lets the repository (and underlying source) treat this as
        // a delete instead of storing a literal 0.
        assertEquals("S1" to 0, repo.writes.single())
    }

    @Test
    fun decrementingFromZeroIsClampedToZero() = runTest {
        val repo = DecrementFakeRepo()
        val sut = DecrementDuplicateUseCase(repo)

        sut(stickerId = "S1", currentCount = 0)

        // Idempotent: still writes 0 (or "delete") rather than going negative.
        assertEquals("S1" to 0, repo.writes.single())
    }
}
