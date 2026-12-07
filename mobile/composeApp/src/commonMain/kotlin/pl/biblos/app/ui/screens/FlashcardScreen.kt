package pl.biblos.app.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.biblos.app.data.Language
import pl.biblos.app.data.Word
import pl.biblos.app.ui.ActionButton
import pl.biblos.app.ui.BiblosColors
import pl.biblos.app.ui.BiblosScreen

/**
 * Fiszki w dwóch trybach:
 * - nauka lekcji: „Umiem” dodaje słówko do powtórek, „Nie umiem” przesuwa je na koniec,
 * - powtórka: „Umiem” / „Nie umiem” planuje kolejną powtórkę, „Do archiwum” usuwa z powtórek.
 */
@Composable
fun FlashcardScreen(
    title: String,
    words: List<Word>,
    reviewMode: Boolean,
    language: Language,
    onSpeak: (Word) -> Unit,
    onLearnMastered: (Word) -> Unit,
    onReviewAnswer: (Word, Boolean) -> Unit,
    onArchive: (Word) -> Unit,
    onFinished: () -> Unit,
    onBack: () -> Unit,
) {
    val queue = remember(words) { mutableStateListOf<Word>().apply { addAll(words) } }
    var index by remember(words) { mutableIntStateOf(0) }
    var revealed by remember(words) { mutableStateOf(false) }
    // Licznik zmian karty – pozwala zresetować animację także wtedy, gdy indeks się nie zmienia.
    var cardVersion by remember(words) { mutableIntStateOf(0) }
    val rotation = remember { Animatable(0f) }

    LaunchedEffect(revealed, cardVersion) {
        if (revealed) rotation.animateTo(180f, tween(450)) else rotation.snapTo(0f)
    }

    fun nextCard() {
        revealed = false
        index += 1
        cardVersion += 1
    }

    BiblosScreen(title = title, onBack = onBack) {
        if (index >= queue.size) {
            FinishedContent(reviewMode = reviewMode, onFinished = onFinished)
        } else {
            val word = queue[index]
            Text(
                "${index + 1} / ${queue.size}",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                color = BiblosColors.Text.copy(alpha = 0.7f),
            )
            Spacer(Modifier.height(10.dp))

            val density = LocalDensity.current.density
            val shape = RoundedCornerShape(22.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .graphicsLayer {
                        rotationY = rotation.value
                        cameraDistance = 14f * density
                    }
                    .shadow(10.dp, shape)
                    .clip(shape)
                    .background(if (rotation.value <= 90f) Color.White else BiblosColors.CardBack)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { if (!revealed) revealed = true },
                contentAlignment = Alignment.Center,
            ) {
                if (rotation.value <= 90f) {
                    CardFront(word = word, language = language, onSpeak = { onSpeak(word) })
                } else {
                    Box(
                        modifier = Modifier.fillMaxSize().graphicsLayer { rotationY = 180f },
                        contentAlignment = Alignment.Center,
                    ) {
                        CardBack(word = word)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            if (!revealed) {
                ActionButton("Sprawdź", BiblosColors.Primary, Modifier.fillMaxWidth()) { revealed = true }
            } else if (!reviewMode) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ActionButton("Nie umiem", BiblosColors.Warning, Modifier.weight(1f)) {
                        val current = queue.removeAt(index)
                        queue.add(current)
                        revealed = false
                        cardVersion += 1
                    }
                    ActionButton("Umiem", BiblosColors.Success, Modifier.weight(1f)) {
                        onLearnMastered(word)
                        nextCard()
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        ActionButton("Nie umiem", BiblosColors.Warning, Modifier.weight(1f)) {
                            onReviewAnswer(word, false)
                            nextCard()
                        }
                        ActionButton("Umiem", BiblosColors.Success, Modifier.weight(1f)) {
                            onReviewAnswer(word, true)
                            nextCard()
                        }
                    }
                    ActionButton("Do archiwum", BiblosColors.Archive, Modifier.fillMaxWidth()) {
                        onArchive(word)
                        nextCard()
                    }
                }
            }
        }
    }
}

@Composable
private fun CardFront(word: Word, language: Language, onSpeak: () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(12.dp)
                .size(48.dp)
                .clip(CircleShape)
                .background(BiblosColors.Primary.copy(alpha = 0.1f))
                .clickable(onClick = onSpeak),
            contentAlignment = Alignment.Center,
        ) {
            Text("🔊", fontSize = 22.sp)
        }
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 20.dp, vertical = 64.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val big = word.text.length <= 14
            Text(
                text = word.text,
                fontSize = when {
                    language == Language.HEBREW && big -> 52.sp
                    big -> 44.sp
                    else -> 30.sp
                },
                lineHeight = if (big) 64.sp else 40.sp,
                textAlign = TextAlign.Center,
                color = Color(0xFF1A1A1A),
            )
            if (word.translit.isNotBlank()) {
                Spacer(Modifier.height(14.dp))
                Text(
                    text = word.translit,
                    fontSize = 22.sp,
                    textAlign = TextAlign.Center,
                    color = BiblosColors.Text.copy(alpha = 0.75f),
                )
            }
            Spacer(Modifier.height(18.dp))
            Text("Stuknij, aby odwrócić", fontSize = 13.sp, color = BiblosColors.Text.copy(alpha = 0.45f))
        }
    }
}

@Composable
private fun CardBack(word: Word) {
    Column(
        modifier = Modifier
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = word.text,
            fontSize = 22.sp,
            textAlign = TextAlign.Center,
            color = BiblosColors.CardBackText.copy(alpha = 0.7f),
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = word.polish,
            fontSize = if (word.polish.length < 60) 24.sp else 18.sp,
            lineHeight = if (word.polish.length < 60) 32.sp else 26.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
            color = BiblosColors.CardBackText,
        )
    }
}

@Composable
private fun FinishedContent(reviewMode: Boolean, onFinished: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("🎉", fontSize = 64.sp)
        Spacer(Modifier.height(12.dp))
        Text(
            if (reviewMode) "Koniec powtórki!" else "Gratulacje!",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = BiblosColors.Primary,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            if (reviewMode) "Wszystkie zaplanowane na dziś słowa są powtórzone."
            else "Lekcja ukończona. Słowa zostały dodane do powtórek i quizu ✨",
            textAlign = TextAlign.Center,
            fontSize = 17.sp,
            color = BiblosColors.Success,
        )
        Spacer(Modifier.height(24.dp))
        ActionButton("OK", BiblosColors.Success, Modifier.fillMaxWidth(0.6f), onClick = onFinished)
    }
}
