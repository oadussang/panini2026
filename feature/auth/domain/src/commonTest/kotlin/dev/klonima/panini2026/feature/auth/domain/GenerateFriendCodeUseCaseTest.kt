package dev.klonima.panini2026.feature.auth.domain

import kotlinx.coroutines.test.runTest
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/**
 * Verifies the collision retry logic. We don't care about the exact code value
 * — only that the use case (a) never returns a code whose owner is someone
 * else, (b) retries until success, (c) gives up after `MAX_RETRIES`.
 */
class GenerateFriendCodeUseCaseTest {

    @Test
    fun returnsFirstCodeWhenNoCollision() = runTest {
        val source = FakeCodesSource()
        val useCase = GenerateFriendCodeUseCase(source, random = Random(seed = 42))
        val code = useCase.invoke(userId = "user-1")
        assertEquals(6, code.length)
        assertTrue(code.all { it in GenerateFriendCodeUseCase.ALPHABET })
        assertEquals("user-1", source.lookupCodeOwner(code))
    }

    @Test
    fun retriesOnCollisionUntilSuccess() = runTest {
        // Seed the source so the first 3 attempted codes collide with other users.
        // Because Random(seed=42) is deterministic, precompute the candidates.
        val random = Random(seed = 42)
        val precomputed = List(3) { generateOneFromRandom(random) }
        val source = FakeCodesSource().also { src ->
            precomputed.forEach { src.preClaim(it, owner = "stranger") }
        }
        val useCase = GenerateFriendCodeUseCase(source, random = Random(seed = 42))

        val code = useCase.invoke(userId = "user-1")
        // We expect the use case to skip the 3 pre-claimed codes and land on the 4th.
        assertEquals(4, source.attemptCount)
        assertEquals("user-1", source.lookupCodeOwner(code))
    }

    @Test
    fun givesUpAfterMaxRetries() = runTest {
        // Pre-fill every code the deterministic random will produce, more than MAX_RETRIES times.
        val random = Random(seed = 42)
        val precomputed = List(GenerateFriendCodeUseCase.MAX_RETRIES) { generateOneFromRandom(random) }
        val source = FakeCodesSource().also { src ->
            precomputed.forEach { src.preClaim(it, owner = "stranger") }
        }
        val useCase = GenerateFriendCodeUseCase(source, random = Random(seed = 42))

        assertFailsWith<IllegalStateException> {
            useCase.invoke(userId = "user-1")
        }
        assertEquals(GenerateFriendCodeUseCase.MAX_RETRIES, source.attemptCount)
    }

    @Test
    fun idempotentClaimSucceedsForSameUser() = runTest {
        val source = FakeCodesSource()
        // Pre-claim by the SAME user — the source should treat this as a no-op success.
        val random = Random(seed = 42)
        val firstCandidate = generateOneFromRandom(random)
        source.preClaim(firstCandidate, owner = "user-1")
        val useCase = GenerateFriendCodeUseCase(source, random = Random(seed = 42))

        val code = useCase.invoke(userId = "user-1")
        assertEquals(firstCandidate, code)
    }

    private fun generateOneFromRandom(rng: Random): String = buildString(6) {
        repeat(6) { append(GenerateFriendCodeUseCase.ALPHABET[rng.nextInt(GenerateFriendCodeUseCase.ALPHABET.length)]) }
    }
}

private class FakeCodesSource : CodesSource {
    private val store = mutableMapOf<String, String>()
    var attemptCount = 0
        private set

    fun preClaim(code: String, owner: String) {
        store[code] = owner
    }

    override suspend fun lookupCodeOwner(code: String): String? = store[code]

    override suspend fun claimCodeAtomically(
        code: String,
        userId: String,
        createdAtEpochSec: Long,
    ): Boolean {
        attemptCount++
        val existing = store[code]
        return when {
            existing == null -> {
                store[code] = userId
                true
            }
            existing == userId -> true
            else -> false
        }
    }
}
