package dev.klonima.panini2026.feature.duplicates.domain

/**
 * Add one to the duplicate count for a sticker.
 *
 * Takes the current count from the caller (the UI already knows it from the
 * rendered state) so the use case stays deterministic — no read-modify-write
 * race against the remote source.
 *
 * If `currentCount` is negative, it is clamped to 0 before incrementing.
 */
class IncrementDuplicateUseCase(
    private val repository: DuplicatesRepository,
) {
    suspend operator fun invoke(stickerId: String, currentCount: Int) {
        val base = currentCount.coerceAtLeast(0)
        repository.setCount(stickerId, base + 1)
    }
}
