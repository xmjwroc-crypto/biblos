package pl.biblos.app.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import pl.biblos.app.data.CourseSession
import pl.biblos.app.data.GamePair
import pl.biblos.app.data.Games
import pl.biblos.app.ui.ActionButton
import pl.biblos.app.ui.BiblosColors
import pl.biblos.app.ui.BiblosScreen
import pl.biblos.app.ui.Tile
import pl.biblos.app.ui.biblicalFont

private const val MEMORY_EASY_PAIRS = 4
private const val MEMORY_HARD_PAIRS = 6
private const val MATCH_WORDS = 10
private const val MATCH_PAIRS_PER_ROUND = 5

private val gap = 8.dp
private val memoryCardMinHeight = 64.dp
private val matchCardMinHeight = 56.dp

/** Wybór rodzaju quizu. */
@Composable
fun QuizMenuScreen(
    session: CourseSession,
    onTest: () -> Unit,
    onMemory: () -> Unit,
    onMatching: () -> Unit,
    onBack: () -> Unit,
) {
    BiblosScreen(title = session.course.header, subtitle = "Quiz", onBack = onBack) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Tile("❓", "Test wyboru", Modifier.fillMaxWidth(), subtitle = "10 pytań, 4 odpowiedzi", onClick = onTest)
            Tile("🃏", "Pamięć", Modifier.fillMaxWidth(), subtitle = "odkrywaj karty i szukaj par", onClick = onMemory)
            Tile("🔗", "Połącz pary", Modifier.fillMaxWidth(), subtitle = "dopasuj słówka do tłumaczeń", onClick = onMatching)
        }
    }
}

// ---------------------------------------------------------------- Pamięć

private data class MemoryCard(val pair: GamePair, val biblical: Boolean) {
    val text: String get() = if (biblical) pair.front else pair.back
}

@Composable
fun MemoryScreen(
    session: CourseSession,
    onBack: () -> Unit,
) {
    var pairCount by remember { mutableIntStateOf(0) }
    var game by remember { mutableIntStateOf(0) }

    BiblosScreen(title = session.course.header, subtitle = "Pamięć", onBack = onBack) {
        if (pairCount == 0) {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Tile("🌱", "Łatwa", Modifier.fillMaxWidth(), subtitle = "$MEMORY_EASY_PAIRS pary") {
                    pairCount = MEMORY_EASY_PAIRS
                }
                Tile("🔥", "Trudna", Modifier.fillMaxWidth(), subtitle = "$MEMORY_HARD_PAIRS par") {
                    pairCount = MEMORY_HARD_PAIRS
                }
            }
        } else {
            key(game) {
                MemoryBoard(session, pairCount, onAgain = { game += 1 }, onBack = onBack)
            }
        }
    }
}

@Composable
private fun ColumnScope.MemoryBoard(
    session: CourseSession,
    pairCount: Int,
    onAgain: () -> Unit,
    onBack: () -> Unit,
) {
    val cards = remember {
        Games.pickPairs(session.progress.review.map { it.word }, session.course.language, pairCount)
            .flatMap { listOf(MemoryCard(it, biblical = true), MemoryCard(it, biblical = false)) }
            .shuffled()
    }
    val columns = if (cards.size % 3 == 0) 3 else 2
    val totalPairs = cards.size / 2

    var first by remember { mutableStateOf<Int?>(null) }
    var second by remember { mutableStateOf<Int?>(null) }
    var matched by remember { mutableStateOf(emptySet<GamePair>()) }
    var moves by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }

    // Odkryte dwie karty: para zostaje na stole, inne po chwili się zakrywają.
    LaunchedEffect(first, second) {
        val a = first
        val b = second
        if (a != null && b != null) {
            val isPair = cards[a].pair == cards[b].pair
            delay(if (isPair) 900 else 1600)
            first = null
            second = null
        }
    }
    LaunchedEffect(matched) {
        if (matched.size == totalPairs) {
            session.markActiveToday()
            delay(1100)
            finished = true
        }
    }

    fun onCard(index: Int) {
        if (cards[index].pair in matched || index == first && second == null) return
        val open = first
        if (open == null || second != null) {
            // Nowy ruch; niedopasowane karty zakrywają się od razu, bez czekania.
            first = index
            second = null
        } else {
            second = index
            moves += 1
            if (cards[open].pair == cards[index].pair) matched = matched + cards[index].pair
        }
    }

    if (finished) {
        GameResult("Pary: $totalPairs, ruchy: $moves", onAgain, onBack)
        return
    }

    Text(
        "Pary: ${matched.size} / $totalPairs   •   Ruchy: $moves",
        fontSize = 15.sp,
        color = BiblosColors.Text.copy(alpha = 0.7f),
    )
    Spacer(Modifier.height(10.dp))
    CardGrid(rows = cards.indices.chunked(columns), minHeight = memoryCardMinHeight) { row, height, width ->
        val cardWidth = (width - gap * (columns - 1)) / columns
        row.forEach { index ->
            MemoryCardView(
                card = cards[index],
                open = index == first || index == second || cards[index].pair in matched,
                matched = cards[index].pair in matched,
                width = cardWidth,
                height = height,
                onClick = { onCard(index) },
            )
        }
    }
    Spacer(Modifier.height(10.dp))
    OpenCardsPanel(listOfNotNull(first, second).map { cards[it] })
}

/** Powiększenie odkrytych kart: na małym ekranie tekst na samej karcie bywa drobny. */
@Composable
private fun OpenCardsPanel(open: List<MemoryCard>) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(92.dp)
            .clip(shape)
            .background(Color(0xFFF0F9FF))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (open.isEmpty()) {
            Text("Odkryj dwie karty", fontSize = 16.sp, color = BiblosColors.Muted)
        }
        open.forEach { card ->
            Text(
                card.text,
                fontSize = if (card.biblical) 26.sp else 18.sp,
                lineHeight = if (card.biblical) 38.sp else 24.sp,
                fontFamily = if (card.biblical) biblicalFont() else null,
                color = BiblosColors.Text,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun MemoryCardView(
    card: MemoryCard,
    open: Boolean,
    matched: Boolean,
    width: Dp,
    height: Dp,
    onClick: () -> Unit,
) {
    val rotation by animateFloatAsState(if (open) 180f else 0f, tween(300))
    val faceVisible = rotation > 90f
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .shadow(4.dp, shape)
            .clip(shape)
            .background(
                when {
                    !faceVisible -> BiblosColors.PrimaryButtonGradient
                    matched -> SolidColor(Color(0xFFDCFCE7))
                    else -> BiblosColors.CardBackGradient
                }
            )
            .border(
                2.dp,
                when {
                    !faceVisible -> Color.White.copy(alpha = 0.6f)
                    matched -> BiblosColors.Success
                    else -> BiblosColors.Accent
                },
                shape,
            )
            .clickable(enabled = !matched, onClick = onClick)
            .padding(5.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (faceVisible) {
            // Druga strona karty jest obrócona, więc tekst trzeba odwrócić z powrotem.
            Box(Modifier.graphicsLayer { rotationY = 180f }) {
                GameCardText(card.text, card.biblical, width - 14.dp, BiblosColors.Text)
            }
        } else {
            Text("✦", fontSize = 26.sp, color = Color.White.copy(alpha = 0.85f))
        }
    }
}

// ---------------------------------------------------------------- Połącz pary

@Composable
fun MatchingScreen(
    session: CourseSession,
    onBack: () -> Unit,
) {
    var game by remember { mutableIntStateOf(0) }
    BiblosScreen(title = session.course.header, subtitle = "Połącz pary", onBack = onBack) {
        key(game) {
            MatchingGame(session, onAgain = { game += 1 }, onBack = onBack)
        }
    }
}

@Composable
private fun ColumnScope.MatchingGame(
    session: CourseSession,
    onAgain: () -> Unit,
    onBack: () -> Unit,
) {
    val rounds = remember {
        val pool = session.progress.review.map { it.word }
        Games.rounds(Games.pickPairs(pool, session.course.language, MATCH_WORDS), MATCH_PAIRS_PER_ROUND)
    }
    val total = rounds.sumOf { it.size }
    var round by remember { mutableIntStateOf(0) }
    var mistaken by remember { mutableStateOf(emptySet<GamePair>()) }
    val finished = round >= rounds.size

    LaunchedEffect(finished) {
        if (finished && total > 0) session.recordQuiz(total - mistaken.size, total)
    }

    if (finished) {
        GameResult("Bez pomyłki: ${total - mistaken.size} / $total", onAgain, onBack)
        return
    }

    Text(
        "Runda ${round + 1} / ${rounds.size}",
        fontSize = 15.sp,
        color = BiblosColors.Text.copy(alpha = 0.7f),
    )
    Spacer(Modifier.height(10.dp))
    key(round) {
        MatchingRound(
            pairs = rounds[round],
            onMistake = { mistaken = mistaken + it },
            onDone = { round += 1 },
        )
    }
}

@Composable
private fun ColumnScope.MatchingRound(
    pairs: List<GamePair>,
    onMistake: (GamePair) -> Unit,
    onDone: () -> Unit,
) {
    val right = remember { pairs.shuffled() }
    var selectedLeft by remember { mutableStateOf<GamePair?>(null) }
    var selectedRight by remember { mutableStateOf<GamePair?>(null) }
    var matched by remember { mutableStateOf(emptySet<GamePair>()) }
    val wrong = selectedLeft != null && selectedRight != null

    // Zła para miga na czerwono, po czym można wybierać dalej.
    LaunchedEffect(wrong) {
        if (wrong) {
            delay(800)
            selectedLeft = null
            selectedRight = null
        }
    }
    LaunchedEffect(matched) {
        if (matched.size == pairs.size) {
            delay(900)
            onDone()
        }
    }

    fun check() {
        val l = selectedLeft ?: return
        val r = selectedRight ?: return
        if (l == r) {
            matched = matched + l
            selectedLeft = null
            selectedRight = null
        } else {
            onMistake(l)
        }
    }

    CardGrid(rows = pairs.indices.toList(), minHeight = matchCardMinHeight) { row, height, width ->
        val leftWidth = (width - gap) * 0.45f
        val rightWidth = width - gap - leftWidth
        val leftPair = pairs[row]
        val rightPair = right[row]
        MatchCard(
            leftPair.front, true, leftWidth, height,
            state = matchState(leftPair in matched, leftPair == selectedLeft, wrong),
            enabled = !wrong && leftPair !in matched,
        ) {
            selectedLeft = if (selectedLeft == leftPair) null else leftPair
            check()
        }
        MatchCard(
            rightPair.back, false, rightWidth, height,
            state = matchState(rightPair in matched, rightPair == selectedRight, wrong),
            enabled = !wrong && rightPair !in matched,
        ) {
            selectedRight = if (selectedRight == rightPair) null else rightPair
            check()
        }
    }
}

private enum class MatchState { Idle, Selected, Wrong, Matched }

private fun matchState(matched: Boolean, selected: Boolean, wrong: Boolean): MatchState = when {
    matched -> MatchState.Matched
    selected && wrong -> MatchState.Wrong
    selected -> MatchState.Selected
    else -> MatchState.Idle
}

@Composable
private fun MatchCard(
    text: String,
    biblical: Boolean,
    width: Dp,
    height: Dp,
    state: MatchState,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(14.dp)
    val background: Brush = when (state) {
        MatchState.Idle -> BiblosColors.TileGradient
        MatchState.Selected -> BiblosColors.CardBackGradient
        MatchState.Wrong -> SolidColor(BiblosColors.Danger)
        MatchState.Matched -> SolidColor(Color(0xFFDCFCE7))
    }
    val border = when (state) {
        MatchState.Idle -> Color(0xFFE0F2FE)
        MatchState.Selected -> BiblosColors.Accent
        MatchState.Wrong -> BiblosColors.Danger
        MatchState.Matched -> BiblosColors.Success
    }
    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .shadow(if (state == MatchState.Matched) 0.dp else 4.dp, shape)
            .clip(shape)
            .background(background)
            .border(2.dp, border, shape)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(6.dp),
        contentAlignment = Alignment.Center,
    ) {
        GameCardText(text, biblical, width - 16.dp, if (state == MatchState.Wrong) Color.White else BiblosColors.Text)
    }
}

// ---------------------------------------------------------------- Wspólne

/**
 * Rzędy kart wypełniające wolną wysokość. Gdy ekran jest za niski,
 * karty zachowują wysokość [minHeight], a planszę można przewijać.
 */
@Composable
private fun <T> ColumnScope.CardGrid(
    rows: List<T>,
    minHeight: Dp,
    rowContent: @Composable (row: T, height: Dp, width: Dp) -> Unit,
) {
    BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
        val width = maxWidth
        val fitted = (maxHeight - gap * rows.size) / rows.size.coerceAtLeast(1)
        val height = fitted.coerceIn(minHeight, 130.dp)
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(gap),
        ) {
            rows.forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    rowContent(row, height, width)
                }
            }
        }
    }
}

/** Tekst na karcie, zmniejszony tak, żeby najdłuższe słowo nie łamało się w środku. */
@Composable
private fun GameCardText(text: String, biblical: Boolean, width: Dp, color: Color) {
    val size = fittingFontSize(text, width, if (biblical) 26f else 16f)
    Text(
        text,
        fontSize = size,
        lineHeight = size * (if (biblical) 1.4f else 1.2f),
        fontFamily = if (biblical) biblicalFont() else null,
        fontWeight = if (biblical) FontWeight.Normal else FontWeight.Medium,
        color = color,
        textAlign = TextAlign.Center,
        maxLines = if (biblical) 2 else 4,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun fittingFontSize(text: String, width: Dp, max: Float): TextUnit {
    // Liczymy same litery: hebrajskie samogłoski są znakami, ale nie zajmują szerokości.
    val longest = text.split(' ').maxOf { part -> part.count { it.isLetterOrDigit() } }.coerceAtLeast(1)
    val fontScale = LocalDensity.current.fontScale
    return (width.value / (longest * 0.6f) / fontScale).coerceIn(9f, max).sp
}

@Composable
private fun ColumnScope.GameResult(
    summary: String,
    onAgain: () -> Unit,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("🎉", fontSize = 64.sp)
        Spacer(Modifier.height(12.dp))
        Text("Brawo!", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = BiblosColors.Primary)
        Spacer(Modifier.height(8.dp))
        Text(summary, fontSize = 20.sp, color = BiblosColors.Text, textAlign = TextAlign.Center)
        Spacer(Modifier.height(24.dp))
        ActionButton("Jeszcze raz", BiblosColors.Success, Modifier.fillMaxWidth(0.6f), onClick = onAgain)
        Spacer(Modifier.height(12.dp))
        ActionButton("Powrót", BiblosColors.Primary, Modifier.fillMaxWidth(0.6f), onClick = onBack)
    }
}
