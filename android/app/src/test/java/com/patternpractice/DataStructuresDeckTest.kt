package com.patternpractice

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class DataStructuresDeckTest {
    private val cards = DataStructuresDeck.load(File("src/main/assets/data_structures.json").readText())

    @Test fun loadsEveryReferenceRowWithItsFields() {
        assertEquals(33, cards.size)
        assertEquals(33, cards.map { it.title }.distinct().size)
        assertTrue(cards.all { listOf(it.title, it.description, it.access, it.search, it.insert, it.delete, it.space, it.uses).all(String::isNotBlank) })
        val map = cards.first { it.title == "Hash table / map" }
        assertEquals("O(1) avg.", map.search)
        assertEquals("Caches, indexes, deduplication", map.uses)
        assertEquals("O(1)†", cards.first { it.title == "Linked list (singly)" }.delete)
        assertEquals("No delete", cards.first { it.title == "Bloom filter" }.delete)
        assertEquals("O(log n + r)", cards.first { it.title == "Interval tree" }.search)
    }

    @Test fun navigationStaysWithinDeck() {
        assertEquals(0, DataStructuresDeck.move(0, -1, cards.size))
        assertEquals(1, DataStructuresDeck.move(0, 1, cards.size))
        assertEquals(32, DataStructuresDeck.move(32, 1, cards.size))
    }
}
