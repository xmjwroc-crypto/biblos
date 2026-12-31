package pl.biblos.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import pl.biblos.app.data.CourseSession
import pl.biblos.app.data.Word
import pl.biblos.app.ui.ActionButton
import pl.biblos.app.ui.BiblosColors
import pl.biblos.app.ui.BiblosScreen
import pl.biblos.app.ui.CardBox
import pl.biblos.app.ui.GradientProgressBar
import pl.biblos.app.ui.biblicalFont

private const val QUIZ_QUESTIONS = 10

private data class QuizQuestion(val word: Word, val options: List<String>)

@Composable
fun QuizScreen(
    session: CourseSession,
    onBack: () -> Unit,
) {
    val questions = remember {
        val pool = session.progress.review.map { it.word }
        pool.shuffled().take(QUIZ_QUESTIONS).map { word ->
            val distractors = pool.asSequence()
                .map { it.polish }
                .filter { it != word.polish }
                .distinct()
                .toList()
                .shuffled()
                .take(3)
            QuizQuestion(word, (distractors + word.polish).shuffled())
        }
    }
    var index by remember { mutableIntStateOf(0) }
    var correct by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<String?>(null) }
    var recorded by remember { mutableStateOf(false) }

    LaunchedEffect(selected) {
        if (selected != null) {
            delay(1800)
            selected = null
            index += 1
        }
    }

    val finished = index >= questions.size
    LaunchedEffect(finished) {
        if (finished && !recorded && questions.isNotEmpty()) {
            recorded = true
            session.recordQuiz(correct, questions.size)
        }
    }

    BiblosScreen(title = session.course.header, subtitle = "Test wyboru", onBack = onBack) {
        if (finished) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text("🎉", fontSize = 64.sp)
                Spacer(Modifier.height(12.dp))
                Text("Zakończono!", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = BiblosColors.Primary)
                Spacer(Modifier.height(8.dp))
                Text("Poprawnych: $correct / ${questions.size}", fontSize = 20.sp, color = BiblosColors.Text)
                Spacer(Modifier.height(24.dp))
                ActionButton("Powrót", BiblosColors.Primary, Modifier.fillMaxWidth(0.6f), onClick = onBack)
            }
        } else {
            val question = questions[index]
            Text(
                "Pytanie ${index + 1} / ${questions.size}",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                color = BiblosColors.Text.copy(alpha = 0.7f),
            )
            Spacer(Modifier.height(12.dp))
            Text(
                question.word.text,
                modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
                textAlign = TextAlign.Center,
                fontFamily = biblicalFont(),
                fontSize = if (question.word.text.length <= 14) 56.sp else 32.sp,
                lineHeight = 66.sp,
                color = BiblosColors.Text,
            )
            Spacer(Modifier.height(16.dp))
            Column(
                modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                question.options.forEach { option ->
                    val answered = selected != null
                    val isCorrect = option == question.word.polish
                    val background = when {
                        answered && isCorrect -> BiblosColors.Success
                        answered && option == selected -> BiblosColors.Danger
                        else -> Color.White
                    }
                    val borderColor = when {
                        answered && (isCorrect || option == selected) -> Color.Transparent
                        else -> Color(0xFFE0F2FE)
                    }
                    val textColor = if (answered && (isCorrect || option == selected)) Color.White else BiblosColors.Text
                    val shape = RoundedCornerShape(16.dp)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(5.dp, shape)
                            .clip(shape)
                            .background(background)
                            .border(2.dp, borderColor, shape)
                            .clickable(enabled = !answered) {
                                selected = option
                                if (isCorrect) correct += 1
                            }
                            .padding(16.dp),
                    ) {
                        Text(option, fontSize = 17.sp, color = textColor, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}

@Composable
fun ArchiveScreen(
    session: CourseSession,
    onBack: () -> Unit,
) {
    val archive = session.progress.archive.sortedBy { it.text }
    BiblosScreen(title = session.course.header, subtitle = "Archiwum", onBack = onBack) {
        if (archive.isEmpty()) {
            Text(
                "Brak słów w archiwum",
                modifier = Modifier.fillMaxWidth().padding(top = 32.dp),
                textAlign = TextAlign.Center,
                color = BiblosColors.Text.copy(alpha = 0.6f),
                fontSize = 17.sp,
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(archive, key = { it.key }) { word ->
                    CardBox(Modifier.fillMaxWidth()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(word.text, fontSize = 30.sp, fontFamily = biblicalFont(), color = BiblosColors.Text)
                                if (word.translit.isNotBlank()) {
                                    Text(word.translit, fontSize = 15.sp, color = BiblosColors.Text.copy(alpha = 0.6f))
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(word.polish, fontSize = 15.sp, color = BiblosColors.Text)
                            }
                            ActionButton("Przywróć", BiblosColors.Success, Modifier.padding(start = 8.dp)) {
                                session.restore(word)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatsScreen(
    session: CourseSession,
    onBack: () -> Unit,
) {
    LaunchedEffect(Unit) { session.markActiveToday() }
    val course = session.course
    val progress = session.progress
    val stats = progress.stats
    val totalWords = course.totalWords
    val inReview = progress.review.size
    val percent = if (totalWords == 0) 0 else (inReview * 100 / totalWords)
    val quizText = if (stats.quizTotal == 0) "Brak"
    else "${stats.quizCorrect} / ${stats.quizTotal} (${stats.quizCorrect * 100 / stats.quizTotal}%)"

    BiblosScreen(title = session.course.header, subtitle = "Statystyki", onBack = onBack) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CardBox(Modifier.fillMaxWidth()) {
                Text("Postęp kursu: $percent%", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = BiblosColors.Primary)
                Spacer(Modifier.height(10.dp))
                GradientProgressBar(percent / 100f, Modifier.fillMaxWidth())
            }
            StatRow("Wszystkie słowa w podręczniku", totalWords.toString())
            StatRow("Ukończone lekcje", "${progress.completedLessons.size} / ${course.lessons.size}")
            StatRow("Słowa w powtórkach", inReview.toString())
            StatRow("Słowa w archiwum", progress.archive.size.toString())
            StatRow("Sesje powtórek", stats.reviewSessions.toString())
            StatRow("Quiz – poprawne odpowiedzi", quizText)
            StatRow("Dni aktywności", stats.activeDays.size.toString())
        }
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    CardBox(Modifier.fillMaxWidth()) {
        Text(
            value,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            fontSize = 34.sp,
            fontWeight = FontWeight.Bold,
            color = BiblosColors.Accent,
        )
        Text(
            label,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            fontSize = 16.sp,
            color = BiblosColors.Muted,
        )
    }
}
