package dev.klonima.panini2026.feature.duplicates.presentation

import dev.klonima.panini2026.core.mvi.Store
import dev.klonima.panini2026.feature.catalog.api.CatalogApi
import dev.klonima.panini2026.feature.catalog.api.Sticker
import dev.klonima.panini2026.feature.duplicates.domain.DecrementDuplicateUseCase
import dev.klonima.panini2026.feature.duplicates.domain.DuplicatesRepository
import dev.klonima.panini2026.feature.duplicates.domain.IncrementDuplicateUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * MVI store for [DuplicatesScreen].
 *
 * Combines two reactive sources:
 *  1. The full catalog from [CatalogApi.stickers].
 *  2. The user's duplicate counts from [DuplicatesRepository.observeDuplicates].
 *
 * On every emission, joins the catalog to the count map (filtering to
 * `count >= 1`) and produces a sorted `List<Pair<Sticker, Int>>` for the UI.
 */
class DuplicatesStore(
    private val catalogApi: CatalogApi,
    private val repository: DuplicatesRepository,
    private val increment: IncrementDuplicateUseCase,
    private val decrement: DecrementDuplicateUseCase,
    private val myUserId: String,
    scope: CoroutineScope,
) : Store<DuplicatesState, DuplicatesIntent, DuplicatesEffect>(DuplicatesState(), scope) {

    init {
        scope.launch {
            combine(
                catalogApi.stickers,
                repository.observeDuplicates(myUserId),
            ) { stickers, counts ->
                DuplicatesState(
                    loading = false,
                    items = joinStickersWithCounts(stickers, counts),
                    error = null,
                )
            }.collect { merged ->
                update { merged }
            }
        }
    }

    override suspend fun handle(intent: DuplicatesIntent) {
        when (intent) {
            is DuplicatesIntent.Increment -> {
                val current = currentCount(intent.stickerId)
                runCatching { increment(intent.stickerId, current) }
                    .onFailure { emit(DuplicatesEffect.ShowError(it.message ?: "Increment failed")) }
            }
            is DuplicatesIntent.Decrement -> {
                val current = currentCount(intent.stickerId)
                runCatching { decrement(intent.stickerId, current) }
                    .onFailure { emit(DuplicatesEffect.ShowError(it.message ?: "Decrement failed")) }
            }
        }
    }

    private fun currentCount(stickerId: String): Int =
        state.value.items.firstOrNull { it.first.id == stickerId }?.second ?: 0
}

/**
 * Pure helper — joins catalog stickers to a sparse count map, keeping only
 * entries with count >= 1. Sorted by team, then number, then id, so the UI
 * order is stable across emissions.
 *
 * Exposed as a top-level function so it can be unit-tested directly without
 * spinning up a [DuplicatesStore].
 */
internal fun joinStickersWithCounts(
    stickers: List<Sticker>,
    counts: Map<String, Int>,
): List<Pair<Sticker, Int>> {
    if (counts.isEmpty()) return emptyList()
    val byId = stickers.associateBy { it.id }
    return counts.asSequence()
        .filter { (_, count) -> count >= 1 }
        .mapNotNull { (id, count) -> byId[id]?.let { it to count } }
        .sortedWith(compareBy({ it.first.team }, { it.first.number }, { it.first.id }))
        .toList()
}
