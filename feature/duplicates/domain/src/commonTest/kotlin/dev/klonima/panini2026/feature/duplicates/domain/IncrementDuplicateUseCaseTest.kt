package dev.klonima.panini2026.feature.duplicates.domain

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

private class IncrementFakeRepo : DuplicatesRepository {
    val writes = mutableListOf<Pair<String, Int>>()
    private val store = MutableStateFlow<Map<String, Int>>(emptyMap())
    override fun observeDuplicates(userId: String): Flow<Map<String, Int>> = store.asStateFlow()
    override suspend fun setCount(stickerId: String, count: Int) {
        writes += stickerId to count
    }
}

class IncrementDuplicateUseCaseTest {

    @Test
    fun incrementsByOne() = runTest {
        val repo = IncrementFakeRepo()
        val sut = IncrementDuplicateUseCase(repo)

        sut(stickerId = "S1", currentCount = 2)

        assertEquals("S1" to 3, repo.writes.single())
    }

    @Test
    fun fromZeroGoesToOne() = runTest {
        val repo = IncrementFakeRepo()
        val sut = IncrementDuplicateUseCase(repo)

        sut(stickerId = "S1", currentCount = 0)

        assertEquals("S1" to 1, repo.writes.single())
    }

    @Test
    fun negativeCurrentCountIsClampedToZeroBeforeIncrement() = runTest {
        val repo = IncrementFakeRepo()
        val sut = IncrementDuplicateUseCase(repo)

        sut(stickerId = "S1", currentCount = -5)

        assertEquals("S1" to 1, repo.writes.single())
    }
}
