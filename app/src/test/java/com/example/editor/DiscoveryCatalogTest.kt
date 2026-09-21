package com.example.editor

import com.example.discovery.DiscoveryCatalog
import org.junit.Assert.*
import org.junit.Test

class DiscoveryCatalogTest {
    @Test fun `every discovery card has a real stable local recipe or existing tool`() {
        val cards = DiscoveryCatalog.sections.flatMap { it.cards }
        assertEquals(29, cards.size)
        assertEquals(cards.size, cards.map { it.id }.distinct().size)
        assertEquals(DiscoveryCatalog.sections.size, DiscoveryCatalog.sections.map { it.id }.distinct().size)
        cards.forEach { card ->
            assertTrue((card.presetId != null) xor (card.feature != null))
            card.presetId?.let { assertEquals(it, FilterPresetCatalog.find(it).id) }
            assertFalse(card.title.contains("AI", true))
        }
    }

    @Test fun `discovery look is one undoable edit and redo preserves the exact recipe`() {
        val session = EditorSession()
        assertTrue(session.applyDiscoveryLook("p-film-4"))
        assertEquals("p-film-4", session.state.filter.presetId)
        assertEquals(2, session.historyEntries.size)
        assertEquals(EditorState(), session.historyEntries.first().state)
        session.undo()
        assertEquals(EditorState(), session.state)
        session.redo()
        assertEquals("p-film-4", session.state.filter.presetId)
        assertFalse(session.applyDiscoveryLook("missing-recipe"))
        assertEquals(2, session.historyEntries.size)
    }
}
