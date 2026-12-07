package pl.biblos.app.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.biblos.app.data.Language
import pl.biblos.app.data.Word
import pl.biblos.app.ui.ActionButton
import pl.biblos.app.ui.BiblosColors
import pl.biblos.app.ui.BiblosScreen
import pl.biblos.app.ui.biblicalFont

/**
 * Fiszki w dwóch trybach:
 * - nauka lekcji: „Umiem” dodaje słówko do powtórek, „Jeszcze nie umiem” przesuwa je na koniec,
 * - powtórka: „Umiem” / „Nie umiem” planuje kolejną powtórkę, „Do archiwum” usuwa z powtórek.
 */
@Composable
fun FlashcardScreen(
    header: String,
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
    val font = biblicalFont()

    LaunchedEffect(revealed, cardVersion) {
        if (revealed) rotation.animateTo(180f, tween(800, easing = BiblosColors.FlipEasing))
        else rotation.snapTo(0f)
    }

    fun nextCard() {
        revealed = false
        index += 1
        cardVersion += 1
    }

    BiblosScreen(title = header, subtitle = title, onBack = onBack) {
        if (index >= queue.size) {
            FinishedContent(reviewMode = reviewMode, onFinished = onFinished)
        } else {
            val word = queue[index]
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    "${index + 1} / ${queue.size}",
                    color = BiblosColors.Muted,
                    fontSize = 14.sp,
                )
                Spacer(Modifier.height(8.dp))

                val density = LocalDensity.current.density
                val shape = RoundedCornerShape(20.dp)
                val showBack = rotation.value > 90f
                Box(
                    modifier = Modifier
                        .widthIn(max = 420.dp)
                        .fillMaxWidth()
                        .height(300.dp)
                        .graphicsLayer {
                            rotationY = rotation.value
                            cameraDistance = 16f * density
                        }
                        .shadow(14.dp, shape)
                        .clip(shape)
                        .background(if (showBack) BiblosColors.CardBackGradient else SolidColor(Color.White))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { if (!revealed) revealed = true },
                    contentAlignment = Alignment.Center,
                ) {
                    if (!showBack) {
                        CardFront(word = word, language = language, font = font, onSpeak = { onSpeak(word) })
                    } else {
                        Box(
                            modifier = Modifier.fillMaxSize().graphicsLayer { rotationY = 180f },
                            contentAlignment = Alignment.Center,
                        ) {
                            CardBack(word = word)
                        }
                    }
                }

                Spacer(Modifier.height(28.dp))

                if (!revealed) {
                    ActionButton(
                        "SPRAWDŹ",
                        BiblosColors.Primary,
                        Modifier.widthIn(min = 220.dp),
                        brush = BiblosColors.PrimaryButtonGradient,
                        fontSize = 22,
                    ) { revealed = true }
                } else if (!reviewMode) {
                    Column(
                        modifier = Modifier.widthIn(max = 320.dp).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ActionButton("Umiem ✓", BiblosColors.Success, Modifier.fillMaxWidth()) {
                            onLearnMastered(word)
                            nextCard()
                        }
                        ActionButton("Jeszcze nie umiem", BiblosColors.Warning, Modifier.fillMaxWidth()) {
                            val current = queue.removeAt(index)
                            queue.add(current)
                            revealed = false
                            cardVersion += 1
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.widthIn(max = 320.dp).fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        ActionButton("Umiem ✓", BiblosColors.Success, Modifier.fillMaxWidth()) {
                            onReviewAnswer(word, true)
                            nextCard()
                        }
                        ActionButton("Nie umiem", BiblosColors.Warning, Modifier.fillMaxWidth()) {
                            onReviewAnswer(word, false)
                            nextCard()
                        }
                        ActionButton("Do archiwum", BiblosColors.Archive, Modifier.fillMaxWidth()) {
                            onArchive(word)
                            nextCard()
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            ActionButton("Zakończ sesję", BiblosColors.Back, Modifier.fillMaxWidth(), fontSize = 17, onClick = onBack)
        }
    }
}

@Composable
private fun CardFront(word: Word, language: Language, font: FontFamily, onSpeak: () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
                .size(52.dp)
                .clip(CircleShape)
                .clickable(onClick = onSpeak),
            contentAlignment = Alignment.Center,
        ) {
            Text("🔊", fontSize = 30.sp)
        }
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val short = word.text.length <= 12
            Text(
                text = word.text,
                fontFamily = font,
                fontSize = when {
                    language == Language.HEBREW && short -> 64.sp
                    short -> 54.sp
                    word.text.length <= 24 -> 38.sp
                    else -> 28.sp
                },
                lineHeight = if (short) 76.sp else 44.sp,
                textAlign = TextAlign.Center,
                color = BiblosColors.Slate,
            )
            if (word.translit.isNotBlank()) {
                Spacer(Modifier.height(18.dp))
                Text(
                    text = word.translit,
                    fontFamily = font,
                    fontStyle = FontStyle.Italic,
                    fontSize = if (word.translit.length <= 14) 40.sp else 28.sp,
                    lineHeight = 46.sp,
                    textAlign = TextAlign.Center,
                    color = BiblosColors.Greek,
                )
            }
        }
    }
}

@Composable
private fun CardBack(word: Word) {
    val length = word.polish.length
    Column(
        modifier = Modifier
            .heightIn(max = 300.dp)
            .padding(18.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = word.polish,
            fontSize = when {
                length < 30 -> 32.sp
                length < 80 -> 24.sp
                length < 180 -> 19.sp
                else -> 16.sp
            },
            lineHeight = when {
                length < 30 -> 40.sp
                length < 80 -> 32.sp
                length < 180 -> 26.sp
                else -> 22.sp
            },
            fontWeight = FontWeight.Bold,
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
        Text("🎉", fontSize = 72.sp)
        Spacer(Modifier.height(12.dp))
        Text(
            if (reviewMode) "Koniec powtórki!" else "Gratulacje!",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = BiblosColors.Primary,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            if (reviewMode) "Wszystkie zaplanowane na dziś słowa są powtórzone."
            else "Lekcja ukończona",
            textAlign = TextAlign.Center,
            fontSize = 19.sp,
            color = BiblosColors.Text,
        )
        if (!reviewMode) {
            Spacer(Modifier.height(10.dp))
            Text(
                "Słowa zostały dodane do powtórek i quizu ✨",
                textAlign = TextAlign.Center,
                fontSize = 17.sp,
                color = BiblosColors.Success,
            )
        }
        Spacer(Modifier.height(28.dp))
        ActionButton("OK", BiblosColors.Success, Modifier.widthIn(min = 180.dp), onClick = onFinished)
    }
}
