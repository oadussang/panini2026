package dev.klonima.panini2026.feature.duplicates.presentation

import dev.klonima.panini2026.feature.catalog.api.Sticker

/**
 * UI state for [DuplicatesScreen].
 *
 * Items is a list of (sticker, count) pairs, already filtered to entries with
 * `count >= 1` and sorted by team / number. Keeping it pre-computed in state
 * (rather than in the composable) means recomposition is cheap and the filter
 * can be unit-tested without Compose.
 */
data class DuplicatesState(
    val loading: Boolean = true,
    val items: List<Pair<Sticker, Int>> = emptyList(),
    val error: String? = null,
)

/** User inputs handled by the store. */
sealed interface DuplicatesIntent {
    data class Increment(val stickerId: String) : DuplicatesIntent
    data class Decrement(val stickerId: String) : DuplicatesIntent
}

/** One-shot effects (snackbar, navigation). */
sealed interface DuplicatesEffect {
    data class ShowError(val message: String) : DuplicatesEffect
}
