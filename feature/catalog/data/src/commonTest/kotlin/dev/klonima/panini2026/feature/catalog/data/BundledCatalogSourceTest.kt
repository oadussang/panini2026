package dev.klonima.panini2026.feature.catalog.data

import dev.klonima.panini2026.feature.catalog.api.Category
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BundledCatalogSourceTest {

    @Test
    fun parses_valid_seed_json() = runTest {
        val json = """
            {
              "version": "2026.05.20",
              "stickers": [
                {"id":"FWC_ARG_01","team":"ARG","number":1,"name":"Argentina - Team Photo","category":"TEAM_BADGE"},
                {"id":"FWC_BRA_02","team":"BRA","number":2,"name":"Vinicius Junior","category":"PLAYER"}
              ]
            }
        """.trimIndent().encodeToByteArray()

        val source = BundledCatalogSource(byteLoader = { json })
        val stickers = source.loadOnce()

        assertEquals(2, stickers.size)
        assertEquals("FWC_ARG_01", stickers[0].id)
        assertEquals(Category.TEAM_BADGE, stickers[0].category)
        assertEquals("Vinicius Junior", stickers[1].name)
        assertEquals(Category.PLAYER, stickers[1].category)
    }

    @Test
    fun parses_all_categories() = runTest {
        val json = """
            {
              "version": "t",
              "stickers": [
                {"id":"a","team":"X","number":1,"name":"p","category":"PLAYER"},
                {"id":"b","team":"X","number":2,"name":"t","category":"TEAM_BADGE"},
                {"id":"c","team":"X","number":3,"name":"s","category":"STADIUM"},
                {"id":"d","team":"X","number":4,"name":"m","category":"MASCOT"},
                {"id":"e","team":"X","number":5,"name":"l","category":"LEGEND"},
                {"id":"f","team":"X","number":6,"name":"sp","category":"SPECIAL"}
              ]
            }
        """.trimIndent().encodeToByteArray()

        val source = BundledCatalogSource(byteLoader = { json })
        val stickers = source.loadOnce()

        assertEquals(
            listOf(
                Category.PLAYER, Category.TEAM_BADGE, Category.STADIUM,
                Category.MASCOT, Category.LEGEND, Category.SPECIAL,
            ),
            stickers.map { it.category },
        )
    }

    @Test
    fun malformed_json_returns_empty() = runTest {
        val source = BundledCatalogSource(byteLoader = { "not json at all".encodeToByteArray() })
        assertEquals(emptyList(), source.loadOnce())
    }

    @Test
    fun missing_required_field_returns_empty() = runTest {
        // `category` missing → KSerializer throws → caught → empty.
        val json = """{"version":"v","stickers":[{"id":"x","team":"X","number":1,"name":"n"}]}"""
        val source = BundledCatalogSource(byteLoader = { json.encodeToByteArray() })
        assertTrue(source.loadOnce().isEmpty())
    }

    @Test
    fun ignores_unknown_keys() = runTest {
        // Forward compatibility: seed JSON may add new fields without breaking
        // older app versions. Test verifies the lenient json config.
        val json = """
            {
              "version": "v",
              "future_field": "ignored",
              "stickers": [
                {"id":"x","team":"X","number":1,"name":"n","category":"PLAYER","extra":"ignored"}
              ]
            }
        """.trimIndent().encodeToByteArray()

        val source = BundledCatalogSource(byteLoader = { json })
        val stickers = source.loadOnce()
        assertEquals(1, stickers.size)
        assertEquals("x", stickers[0].id)
    }
}
