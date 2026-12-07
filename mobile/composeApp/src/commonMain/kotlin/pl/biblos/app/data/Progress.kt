package pl.biblos.app.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.serialization.json.Json
import pl.biblos.app.platform.KeyValueStore
import pl.biblos.app.platform.currentEpochDay

private const val KEY_PREFIX = "biblos."

/** Zapis i odczyt postępów nauki dla każdego kursu osobno. */
class ProgressRepository(private val store: KeyValueStore) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private fun key(courseId: String) = "${KEY_PREFIX}progress.$courseId"

    fun load(courseId: String): CourseProgress {
        val raw = store.getString(key(courseId)) ?: return CourseProgress()
        return runCatching { json.decodeFromString(CourseProgress.serializer(), raw) }
            .getOrElse { CourseProgress() }
    }

    fun save(courseId: String, progress: CourseProgress) {
        store.putString(key(courseId), json.encodeToString(CourseProgress.serializer(), progress))
    }

    fun resetAll() {
        store.removeAll(KEY_PREFIX)
    }
}

/** Stan nauki jednego kursu: powtórki, archiwum, ukończone lekcje i statystyki. */
class CourseSession(
    val course: Course,
    private val repository: ProgressRepository,
) {
    var progress by mutableStateOf(repository.load(course.id))
        private set

    fun today(): Long = currentEpochDay()

    private fun update(change: (CourseProgress) -> CourseProgress) {
        progress = change(progress)
        repository.save(course.id, progress)
    }

    fun dueItems(): List<ReviewItem> {
        val today = today()
        return progress.review.filter { it.due <= today }
    }

    fun markActiveToday() {
        val today = today()
        if (today in progress.stats.activeDays) return
        update { it.copy(stats = it.stats.copy(activeDays = it.stats.activeDays + today)) }
    }

    /** „Umiem” podczas nauki lekcji: słówko trafia do powtórek. */
    fun learnMastered(word: Word) {
        val today = today()
        update { p ->
            val existing = p.review.firstOrNull { it.word.key == word.key }
                ?: ReviewItem(word = word, due = today)
            val scheduled = Srs.schedule(existing, quality = 5, today = today)
            p.copy(review = p.review.filterNot { it.word.key == word.key } + scheduled)
        }
        markActiveToday()
    }

    fun completeLesson(lessonName: String) {
        update { it.copy(completedLessons = it.completedLessons + lessonName) }
    }

    fun startReviewSession() {
        update { it.copy(stats = it.stats.copy(reviewSessions = it.stats.reviewSessions + 1)) }
        markActiveToday()
    }

    fun reviewAnswer(word: Word, known: Boolean) {
        val today = today()
        val quality = if (known) 4 else 2
        update { p ->
            p.copy(review = p.review.map {
                if (it.word.key == word.key) Srs.schedule(it, quality, today) else it
            })
        }
    }

    fun archive(word: Word) {
        update { p ->
            p.copy(
                review = p.review.filterNot { it.word.key == word.key },
                archive = if (p.archive.any { it.key == word.key }) p.archive else p.archive + word,
            )
        }
    }

    fun restore(word: Word) {
        val today = today()
        update { p ->
            p.copy(
                archive = p.archive.filterNot { it.key == word.key },
                review = if (p.review.any { it.word.key == word.key }) p.review
                else p.review + ReviewItem(word = word, due = today),
            )
        }
    }

    fun recordQuiz(correct: Int, total: Int) {
        update {
            it.copy(
                stats = it.stats.copy(
                    quizCorrect = it.stats.quizCorrect + correct,
                    quizTotal = it.stats.quizTotal + total,
                )
            )
        }
        markActiveToday()
    }
}
