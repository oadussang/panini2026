package dev.klonima.panini2026.feature.auth.domain

import kotlinx.datetime.Clock
import kotlin.random.Random

/**
 * Generates a globally-unique 6-character uppercase alphanumeric friend code.
 *
 * Excludes the confusable characters `0`, `O`, `1`, `I`, `L` so codes can be read
 * aloud or hand-transcribed without ambiguity. The remaining alphabet is 31 chars,
 * giving ~887M possible codes — collision probability is microscopic, but we still
 * verify against `/codes/{code}` and retry on collision (max 10 attempts) to be safe.
 *
 * Writes are committed atomically by [CodesSource.claimCodeAtomically] using
 * Firebase's multi-path `updateChildren` API to ensure `/codes/{code}` and
 * `/users/{userId}` always stay consistent.
 */
class GenerateFriendCodeUseCase(
    private val codesSource: CodesSource,
    private val random: Random = Random.Default,
    private val clock: Clock = Clock.System,
) {
    /**
     * @throws IllegalStateException if all [MAX_RETRIES] generated codes collide.
     *         In practice this should never happen at any reasonable user count.
     */
    suspend operator fun invoke(userId: String): String {
        repeat(MAX_RETRIES) {
            val candidate = generateCandidate()
            val createdAt = clock.now().epochSeconds
            val claimed = codesSource.claimCodeAtomically(candidate, userId, createdAt)
            if (claimed) return candidate
        }
        error("Could not allocate a unique friend code after $MAX_RETRIES attempts")
    }

    private fun generateCandidate(): String = buildString(CODE_LENGTH) {
        repeat(CODE_LENGTH) {
            append(ALPHABET[random.nextInt(ALPHABET.length)])
        }
    }

    companion object {
        const val CODE_LENGTH = 6
        const val MAX_RETRIES = 10

        /** Uppercase alphanumeric minus 0/O/1/I/L. 31 characters. */
        const val ALPHABET = "ABCDEFGHJKMNPQRSTUVWXYZ23456789"
    }
}
