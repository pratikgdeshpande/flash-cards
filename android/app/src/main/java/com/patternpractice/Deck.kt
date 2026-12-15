package com.patternpractice

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

data class Card(
    val title: String, val topic: String, val difficulty: String, val list: String,
    val description: String, val brute: String, val technique: String,
    val optimized: String, val explanation: String, val takeaway: String,
    val slug: String, val url: String? = null, val urlLabel: String? = null
) {
    val practiceUrl: String get() = url ?: "https://leetcode.com/problems/$slug/"
    fun belongsTo(studyList: String) = studyList == "all" || list == "both" || list == studyList
}

object Deck {
    fun load(json: String): List<Card> = Gson().fromJson(json, object : TypeToken<List<Card>>() {}.type)
    fun filter(cards: List<Card>, list: String, topic: String, query: String): List<Card> =
        cards.filter { it.belongsTo(list) && (topic == "all" || it.topic == topic) &&
            it.title.contains(query.trim(), ignoreCase = true) }
}

/** Selection is anchored by slug so filters and restoration do not depend on an old index. */
data class StudyState(val list: String = "all", val topic: String = "all", val query: String = "", val selectedSlug: String? = null, val flipped: Boolean = false) {
    fun visible(cards: List<Card>) = Deck.filter(cards, list, topic, query)
    fun selected(cards: List<Card>): Card? = visible(cards).let { shown -> shown.find { it.slug == selectedSlug } ?: shown.firstOrNull() }
    fun withFilters(cards: List<Card>, list: String = this.list, topic: String = this.topic, query: String = this.query): StudyState {
        val changed = copy(list = list, topic = topic, query = query)
        val selected = changed.selected(cards)
        return changed.copy(selectedSlug = selected?.slug, flipped = if (selected?.slug == this.selected(cards)?.slug) flipped else false)
    }
    fun move(cards: List<Card>, delta: Int): StudyState {
        val shown = visible(cards)
        val index = shown.indexOfFirst { it.slug == selected(cards)?.slug }
        val target = index + delta
        return if (index >= 0 && target in shown.indices) copy(selectedSlug = shown[target].slug, flipped = false) else this
    }
    fun flip() = copy(flipped = !flipped)
}

data class DataStructureCard(
    val title: String, val description: String, val access: String, val search: String,
    val insert: String, val delete: String, val space: String, val uses: String
)

object DataStructuresDeck {
    fun load(json: String): List<DataStructureCard> =
        Gson().fromJson(json, object : TypeToken<List<DataStructureCard>>() {}.type)

    fun move(index: Int, delta: Int, size: Int): Int = (index + delta).coerceIn(0, (size - 1).coerceAtLeast(0))
}
