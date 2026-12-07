package pl.biblos.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import pl.biblos.app.data.Course
import pl.biblos.app.data.Letter
import pl.biblos.app.data.TranslitMatcher
import pl.biblos.app.ui.ActionButton
import pl.biblos.app.ui.BiblosColors
import pl.biblos.app.ui.BiblosScreen
import pl.biblos.app.ui.CardBox
import pl.biblos.app.ui.Tile
import pl.biblos.app.ui.biblicalFont

@Composable
fun IntroMenuScreen(
    course: Course,
    onText: () -> Unit,
    onAlphabet: () -> Unit,
    onVowels: () -> Unit,
    onPractice: () -> Unit,
    onBack: () -> Unit,
) {
    BiblosScreen(title = course.header, subtitle = course.introTitle, onBack = onBack) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Tile("📜", "Wprowadzenie tekstowe", Modifier.fillMaxWidth(), onClick = onText)
            Tile("🔠", "Nauka alfabetu", Modifier.fillMaxWidth(), onClick = onAlphabet)
            if (course.vowels.isNotEmpty()) {
                Tile("◌ָ", "Nauka samogłosek", Modifier.fillMaxWidth(), onClick = onVowels)
            }
            Tile("✍️", "Ćwiczenia transliteracji", Modifier.fillMaxWidth(), onClick = onPractice)
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Tekst wprowadzenia – prosty format: # nagłówki, | tabele, > przykłady (⏎ = nowa linia), akapity

private sealed interface IntroBlock {
    data class Heading(val level: Int, val text: String) : IntroBlock
    data class Paragraph(val text: String) : IntroBlock
    data class Bullet(val text: String) : IntroBlock
    data class Example(val lines: List<String>) : IntroBlock
    data class Table(val rows: List<List<String>>) : IntroBlock
}

private fun parseIntro(markdown: String): List<IntroBlock> {
    val blocks = mutableListOf<IntroBlock>()
    var table = mutableListOf<List<String>>()

    fun flushTable() {
        if (table.isNotEmpty()) {
            blocks += IntroBlock.Table(table)
            table = mutableListOf()
        }
    }

    for (raw in markdown.lines()) {
        val line = raw.trim()
        if (line.isEmpty()) continue
        if (line.startsWith("|")) {
            table += line.removePrefix("|").split("|").map { it.trim() }
            continue
        }
        flushTable()
        when {
            line.startsWith("### ") -> blocks += IntroBlock.Heading(3, line.removePrefix("### "))
            line.startsWith("## ") -> blocks += IntroBlock.Heading(2, line.removePrefix("## "))
            line.startsWith("# ") -> blocks += IntroBlock.Heading(1, line.removePrefix("# "))
            line.startsWith(">") -> blocks += IntroBlock.Example(
                line.removePrefix(">").split("⏎").map { it.trim() }.filter { it.isNotEmpty() }
            )
            line.startsWith("- ") -> blocks += IntroBlock.Bullet(line.removePrefix("- "))
            else -> blocks += IntroBlock.Paragraph(line)
        }
    }
    flushTable()
    return blocks
}

@Composable
fun IntroTextScreen(course: Course, onBack: () -> Unit) {
    val blocks = remember(course.id) { parseIntro(course.introMarkdown) }
    BiblosScreen(title = course.header, subtitle = "Wprowadzenie", onBack = onBack) {
        CardBox(Modifier.fillMaxWidth().weight(1f)) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                blocks.forEach { block -> IntroBlockView(block) }
            }
        }
    }
}

@Composable
private fun IntroBlockView(block: IntroBlock) {
    when (block) {
        is IntroBlock.Heading -> Text(
            block.text,
            fontSize = when (block.level) { 1 -> 24.sp; 2 -> 20.sp; else -> 17.sp },
            fontWeight = FontWeight.Bold,
            color = BiblosColors.Primary,
            modifier = Modifier.padding(top = if (block.level == 1) 0.dp else 10.dp),
        )
        is IntroBlock.Paragraph -> Text(block.text, fontSize = 16.sp, lineHeight = 24.sp, color = BiblosColors.Text)
        is IntroBlock.Bullet -> Row {
            Text("•  ", fontSize = 16.sp, color = BiblosColors.Text)
            Text(block.text, fontSize = 16.sp, lineHeight = 24.sp, color = BiblosColors.Text)
        }
        is IntroBlock.Example -> Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .background(Color(0xFFF5F7FA))
        ) {
            Box(Modifier.width(4.dp).fillMaxHeight().background(Color(0xFF5A78B6)))
            Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                block.lines.forEach { Text(it, fontSize = 17.sp, lineHeight = 26.sp, color = BiblosColors.Text) }
            }
        }
        is IntroBlock.Table -> Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, Color(0xFFDDE2E8), RoundedCornerShape(8.dp))
                .clip(RoundedCornerShape(8.dp))
        ) {
            block.rows.forEachIndexed { rowIndex, cells ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            when {
                                rowIndex == 0 -> Color(0xFFF2F5F8)
                                rowIndex % 2 == 0 -> Color(0xFFFAFBFC)
                                else -> Color.White
                            }
                        )
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                ) {
                    cells.forEach { cell ->
                        Text(
                            cell,
                            modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
                            fontSize = if (rowIndex == 0) 14.sp else 16.sp,
                            fontWeight = if (rowIndex == 0) FontWeight.Bold else FontWeight.Normal,
                            color = BiblosColors.Text,
                        )
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Karty alfabetu / samogłosek

@Composable
fun LetterCardsScreen(
    header: String,
    title: String,
    letters: List<Letter>,
    onBack: () -> Unit,
) {
    var index by remember { mutableIntStateOf(0) }
    val letter = letters[index]
    BiblosScreen(title = header, subtitle = title, onBack = onBack) {
        Text(
            "${index + 1} / ${letters.size}",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            color = BiblosColors.Text.copy(alpha = 0.7f),
        )
        Spacer(Modifier.height(10.dp))
        val shape = RoundedCornerShape(22.dp)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .shadow(10.dp, shape)
                .clip(shape)
                .background(Color.White)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(letter.glyph, fontFamily = biblicalFont(), fontSize = 80.sp, lineHeight = 100.sp, textAlign = TextAlign.Center, color = BiblosColors.Text)
            Spacer(Modifier.height(16.dp))
            Text(letter.name, fontSize = 30.sp, fontWeight = FontWeight.SemiBold, color = BiblosColors.Primary)
            Spacer(Modifier.height(8.dp))
            Text(letter.pronunciation, fontSize = 22.sp, textAlign = TextAlign.Center, color = BiblosColors.Text)
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            ActionButton("← Poprzednia", BiblosColors.Archive, Modifier.weight(1f)) {
                index = (index - 1 + letters.size) % letters.size
            }
            ActionButton("Następna →", BiblosColors.PrimaryLight, Modifier.weight(1f), brush = BiblosColors.PrimaryButtonGradient) {
                index = (index + 1) % letters.size
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Ćwiczenia transliteracji

@Composable
fun PracticeScreen(course: Course, onBack: () -> Unit) {
    val words = remember(course.id) { course.practice.shuffled() }
    var index by remember { mutableIntStateOf(0) }
    var answer by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    var correctCount by remember { mutableIntStateOf(0) }

    val finished = index >= words.size

    LaunchedEffect(feedback) {
        if (feedback != null) {
            delay(1600)
            feedback = null
            answer = ""
            index += 1
        }
    }

    fun check() {
        if (feedback != null || finished) return
        val word = words[index]
        val ok = TranslitMatcher.matches(answer, word)
        if (ok) correctCount += 1
        feedback = ok to if (ok) "✅ Brawo! Poprawnie!" else "❌ Błąd. Poprawnie: ${word.translit}"
    }

    BiblosScreen(title = course.header, subtitle = "Ćwiczenia", onBack = onBack) {
        Text(
            "Poprawne: $correctCount / ${minOf(index, words.size)}",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            color = BiblosColors.Text.copy(alpha = 0.7f),
        )
        Spacer(Modifier.height(12.dp))
        if (finished) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text("Koniec ćwiczeń!", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = BiblosColors.Primary)
                Spacer(Modifier.height(8.dp))
                Text("Wynik: $correctCount / ${words.size}", fontSize = 20.sp, color = BiblosColors.Text)
                Spacer(Modifier.height(24.dp))
                ActionButton("Jeszcze raz", BiblosColors.Success, Modifier.fillMaxWidth(0.6f)) {
                    index = 0
                    correctCount = 0
                }
            }
        } else {
            CardBox(Modifier.fillMaxWidth()) {
                Text(
                    words[index].text,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                    textAlign = TextAlign.Center,
                    fontFamily = biblicalFont(),
                    fontSize = 56.sp,
                    lineHeight = 68.sp,
                    color = BiblosColors.Text,
                )
            }
            Spacer(Modifier.height(16.dp))
            Text("Zapisz wyraz literami łacińskimi:", color = BiblosColors.Text)
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = answer,
                onValueChange = { answer = it },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.None,
                    autoCorrectEnabled = false,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { check() }),
            )
            Spacer(Modifier.height(12.dp))
            ActionButton("Sprawdź", BiblosColors.Primary, Modifier.fillMaxWidth(), enabled = feedback == null) { check() }
            Spacer(Modifier.height(16.dp))
            feedback?.let { (ok, text) ->
                Text(
                    text,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (ok) BiblosColors.Success else BiblosColors.Danger,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Znaki długości (ā, ē, ô…) i apostrofy można pominąć.",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                fontSize = 13.sp,
                color = BiblosColors.Text.copy(alpha = 0.55f),
            )
        }
    }
}
