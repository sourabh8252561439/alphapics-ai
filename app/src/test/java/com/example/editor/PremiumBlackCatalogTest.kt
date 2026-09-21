package com.example.editor

import com.example.discovery.DiscoveryCatalog
import org.junit.Assert.*
import org.junit.Test

class PremiumBlackCatalogTest {
    @Test fun `curated catalog accounts for all 29 photos with meaningful honest names`() {
        val cards = DiscoveryCatalog.sections.flatMap { it.cards }
        assertEquals(29, cards.size)
        assertEquals(29, cards.map { it.id }.distinct().size)
        assertEquals(11, DiscoveryCatalog.sections.size)
        cards.forEach {
            assertFalse(it.title.matches(Regex(".*\\d{2}$")))
            assertFalse((it.title + it.subtitle).contains(Regex("\\blocal\\b", RegexOption.IGNORE_CASE)))
            assertEquals(it.presetId, FilterPresetCatalog.find(requireNotNull(it.presetId)).id)
            assertNull(it.feature)
        }
    }
}
