package com.patternpractice

import org.junit.Assert.*
import org.junit.Test
import java.io.File

class DeckTest {
    private val cards = Deck.load(File("src/main/assets/cards.json").readText())

    @Test fun loadsRealDeckAndPreservesGapsAndLinks() {
        assertEquals(205, cards.size)
        assertEquals(205, cards.map { it.slug }.distinct().size)
        assertTrue(cards.any { it.brute == "Not specified" })
        assertEquals("https://leetcode.com/problems/two-sum/", cards.first { it.title == "Two Sum" }.practiceUrl)
        assertEquals("https://neetcode.io/problems/string-encode-and-decode", cards.first { it.url != null }.practiceUrl)
    }
    @Test fun sharedCardsAppearOnceInBothLists() {
        val shared = cards.first { it.title == "Product of Array Except Self" }
        assertEquals("both", shared.list)
        assertEquals(1, Deck.filter(cards, "neetcode", "all", shared.title).size)
        assertEquals(1, Deck.filter(cards, "leetcode", "all", shared.title).size)
        assertEquals(150, Deck.filter(cards, "neetcode", "all", "").size)
        assertEquals(75, Deck.filter(cards, "leetcode", "all", "").size)
    }
    @Test fun filtersCombineTopicListAndCaseInsensitiveName() {
        assertEquals(listOf("Two Sum"), Deck.filter(cards, "neetcode", "Arrays & Hashing", " two sum ").map { it.title })
        assertTrue(Deck.filter(cards, "leetcode", "Arrays & Hashing", "two sum").isEmpty())
        assertTrue(Deck.filter(cards, "all", "Trees", "two sum").isEmpty())
    }
    @Test fun navigationIsBoundedAndResetsCardSide() {
        val start = StudyState().copy(selectedSlug = cards[0].slug, flipped = true)
        assertEquals(start, start.move(cards, -1))
        val next = start.move(cards, 1)
        assertEquals(cards[1].slug, next.selected(cards)?.slug)
        assertFalse(next.flipped)
        assertTrue(next.flip().flipped)
        val last = StudyState(selectedSlug = cards.last().slug)
        assertEquals(last, last.move(cards, 1))
    }
    @Test fun filterRetainsSelectionWhenPossibleAndResetsWhenItChanges() {
        val start = StudyState(selectedSlug = cards[0].slug, flipped = true)
        val retained = start.withFilters(cards, query = cards[0].title)
        assertEquals(cards[0].slug, retained.selected(cards)?.slug)
        assertTrue(retained.flipped)
        val changed = retained.withFilters(cards, query = "Two Sum")
        assertEquals("Two Sum", changed.selected(cards)?.title)
        assertFalse(changed.flipped)
        val empty = changed.withFilters(cards, query = "no such problem")
        assertNull(empty.selected(cards))
        assertNull(empty.selectedSlug)
    }
}
