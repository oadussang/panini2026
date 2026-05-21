package dev.klonima.panini2026.feature.album.presentation

import dev.klonima.panini2026.core.mvi.Store
import dev.klonima.panini2026.feature.album.domain.AlbumRepository
import dev.klonima.panini2026.feature.album.domain.ToggleStickerOwnedUseCase
import dev.klonima.panini2026.feature.catalog.api.CatalogApi
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * MVI store for [AlbumScreen].
 *
 * Combines two reactive sources via [combine]:
 *  1. The full sticker catalog from [CatalogApi.stickers] (bundled + remote).
 *  2. The user's owned set from [AlbumRepository.observeOwned] for `myUserId`.
 *
 * Every emission produces a fresh [AlbumState] with both inputs merged. The
 * UI re-renders the checkbox column based on the owned set without rebuilding
 * the sticker list itself.
 *
 * Why pass `myUserId` here rather than calling `AuthApi.ensureSignedIn()` in
 * the store? The platform-side ViewModel constructs the store after auth has
 * resolved (in `init { ... }` of the Android `ViewModel`), so the uid is known
 * synchronously by the time the store starts. This keeps the store pure-data
 * and trivially testable with a fake repository.
 *
 * @param myUserId uid of the signed-in user. Used both to observe the right
 *   album and to write toggles to the right path.
 */
class AlbumStore(
    private val catalogApi: CatalogApi,
    private val repository: AlbumRepository,
    private val toggleOwned: ToggleStickerOwnedUseCase,
    private val myUserId: String,
    scope: CoroutineScope,
) : Store<AlbumState, AlbumIntent, AlbumEffect>(AlbumState(), scope) {

    init {
        scope.launch {
            combine(
                catalogApi.stickers,
                repository.observeOwned(myUserId),
            ) { stickers, owned -> stickers to owned }
                .collect { (stickers, owned) ->
                    // Preserve filter selection (selectedConfederation/Group)
                    // across reactive updates; only the data inputs change.
                    update { current ->
                        current.copy(
                            loading = false,
                            stickers = stickers,
                            owned = owned,
                            error = null,
                        )
                    }
                }
        }
    }

    override suspend fun handle(intent: AlbumIntent) {
        when (intent) {
            AlbumIntent.Refresh -> {
                runCatching { catalogApi.refresh() }
                    .onFailure { emit(AlbumEffect.ShowError(it.message ?: "Refresh failed")) }
            }
            is AlbumIntent.ToggleOwned -> {
                val currentlyOwned = state.value.owned.contains(intent.stickerId)
                runCatching { toggleOwned(intent.stickerId, currentlyOwned) }
                    .onFailure { emit(AlbumEffect.ShowError(it.message ?: "Toggle failed")) }
            }
            is AlbumIntent.SelectConfederation -> {
                update { it.copy(selectedConfederation = intent.confederation) }
            }
            is AlbumIntent.SelectGroup -> {
                update { it.copy(selectedGroup = intent.group) }
            }
            is AlbumIntent.SetViewMode -> {
                // CC and FWC stickers have no group/confederation, so clearing
                // those filters when switching avoids the empty-state trap.
                val mode = intent.mode
                update {
                    if (mode == AlbumViewMode.CocaCola || mode == AlbumViewMode.Fwc) {
                        it.copy(viewMode = mode, selectedGroup = null, selectedConfederation = null)
                    } else {
                        it.copy(viewMode = mode)
                    }
                }
            }
        }
    }
}
