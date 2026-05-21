package dev.klonima.panini2026.feature.duplicates.domain

/**
 * Subtract one from the duplicate count for a sticker.
 *
 * Clamps at 0 — at the boundary, the repository deletes the entry instead of
 * writing a literal `0`, so the sparse map representation stays consistent.
 *
 * If `currentCount` is already 0 (or negative — defensive), the use case
 * still calls `setCount(stickerId, 0)` so the no-op deletion is observable
 * by tests and remains idempotent on the remote store.
 */
class DecrementDuplicateUseCase(
    private val repository: DuplicatesRepository,
) {
    suspend operator fun invoke(stickerId: String, currentCount: Int) {
        val next = (currentCount - 1).coerceAtLeast(0)
        repository.setCount(stickerId, next)
    }
}
