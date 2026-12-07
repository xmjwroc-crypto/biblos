package pl.biblos.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import pl.biblos.app.data.CourseSession
import pl.biblos.app.data.Lesson
import pl.biblos.app.ui.BiblosColors
import pl.biblos.app.ui.BiblosScreen
import pl.biblos.app.ui.CardBox
import pl.biblos.app.ui.Tile

const val QUIZ_MIN_WORDS = 10

@Composable
fun ModeScreen(
    session: CourseSession,
    onLearn: () -> Unit,
    onReview: () -> Unit,
    onQuiz: () -> Unit,
    onArchive: () -> Unit,
    onStats: () -> Unit,
    onBack: () -> Unit,
) {
    val progress = session.progress
    val due = session.dueItems().size
    val total = progress.review.size
    var message by remember { mutableStateOf<String?>(null) }

    BiblosScreen(title = session.course.bookName, onBack = onBack) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Tile("📚", "Nauka nowej lekcji", Modifier.fillMaxWidth(), onClick = onLearn)
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Tile(
                    icon = "🔄",
                    label = "Powtórka",
                    subtitle = "dziś: $due (z $total)",
                    highlighted = due > 0,
                    modifier = Modifier.weight(1f),
                ) {
                    if (due == 0) message = "Brak słów do powtórki dziś! Wróć jutro. 🎉" else onReview()
                }
                Tile(
                    icon = "❓",
                    label = "Quiz",
                    subtitle = if (total < QUIZ_MIN_WORDS) "min. $QUIZ_MIN_WORDS słów" else "10 pytań",
                    enabled = total >= QUIZ_MIN_WORDS,
                    modifier = Modifier.weight(1f),
                    onClick = onQuiz,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Tile(
                    icon = "📦",
                    label = "Archiwum",
                    subtitle = "${progress.archive.size} słów",
                    modifier = Modifier.weight(1f),
                    onClick = onArchive,
                )
                Tile("📊", "Statystyki", Modifier.weight(1f), onClick = onStats)
            }
            Spacer(Modifier.height(4.dp))
            CardBox(Modifier.fillMaxWidth()) {
                Text(
                    "Słowa do powtórki dziś: $due ✨",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    fontSize = 17.sp,
                    color = BiblosColors.Primary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }

    message?.let {
        AlertDialog(
            onDismissRequest = { message = null },
            text = { Text(it) },
            confirmButton = { TextButton(onClick = { message = null }) { Text("OK") } },
        )
    }
}

@Composable
fun LessonListScreen(
    session: CourseSession,
    onIntro: () -> Unit,
    onLesson: (Lesson) -> Unit,
    onBack: () -> Unit,
) {
    val completed = session.progress.completedLessons
    BiblosScreen(title = "Nauka – ${session.course.title}", onBack = onBack) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 140.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Tile(
                    icon = "📖",
                    label = session.course.introTitle,
                    highlighted = true,
                    onClick = onIntro,
                )
            }
            items(session.course.lessons, key = { it.name }) { lesson ->
                val done = lesson.name in completed
                Tile(
                    icon = if (done) "✅" else "📘",
                    label = lesson.name,
                    subtitle = "${lesson.words.size} słów",
                    onClick = { onLesson(lesson) },
                )
            }
        }
    }
}
