package com.patternpractice

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Green = Color(0xFF244B3C)
private val Cream = Color(0xFFF4F5ED)
private val Mint = Color(0xFFDCE9D9)
private val stateSaver = listSaver<StudyState, Any>(
    save = { listOf(it.list, it.topic, it.query, it.selectedSlug ?: "", it.flipped) },
    restore = { StudyState(it[0] as String, it[1] as String, it[2] as String, (it[3] as String).ifEmpty { null }, it[4] as Boolean) }
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val cards = assets.open("cards.json").bufferedReader().use { Deck.load(it.readText()) }
        val structures = assets.open("data_structures.json").bufferedReader().use { DataStructuresDeck.load(it.readText()) }
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Green, secondary = Green, background = Cream, surface = Color.White, surfaceVariant = Mint)) {
                DeckSelector(cards, structures)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DeckSelector(cards: List<Card>, structures: List<DataStructureCard>) {
    var deck by rememberSaveable { mutableStateOf("Problems") }
    var expanded by remember { mutableStateOf(false) }
    Surface(color = Cream, modifier = Modifier.fillMaxSize()) {
        Column(Modifier.windowInsetsPadding(WindowInsets.safeDrawing)) {
            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }, modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp)) {
                OutlinedTextField(value = deck, onValueChange = {}, readOnly = true, label = { Text("Flashcard deck") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) }, modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(), singleLine = true)
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    listOf("Problems", "Data structures").forEach { choice ->
                        DropdownMenuItem(text = { Text(choice) }, onClick = { deck = choice; expanded = false })
                    }
                }
            }
            // Keep each deck's saved state when switching between them.
            val stateHolder = androidx.compose.runtime.saveable.rememberSaveableStateHolder()
            stateHolder.SaveableStateProvider(deck) {
                if (deck == "Problems") StudyScreen(cards) else StructuresScreen(structures)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun StructuresScreen(cards: List<DataStructureCard>) {
    var index by rememberSaveable { mutableIntStateOf(0) }
    var flipped by rememberSaveable { mutableStateOf(false) }
    var expanded by remember { mutableStateOf(false) }
    val card = cards.getOrNull(index) ?: return
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(Modifier.fillMaxWidth().widthIn(max = 720.dp)) {
            Text("DATA STRUCTURES", color = Green, style = MaterialTheme.typography.labelLarge, letterSpacing = 2.sp)
            Spacer(Modifier.height(8.dp))
            Text("Remember the essentials.", style = MaterialTheme.typography.headlineMedium, color = Green, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(16.dp))
            ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
                OutlinedTextField(value = card.title, onValueChange = {}, readOnly = true, label = { Text("Choose a data structure") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) }, modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(), singleLine = true)
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    cards.forEachIndexed { i, item -> DropdownMenuItem(text = { Text(item.title) }, onClick = { if (index != i) { index = i; flipped = false }; expanded = false }) }
                }
            }
            Spacer(Modifier.height(20.dp))
            Text("CARD ${index + 1} OF ${cards.size}", style = MaterialTheme.typography.labelLarge, color = Green, letterSpacing = 1.sp)
            Spacer(Modifier.height(8.dp))
            Card(colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), modifier = Modifier.fillMaxWidth().semantics { stateDescription = if (flipped) "Complexity side" else "Description side" }.clickable(role = Role.Button, onClickLabel = if (flipped) "Return to description" else "Reveal complexity and uses") { flipped = !flipped }) {
                Column(Modifier.fillMaxWidth().padding(24.dp)) {
                    Text(card.title, style = MaterialTheme.typography.headlineSmall, color = Green, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(20.dp))
                    if (!flipped) {
                        Text(card.description, style = MaterialTheme.typography.bodyLarge)
                    } else {
                        listOf("ACCESS" to card.access, "SEARCH / QUERY" to card.search, "INSERT" to card.insert, "DELETE" to card.delete, "SPACE" to card.space, "TYPICAL USE" to card.uses).forEach { (label, value) ->
                            Detail(label, value)
                            Spacer(Modifier.height(12.dp))
                        }
                        if (listOf(card.access, card.search, card.insert, card.delete).any { "*" in it }) Text("* Amortized / expected unless otherwise indicated.", style = MaterialTheme.typography.bodySmall)
                        if ("†" in card.insert || "†" in card.delete) Text("† Requires a reference to the node.", style = MaterialTheme.typography.bodySmall)
                        if (card.title == "Bloom filter") Text("A normal Bloom filter has no false negatives but can have false positives; a counting Bloom filter supports deletion.", style = MaterialTheme.typography.bodySmall)
                        if (card.title.startsWith("Suffix")) Text("m is the pattern length.", style = MaterialTheme.typography.bodySmall)
                        if (card.title == "Interval tree") Text("r is the number of returned overlaps.", style = MaterialTheme.typography.bodySmall)
                        Text("n = elements; k = hash functions or key length; V = vertices; E = edges; U = universe size. Values follow the supplied reference.", style = MaterialTheme.typography.bodySmall)
                    }
                    Spacer(Modifier.height(24.dp))
                    Text(if (flipped) "TAP TO RETURN TO THE DESCRIPTION" else "TAP TO REVEAL COMPLEXITY AND USES", style = MaterialTheme.typography.labelMedium, color = Green)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { index = DataStructuresDeck.move(index, -1, cards.size); flipped = false }, enabled = index > 0, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Previous") }
                Button(onClick = { index = DataStructuresDeck.move(index, 1, cards.size); flipped = false }, enabled = index < cards.lastIndex, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Next") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyScreen(cards: List<Card>) {
    var state by rememberSaveable(stateSaver = stateSaver) { mutableStateOf(StudyState()) }
    val visible = state.visible(cards)
    val card = state.selected(cards)
    val index = visible.indexOfFirst { it.slug == card?.slug }
    val uriHandler = LocalUriHandler.current
    var topicOpen by remember { mutableStateOf(false) }
    val topics = remember(cards) { cards.map { it.topic }.distinct().sorted() }
    Surface(modifier = Modifier.fillMaxSize(), color = Cream) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Column(Modifier.fillMaxWidth().widthIn(max = 720.dp)) {
                Text("PATTERN / PRACTICE", color = Green, style = MaterialTheme.typography.labelLarge, letterSpacing = 2.sp)
                Spacer(Modifier.height(12.dp))
                Text("Study the pattern.", style = MaterialTheme.typography.headlineMedium, color = Green, fontWeight = FontWeight.SemiBold)
                Text("One problem at a time.", style = MaterialTheme.typography.bodyLarge, color = Green)
                Spacer(Modifier.height(20.dp))
                Text("Study list", style = MaterialTheme.typography.labelLarge, color = Green)
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    listOf("all" to "All", "neetcode" to "NeetCode", "leetcode" to "LeetCode").forEachIndexed { i, (value, label) ->
                        SegmentedButton(selected = state.list == value, onClick = { state = state.withFilters(cards, list = value) }, shape = SegmentedButtonDefaults.itemShape(i, 3), label = { Text(label, maxLines = 1) })
                    }
                }
                Spacer(Modifier.height(8.dp))
                ExposedDropdownMenuBox(expanded = topicOpen, onExpandedChange = { topicOpen = it }) {
                    OutlinedTextField(value = if (state.topic == "all") "All topics" else state.topic, onValueChange = {}, readOnly = true, label = { Text("Topic") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(topicOpen) }, modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(), singleLine = true)
                    ExposedDropdownMenu(expanded = topicOpen, onDismissRequest = { topicOpen = false }) {
                        (listOf("all") + topics).forEach { topic -> DropdownMenuItem(text = { Text(if (topic == "all") "All topics" else topic) }, onClick = { state = state.withFilters(cards, topic = topic); topicOpen = false }) }
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = state.query, onValueChange = { state = state.withFilters(cards, query = it) }, label = { Text("Search problem names") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(Modifier.height(20.dp))
                Text(if (card == null) "No matching cards" else "CARD ${index + 1} OF ${visible.size}", style = MaterialTheme.typography.labelLarge, color = Green, letterSpacing = 1.sp)
                Spacer(Modifier.height(8.dp))
                if (card == null) {
                    Text("Try another search or filter.", color = Green)
                } else {
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp), modifier = Modifier.fillMaxWidth().semantics { stateDescription = if (state.flipped) "Explanation side" else "Problem side" }.clickable(role = Role.Button, onClickLabel = if (state.flipped) "Return to problem" else "Reveal explanation") { state = state.flip() }) {
                        Column(Modifier.fillMaxWidth().padding(24.dp)) {
                            Text("${card.topic.uppercase()}  ·  ${card.difficulty.uppercase()}", style = MaterialTheme.typography.labelMedium, color = Green)
                            Spacer(Modifier.height(16.dp))
                            Text(card.title, style = MaterialTheme.typography.headlineSmall, color = Green, fontWeight = FontWeight.SemiBold)
                            Spacer(Modifier.height(20.dp))
                            if (!state.flipped) {
                                Text(card.description, style = MaterialTheme.typography.bodyLarge)
                                Spacer(Modifier.height(24.dp))
                                Detail("BRUTE-FORCE RUNTIME", card.brute)
                            } else {
                                Detail("OPTIMIZATION TECHNIQUE", card.technique)
                                Spacer(Modifier.height(16.dp))
                                Detail("OPTIMIZED RUNTIME", card.optimized)
                                Spacer(Modifier.height(16.dp))
                                Detail("HOW IT WORKS", card.explanation)
                                Spacer(Modifier.height(16.dp))
                                Text(card.takeaway, style = MaterialTheme.typography.bodyMedium, color = Green, fontWeight = FontWeight.Medium)
                            }
                            Spacer(Modifier.height(24.dp))
                            Text(if (state.flipped) "TAP TO RETURN TO THE PROBLEM" else "TAP TO REVEAL THE EXPLANATION", style = MaterialTheme.typography.labelMedium, color = Green)
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedButton(onClick = { state = state.move(cards, -1) }, enabled = index > 0, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Previous") }
                        Button(onClick = { state = state.move(cards, 1) }, enabled = index < visible.lastIndex, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Next") }
                    }
                    TextButton(onClick = { uriHandler.openUri(card.practiceUrl) }, modifier = Modifier.heightIn(min = 48.dp)) { Text(card.urlLabel ?: "Open practice problem ↗") }
                }
                Spacer(Modifier.height(16.dp))
                Text("Study notes are not independently verified. Some descriptions and runtimes are incomplete; consult the linked problem for details.", style = MaterialTheme.typography.bodySmall, color = Green)
            }
        }
    }
}

@Composable
private fun Detail(label: String, value: String) {
    Text(label, style = MaterialTheme.typography.labelMedium, color = Green, letterSpacing = 1.sp)
    Spacer(Modifier.height(5.dp))
    Text(value.ifBlank { "Not specified" }, style = MaterialTheme.typography.bodyLarge)
}
