package pl.biblos.app.data

import kotlinx.serialization.Serializable

enum class Language { GREEK, HEBREW }

/** Jedno hasło słownika: wyraz w języku oryginalnym, transliteracja i tłumaczenie. */
@Serializable
data class Word(
    val text: String,
    val translit: String = "",
    val polish: String,
) {
    /** Klucz identyfikujący słówko (ten sam wyraz może mieć różne znaczenia). */
    val key: String get() = "$text|$polish"
}

data class Lesson(
    val name: String,
    val number: Int,
    val words: List<Word>,
)

/** Litera alfabetu albo znak samogłoskowy do nauki. */
data class Letter(
    val glyph: String,
    val name: String,
    val pronunciation: String,
)

data class PracticeWord(
    val text: String,
    val translit: String,
    /** Dodatkowe akceptowane zapisy, np. polska fonetyka. */
    val alternatives: List<String> = emptyList(),
)

data class Course(
    val id: String,
    val language: Language,
    val title: String,
    /** Napis w nagłówku ekranów kursu (jak w wersji webowej). */
    val header: String,
    val bookName: String,
    val lessons: List<Lesson>,
    val introTitle: String,
    val introMarkdown: String,
    val alphabet: List<Letter>,
    val vowels: List<Letter>,
    val practice: List<PracticeWord>,
    /** Język syntezatora mowy (BCP-47). */
    val ttsLanguage: String,
) {
    val totalWords: Int get() = lessons.sumOf { it.words.size }
}

@Serializable
data class ReviewItem(
    val word: Word,
    val reps: Int = 0,
    val interval: Int = 1,
    val ease: Double = 2.5,
    /** Dzień (epoch day), od którego słówko jest do powtórki. */
    val due: Long,
)

@Serializable
data class Stats(
    val reviewSessions: Int = 0,
    val quizCorrect: Int = 0,
    val quizTotal: Int = 0,
    val activeDays: Set<Long> = emptySet(),
)

@Serializable
data class CourseProgress(
    val review: List<ReviewItem> = emptyList(),
    val archive: List<Word> = emptyList(),
    val completedLessons: Set<String> = emptySet(),
    val stats: Stats = Stats(),
)
