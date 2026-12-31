package pl.biblos.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import pl.biblos.app.data.CourseLoader
import pl.biblos.app.data.CourseSession
import pl.biblos.app.data.Language
import pl.biblos.app.data.ProgressRepository
import pl.biblos.app.data.Word
import pl.biblos.app.data.spokenForm
import pl.biblos.app.platform.PlatformBackHandler
import pl.biblos.app.platform.createKeyValueStore
import pl.biblos.app.platform.createSpeaker
import pl.biblos.app.ui.BiblosTheme
import pl.biblos.app.ui.screens.ArchiveScreen
import pl.biblos.app.ui.screens.FlashcardScreen
import pl.biblos.app.ui.screens.HomeScreen
import pl.biblos.app.ui.screens.IntroMenuScreen
import pl.biblos.app.ui.screens.IntroTextScreen
import pl.biblos.app.ui.screens.LanguageScreen
import pl.biblos.app.ui.screens.LessonListScreen
import pl.biblos.app.ui.screens.LetterCardsScreen
import pl.biblos.app.ui.screens.MatchingScreen
import pl.biblos.app.ui.screens.MemoryScreen
import pl.biblos.app.ui.screens.ModeScreen
import pl.biblos.app.ui.screens.PracticeScreen
import pl.biblos.app.ui.screens.QuizMenuScreen
import pl.biblos.app.ui.screens.QuizScreen
import pl.biblos.app.ui.screens.StatsScreen

/** Ekrany aplikacji; nawigacja to prosty stos. */
sealed interface Screen {
    data object Home : Screen
    data object Languages : Screen
    data object Mode : Screen
    data object Lessons : Screen
    data object IntroMenu : Screen
    data object IntroText : Screen
    data object Alphabet : Screen
    data object Vowels : Screen
    data object Practice : Screen
    data class Flashcards(
        val title: String,
        val words: List<Word>,
        val review: Boolean,
        val lessonName: String?,
    ) : Screen
    data object QuizMenu : Screen
    data object Quiz : Screen
    data object Memory : Screen
    data object Matching : Screen
    data object Archive : Screen
    data object Stats : Screen
}

@Composable
fun App() {
    BiblosTheme {
        val repository = remember { ProgressRepository(createKeyValueStore()) }
        val speaker = remember { createSpeaker() }
        val scope = rememberCoroutineScope()
        val stack = remember { mutableStateListOf<Screen>(Screen.Home) }
        val sessions = remember { mutableStateMapOf<Language, CourseSession>() }
        var session by remember { mutableStateOf<CourseSession?>(null) }
        var loading by remember { mutableStateOf(false) }

        fun push(screen: Screen) {
            stack.add(screen)
        }

        fun pop() {
            if (stack.size > 1) stack.removeAt(stack.lastIndex)
        }

        PlatformBackHandler(enabled = stack.size > 1) { pop() }

        val current = session
        when (val screen = stack.last()) {
            Screen.Home -> HomeScreen(
                onStart = { push(Screen.Languages) },
                onResetAll = {
                    repository.resetAll()
                    sessions.clear()
                    session = null
                },
            )

            Screen.Languages -> LanguageScreen(
                loading = loading,
                onSelect = { language ->
                    val existing = sessions[language]
                    if (existing != null) {
                        session = existing
                        push(Screen.Mode)
                    } else if (!loading) {
                        loading = true
                        scope.launch {
                            val course = CourseLoader.load(language)
                            val newSession = CourseSession(course, repository)
                            sessions[language] = newSession
                            session = newSession
                            loading = false
                            push(Screen.Mode)
                        }
                    }
                },
                onBack = ::pop,
            )

            else -> {
                if (current == null) {
                    // Brak wybranego kursu (np. po resecie) – wracamy do wyboru języka.
                    LaunchedEffect(Unit) {
                        stack.clear()
                        stack.add(Screen.Home)
                        stack.add(Screen.Languages)
                    }
                } else {
                    CourseNavigation(
                        screen = screen,
                        session = current,
                        onSpeak = { word ->
                            speaker.speak(word.spokenForm(current.course.language), current.course.ttsLanguage)
                        },
                        push = ::push,
                        pop = ::pop,
                    )
                }
            }
        }
    }
}

@Composable
private fun CourseNavigation(
    screen: Screen,
    session: CourseSession,
    onSpeak: (Word) -> Unit,
    push: (Screen) -> Unit,
    pop: () -> Unit,
) {
    val course = session.course
    when (screen) {
        Screen.Mode -> ModeScreen(
            session = session,
            onLearn = { push(Screen.Lessons) },
            onReview = {
                val due = session.dueItems().map { it.word }.shuffled()
                session.startReviewSession()
                push(Screen.Flashcards("Powtórka – ${due.size} słów", due, review = true, lessonName = null))
            },
            onQuiz = { push(Screen.QuizMenu) },
            onArchive = { push(Screen.Archive) },
            onStats = { push(Screen.Stats) },
            onBack = pop,
        )

        Screen.Lessons -> LessonListScreen(
            session = session,
            onIntro = { push(Screen.IntroMenu) },
            onLesson = { lesson ->
                push(Screen.Flashcards(lesson.name, lesson.words, review = false, lessonName = lesson.name))
            },
            onBack = pop,
        )

        is Screen.Flashcards -> FlashcardScreen(
            header = course.header,
            title = screen.title,
            words = screen.words,
            reviewMode = screen.review,
            language = course.language,
            onSpeak = onSpeak,
            onLearnMastered = { session.learnMastered(it) },
            onReviewAnswer = { word, known -> session.reviewAnswer(word, known) },
            onArchive = { session.archive(it) },
            onFinished = {
                screen.lessonName?.let { session.completeLesson(it) }
                pop()
            },
            onBack = pop,
        )

        Screen.IntroMenu -> IntroMenuScreen(
            course = course,
            onText = { push(Screen.IntroText) },
            onAlphabet = { push(Screen.Alphabet) },
            onVowels = { push(Screen.Vowels) },
            onPractice = { push(Screen.Practice) },
            onBack = pop,
        )

        Screen.IntroText -> IntroTextScreen(course = course, onBack = pop)
        Screen.Alphabet -> LetterCardsScreen(course.header, "Nauka alfabetu", course.alphabet, onBack = pop)
        Screen.Vowels -> LetterCardsScreen(course.header, "Nauka samogłosek", course.vowels, onBack = pop)
        Screen.Practice -> PracticeScreen(course = course, onBack = pop)
        Screen.QuizMenu -> QuizMenuScreen(
            session = session,
            onTest = { push(Screen.Quiz) },
            onMemory = { push(Screen.Memory) },
            onMatching = { push(Screen.Matching) },
            onBack = pop,
        )
        Screen.Memory -> MemoryScreen(session = session, onBack = pop)
        Screen.Matching -> MatchingScreen(session = session, onBack = pop)
        Screen.Quiz -> QuizScreen(session = session, onBack = pop)
        Screen.Archive -> ArchiveScreen(session = session, onBack = pop)
        Screen.Stats -> StatsScreen(session = session, onBack = pop)
        Screen.Home, Screen.Languages -> Unit
    }
}
