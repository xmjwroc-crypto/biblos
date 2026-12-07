package pl.biblos.app.data

/** Stałe treści kursów: alfabety, samogłoski i słowa do ćwiczeń transliteracji. */
object CourseContent {

    val greekAlphabet = listOf(
        Letter("Α α", "alfa", "a"),
        Letter("Β β", "beta", "b"),
        Letter("Γ γ", "gamma", "g (przed κ, χ, γ, ξ – nosowe n)"),
        Letter("Δ δ", "delta", "d"),
        Letter("Ε ε", "epsilon", "e (krótkie)"),
        Letter("Ζ ζ", "dzeta", "z"),
        Letter("Η η", "eta", "ē (długie e)"),
        Letter("Θ θ", "theta", "th"),
        Letter("Ι ι", "jota", "i"),
        Letter("Κ κ", "kappa", "k"),
        Letter("Λ λ", "lambda", "l"),
        Letter("Μ μ", "mi", "m"),
        Letter("Ν ν", "ni", "n"),
        Letter("Ξ ξ", "ksi", "ks"),
        Letter("Ο ο", "omikron", "o (krótkie)"),
        Letter("Π π", "pi", "p"),
        Letter("Ρ ρ", "rho", "r"),
        Letter("Σ σ ς", "sigma", "s (ς na końcu wyrazu)"),
        Letter("Τ τ", "tau", "t"),
        Letter("Υ υ", "ypsilon", "y / u"),
        Letter("Φ φ", "phi", "ph"),
        Letter("Χ χ", "chi", "ch"),
        Letter("Ψ ψ", "psi", "ps"),
        Letter("Ω ω", "omega", "ō (długie o)"),
    )

    val greekPractice = listOf(
        PracticeWord("θεός", "theos"),
        PracticeWord("λόγος", "logos"),
        PracticeWord("κύριος", "kyrios"),
        PracticeWord("ἄγγελος", "angelos"),
        PracticeWord("ἀδελφός", "adelphos"),
        PracticeWord("Ἰησοῦς", "Iēsous"),
        PracticeWord("Χριστός", "Christos"),
        PracticeWord("πνεῦμα", "pneuma"),
        PracticeWord("ἐκκλησία", "ekklēsia"),
        PracticeWord("βασιλεία", "basileia"),
        PracticeWord("ἅγιος", "hagios"),
        PracticeWord("ἀγάπη", "agapē"),
        PracticeWord("νόμος", "nomos"),
        PracticeWord("οὐρανός", "ouranos"),
        PracticeWord("ἄνθρωπος", "anthrōpos"),
    )

    val hebrewAlphabet = listOf(
        Letter("א", "alef", "niema (zwarcie krtaniowe)"),
        Letter("בּ ב", "bet", "b / w"),
        Letter("ג", "gimel", "g"),
        Letter("ד", "dalet", "d"),
        Letter("ה", "he", "h"),
        Letter("ו", "waw", "w"),
        Letter("ז", "zajin", "z"),
        Letter("ח", "chet", "ch gardłowe"),
        Letter("ט", "tet", "t"),
        Letter("י", "jod", "j"),
        Letter("כּ כ ך", "kaf", "k / ch"),
        Letter("ל", "lamed", "l"),
        Letter("מ ם", "mem", "m"),
        Letter("נ ן", "nun", "n"),
        Letter("ס", "samech", "s"),
        Letter("ע", "ajin", "niema (głęboki dźwięk gardłowy)"),
        Letter("פּ פ ף", "pe", "p / f"),
        Letter("צ ץ", "cade", "c"),
        Letter("ק", "qof", "k głębokie"),
        Letter("ר", "resz", "r"),
        Letter("שׁ", "szin", "sz"),
        Letter("שׂ", "sin", "s"),
        Letter("ת", "taw", "t"),
    )

    val hebrewVowels = listOf(
        Letter("בַ", "patach", "a"),
        Letter("בָ", "qamec", "ā (czasem o)"),
        Letter("בֵ", "cere", "ē"),
        Letter("בֶ", "segol", "e"),
        Letter("בִ", "chireq", "i"),
        Letter("בִי", "chireq jod", "î"),
        Letter("בֹ", "cholem", "ō"),
        Letter("בוֹ", "cholem waw", "ô"),
        Letter("בֻ", "qibbuc", "u"),
        Letter("בוּ", "szureq", "û"),
        Letter("בְ", "szewa", "ə (krótkie e) albo nieme"),
        Letter("חֲ", "chatef patach", "ă"),
        Letter("אֱ", "chatef segol", "ĕ"),
        Letter("חֳ", "chatef qamec", "ŏ"),
    )

    val hebrewPractice = listOf(
        PracticeWord("שָׁלוֹם", "šālôm", listOf("szalom", "shalom", "salom")),
        PracticeWord("אָדָם", "’ādām", listOf("adam")),
        PracticeWord("בַּיִת", "bayit", listOf("bajit")),
        PracticeWord("יוֹם", "yôm", listOf("jom", "yom")),
        PracticeWord("מֶלֶךְ", "melek", listOf("melech", "melekh")),
        PracticeWord("טוֹב", "ṭôb", listOf("tow", "tov", "tob")),
        PracticeWord("גָּדוֹל", "gādôl", listOf("gadol")),
        PracticeWord("דָּבָר", "dābār", listOf("dawar", "davar", "dabar")),
        PracticeWord("אִישׁ", "’îš", listOf("isz", "ish", "is")),
        PracticeWord("אֶרֶץ", "’ereṣ", listOf("erec", "erets", "eres")),
        PracticeWord("שָׁמַיִם", "šāmayim", listOf("szamajim", "shamayim", "samayim")),
        PracticeWord("נָבִיא", "nābî’", listOf("nawi", "navi", "nabi")),
    )
}

/**
 * Porównywanie transliteracji „po ludzku”: bez wielkości liter, znaków długości,
 * kropek diakrytycznych i apostrofów (alef/ajin).
 */
object TranslitMatcher {
    private val replacements = mapOf(
        'ā' to "a", 'ă' to "a", 'â' to "a", 'á' to "a", 'à' to "a",
        'ē' to "e", 'ĕ' to "e", 'ê' to "e", 'é' to "e", 'è' to "e", 'ə' to "e",
        'ī' to "i", 'î' to "i", 'í' to "i",
        'ō' to "o", 'ŏ' to "o", 'ô' to "o", 'ó' to "o",
        'ū' to "u", 'û' to "u", 'ú' to "u",
        'ṭ' to "t", 'ṣ' to "s", 'ḥ' to "h", 'ś' to "s", 'š' to "s",
    )

    fun normalize(input: String): String = buildString {
        for (c in input.trim().lowercase()) {
            when {
                c in "’‘'`ʼʽ-" -> Unit
                c.isWhitespace() -> Unit
                else -> append(replacements[c] ?: c.toString())
            }
        }
    }

    fun matches(answer: String, word: PracticeWord): Boolean {
        val a = normalize(answer)
        if (a.isEmpty()) return false
        return a == normalize(word.translit) || word.alternatives.any { normalize(it) == a }
    }
}
