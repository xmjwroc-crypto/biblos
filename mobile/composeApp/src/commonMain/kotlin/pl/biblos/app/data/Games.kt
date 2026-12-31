package pl.biblos.app.data

/** Para do gier słownych: [front] to wyraz biblijny, [back] to skrócone tłumaczenie. */
data class GamePair(
    val word: Word,
    val front: String,
    val back: String,
)

/** Przygotowanie słówek do gier „Pamięć” i „Połącz pary”. */
object Games {
    /** Najdłuższy opis, który ma się zmieścić na małej karcie. */
    private const val MAX_LABEL = 28

    private val innerParentheses = Regex("""\([^()]*\)""")
    private val brackets = Regex("""\[[^\[\]]*]""")
    private val spaces = Regex("""\s+""")

    /** Uwagi o składni dopisane do tłumaczenia, np. „łączy się z G”. */
    private val syntaxNote = Regex("""\s+(może |mogą |najczęściej |też |także )*(łączy|łączyć|łączą) się( z .*)?$""")

    /** Etykiety gramatyczne na początku znaczenia, np. „przymiotnik:” albo „zaimek osobowy 1 os. sing.”. */
    private val grammarLabels = listOf(
        Regex(
            """^(czasownik|przymiotnik|przysłówek|przyimek|rzeczownik|spójnik|zaimek|partykuła|wykrzyknik|okrzyk|liczebnik|imię|imiesłów|nazwa|wyrażenie|superlativus|comparativus|jako|jak wyżej|z sufiksem|tytuł)( [^:;,]*)?:\s*""",
            RegexOption.IGNORE_CASE,
        ),
        Regex("""^zaimek osobowy \d os\. (sing|plur)\.\s*"""),
        Regex("""^liczebnik( główny)?( nieodmienny)?\s+"""),
        Regex("""^partykuła przecząca\s+"""),
        Regex("""^(trans|intrans|act|med|pass)\.\s+"""),
    )

    /** Wyraz bez form gramatycznych, np. „λόγος, -ου, ὁ” → „λόγος”. */
    fun shortText(word: Word, language: Language): String {
        val base = when (language) {
            Language.GREEK -> word.text.split(',', '(', ';', '/', '=').first().substringBefore(" lub ")
            Language.HEBREW -> word.text.substringBefore('/')
        }
        return base.replace("[", "").replace("]", "").trim().ifEmpty { word.text }
    }

    /** Znaczenia bez nawiasów, etykiet gramatycznych i uwag o składni. */
    fun meanings(polish: String): List<String> {
        var text = polish.replace(brackets, " ")
        while (innerParentheses.containsMatchIn(text)) text = text.replace(innerParentheses, " ")
        return text.split(';')
            .map { part ->
                grammarLabels.fold(part.replace(spaces, " ").trim()) { text, label -> text.replace(label, "") }
            }
            .flatMap { it.replace(syntaxNote, "").split(',') }
            .map { it.replace(spaces, " ").trim(' ', '.', ':', '–', '-') }
            .filter { it.isNotEmpty() }
            .distinct()
    }

    /**
     * Krótkie tłumaczenie na kartę: pierwsze znaczenia, które się na niej mieszczą.
     * Null, gdy hasło ma tylko długi opis (np. użycia partykuły) i nie nadaje się do gry.
     */
    fun shortPolish(polish: String): String? {
        val all = meanings(polish)
        var label = all.firstOrNull()?.takeIf { it.length <= MAX_LABEL } ?: return null
        for (next in all.drop(1).take(2)) {
            if (label.length + 2 + next.length > MAX_LABEL) break
            label += ", $next"
        }
        return label
    }

    /**
     * Losuje najwyżej [count] par. Pomija słówka o wspólnym znaczeniu (np. dwa wyrazy „mówić”),
     * żeby każda karta miała dokładnie jedną poprawną parę.
     */
    fun pickPairs(pool: List<Word>, language: Language, count: Int): List<GamePair> {
        val usedFronts = mutableSetOf<String>()
        val usedMeanings = mutableSetOf<String>()
        val pairs = mutableListOf<GamePair>()
        for (word in pool.shuffled()) {
            if (pairs.size == count) break
            val front = shortText(word, language)
            val back = shortPolish(word.polish) ?: continue
            val wordMeanings = meanings(word.polish).map { it.lowercase() } + back.lowercase()
            if (front in usedFronts || wordMeanings.any { it in usedMeanings }) continue
            usedFronts += front
            usedMeanings += wordMeanings
            pairs += GamePair(word, front, back)
        }
        return pairs
    }

    /** Dzieli pary na możliwie równe rundy, najwyżej po [perRound] par. */
    fun rounds(pairs: List<GamePair>, perRound: Int): List<List<GamePair>> {
        if (pairs.isEmpty()) return emptyList()
        val count = (pairs.size + perRound - 1) / perRound
        return pairs.chunked((pairs.size + count - 1) / count)
    }
}
