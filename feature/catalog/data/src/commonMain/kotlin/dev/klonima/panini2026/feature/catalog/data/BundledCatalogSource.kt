package dev.klonima.panini2026.feature.catalog.data

import dev.klonima.panini2026.feature.catalog.api.Sticker
import io.github.aakira.napier.Napier
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.Json

/**
 * Reads the bundled catalog seed JSON.
 *
 * The seed lives at `composeResources/files/catalog_seed.json` in the `:composeApp`
 * module (Compose Multiplatform resources are generated per-module, so the data
 * module cannot directly call `Res.readBytes` — we'd need to enable resources here
 * AND duplicate the file, which is worse).
 *
 * To keep the data module decoupled and testable, callers inject a [byteLoader] —
 * production wiring (in `:composeApp` Koin module) provides
 * `{ Res.readBytes("files/catalog_seed.json") }`. Tests inject a function returning
 * a constant `ByteArray`.
 *
 * Errors degrade to an empty list, logged via Napier. The bundled seed is supposed
 * to be present and well-formed (CI-guarded) — an empty fallback prevents a hard
 * crash if a future build accidentally ships without it.
 */
class BundledCatalogSource internal constructor(
    private val byteLoader: suspend () -> ByteArray,
    private val json: Json,
) {
    // Secondary public constructor avoids leaking `kotlinx.serialization.json.Json`
    // into the public ABI — downstream modules (e.g. `:feature:catalog:di`) don't
    // need a kotlinx-serialization dependency just to construct this.
    constructor(byteLoader: suspend () -> ByteArray) : this(byteLoader, DefaultJson)

    /**
     * Cold flow that emits exactly one snapshot of the parsed bundled stickers
     * on collection. Re-collecting re-reads (cheap — file is small and in-memory
     * inside the Compose resources pipeline).
     */
    fun observe(): Flow<List<Sticker>> = flow {
        emit(loadOnce())
    }

    /** One-shot load. Exposed for tests and DI; production callers should use [observe]. */
    suspend fun loadOnce(): List<Sticker> = try {
        val bytes = byteLoader()
        val text = bytes.decodeToString()
        val dto = json.decodeFromString(CatalogSeedDto.serializer(), text)
        dto.stickers.map { it.toDomain() }
    } catch (t: Throwable) {
        Napier.e("BundledCatalogSource failed to load seed; falling back to empty", t)
        emptyList()
    }

    internal companion object {
        internal val DefaultJson = Json {
            ignoreUnknownKeys = true
            isLenient = true
        }
    }
}
