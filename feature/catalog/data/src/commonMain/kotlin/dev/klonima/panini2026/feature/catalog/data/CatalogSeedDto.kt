package dev.klonima.panini2026.feature.catalog.data

import dev.klonima.panini2026.feature.catalog.api.Category
import dev.klonima.panini2026.feature.catalog.api.Confederation
import dev.klonima.panini2026.feature.catalog.api.Sticker
import kotlinx.serialization.Serializable

@Serializable
internal data class CatalogSeedDto(
    val version: String,
    val stickers: List<StickerDto>,
)

@Serializable
internal data class StickerDto(
    val id: String,
    val team: String,
    val number: Int,
    val name: String,
    val category: String,
    val confederation: String? = null,
    val group: String? = null,
) {
    fun toDomain(): Sticker = Sticker(
        id = id,
        team = team,
        number = number,
        name = name,
        category = Category.valueOf(category),
        confederation = confederation?.let { Confederation.valueOf(it) },
        group = group,
    )
}
