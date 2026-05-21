package dev.klonima.panini2026.feature.album.domain

/**
 * Flip the "owned" flag for a single sticker.
 *
 * The caller is expected to pass the **current** owned state — the use case
 * inverts it. Keeping this here (rather than reading the current state from a
 * repository) makes the operation deterministic and trivially testable: there
 * is no race between "read current" and "write inverted".
 */
class ToggleStickerOwnedUseCase(
    private val repository: AlbumRepository,
) {
    /**
     * @param stickerId canonical id of the sticker being toggled.
     * @param currentlyOwned the value the UI has just rendered. The use case
     *   will write `!currentlyOwned`.
     */
    suspend operator fun invoke(stickerId: String, currentlyOwned: Boolean) {
        repository.setOwned(stickerId, owned = !currentlyOwned)
    }
}
