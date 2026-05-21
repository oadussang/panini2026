package dev.klonima.panini2026.feature.catalog.data

import dev.klonima.panini2026.feature.catalog.api.Sticker
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.database.DatabaseReference
import dev.gitlive.firebase.database.database
import io.github.aakira.napier.Napier
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.serialization.json.Json

/**
 * Observes `/catalog/stickers` in Firebase Realtime Database and maps it into
 * a sticker list. Schema (per `/Users/klonima/.claude/plans/sequential-wandering-bentley.md`):
 *
 * ```
 * /catalog/version = "<semver>"
 * /catalog/stickers/{stickerId} = { team: String, number: Int, name: String, category: String }
 * ```
 *
 * Robustness contract:
 *  - If Firebase is not initialized, [observe] emits `emptyList()` once and completes.
 *  - If the node is missing or malformed, emits `emptyList()` rather than crashing.
 *  - Individual malformed sticker entries are skipped (logged), good ones are kept.
 *
 * Notes on the iOS side: GitLive's iOS Firebase wrapper requires `FirebaseApp.configure()`
 * to have been called before `Firebase.database` is touched. The bootstrap in
 * `:core:platform` handles that.
 *
 * @param referenceProvider Returns the RTDB reference to observe, or `null` if
 *   Firebase isn't ready. Default uses GitLive's `Firebase.database`.
 * @param observeFn Hook for tests. Default observes [referenceProvider] via
 *   `valueEvents`. Tests inject a stub that emits canned values without touching
 *   Firebase. KEEP this signature open — it is the public seam for testing.
 */
open class RemoteCatalogSource internal constructor(
    private val referenceProvider: () -> DatabaseReference?,
    private val observeFn: (() -> Flow<List<Sticker>>)?,
    @Suppress("unused") private val json: Json,
) {
    // Public no-arg constructor: production wiring talks to GitLive Firebase.
    constructor() : this(::defaultReference, null, DefaultJson)

    // Public test constructor: explicit hooks, default json.
    constructor(
        referenceProvider: () -> DatabaseReference?,
        observeFn: (() -> Flow<List<Sticker>>)? = null,
    ) : this(referenceProvider, observeFn, DefaultJson)

    /**
     * Cold flow of the remote catalog. Re-collection re-attaches a Firebase
     * listener in production. Tests inject [observeFn] to bypass Firebase.
     */
    fun observe(): Flow<List<Sticker>> {
        observeFn?.let { return it() }

        val ref = try {
            referenceProvider()
        } catch (t: Throwable) {
            Napier.w("RemoteCatalogSource: Firebase unavailable, emitting empty list", t)
            null
        }
        if (ref == null) {
            return flowOf(emptyList())
        }

        return flow {
            // GitLive 2.1.0: `valueEvents` is a Flow<DataSnapshot>.
            ref.valueEvents.collect { snapshot ->
                emit(parseSnapshot(snapshot.value))
            }
        }.catch { t ->
            Napier.w("RemoteCatalogSource collection failure; degrading to empty", t)
            emit(emptyList())
        }
    }

    /**
     * Parse the raw snapshot value (typed as `Any?` by GitLive — backed by
     * `Map<String, Any?>` on Android, `NSDictionary`-bridged on iOS). We walk
     * the structure generically; both platforms expose it as `Map<*, *>`.
     */
    private fun parseSnapshot(raw: Any?): List<Sticker> {
        if (raw == null) return emptyList()

        val rootMap = raw as? Map<*, *> ?: run {
            Napier.w("RemoteCatalogSource: /catalog/stickers root is not a Map")
            return emptyList()
        }

        return rootMap.entries.mapNotNull { (key, value) ->
            val id = key as? String ?: return@mapNotNull null
            val fields = value as? Map<*, *> ?: return@mapNotNull null
            try {
                Sticker(
                    id = id,
                    team = fields["team"]?.toString() ?: return@mapNotNull null,
                    number = (fields["number"] as? Number)?.toInt()
                        ?: fields["number"]?.toString()?.toIntOrNull()
                        ?: return@mapNotNull null,
                    name = fields["name"]?.toString() ?: return@mapNotNull null,
                    category = dev.klonima.panini2026.feature.catalog.api.Category.valueOf(
                        fields["category"]?.toString() ?: return@mapNotNull null,
                    ),
                )
            } catch (t: Throwable) {
                Napier.w("RemoteCatalogSource: skipping malformed sticker $id", t)
                null
            }
        }
    }

    /**
     * Force a re-fetch. Firebase RTDB pushes updates automatically when connected,
     * so this is a no-op in normal operation. Hook reserved for future use
     * (e.g. `keepSynced(true)`, retry-on-error).
     */
    suspend fun refresh() {
        // No-op for now: RTDB pushes are live.
    }

    companion object {
        internal val DefaultJson = Json {
            ignoreUnknownKeys = true
            isLenient = true
        }

        /** Default production accessor. Throws if Firebase is not initialized. */
        fun defaultReference(): DatabaseReference =
            Firebase.database.reference("catalog/stickers")
    }
}
