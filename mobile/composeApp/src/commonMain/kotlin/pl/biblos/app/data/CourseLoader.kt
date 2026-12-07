package pl.biblos.app.data

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.jetbrains.compose.resources.ExperimentalResourceApi
import pl.biblos.app.resources.Res

/** Wczytuje bazy słówek i teksty wprowadzające z zasobów aplikacji. */
object CourseLoader {
    private val json = Json { ignoreUnknownKeys = true }
    private val cache = mutableMapOf<Language, Course>()

    @OptIn(ExperimentalResourceApi::class)
    suspend fun load(language: Language): Course {
        cache[language]?.let { return it }

        val vocabFile: String
        val introFile: String
        val textField: String
        when (language) {
            Language.GREEK -> {
                vocabFile = "files/greek_vocab.json"
                introFile = "files/greek_intro.md"
                textField = "greek"
            }
            Language.HEBREW -> {
                vocabFile = "files/hebrew_vocab.json"
                introFile = "files/hebrew_intro.md"
                textField = "hebrew"
            }
        }

        val vocabJson = Res.readBytes(vocabFile).decodeToString()
        val intro = Res.readBytes(introFile).decodeToString()
        val lessons = parseLessons(vocabJson, textField)

        val course = when (language) {
            Language.GREEK -> Course(
                id = "greek",
                language = language,
                title = "Język grecki NT",
                header = "GRECKI NOWY TESTAMENT",
                bookName = "A. Piwowar – Język grecki Nowego Testamentu",
                lessons = lessons,
                introTitle = "Wprowadzenie do alfabetu greckiego",
                introMarkdown = intro,
                alphabet = CourseContent.greekAlphabet,
                vowels = emptyList(),
                practice = CourseContent.greekPractice,
                ttsLanguage = "el-GR",
            )
            Language.HEBREW -> Course(
                id = "hebrew",
                language = language,
                title = "Język hebrajski",
                header = "HEBRAJSKI BIBLIJNY",
                bookName = "T. Lambdin – Wprowadzenie do hebrajskiego biblijnego",
                lessons = lessons,
                introTitle = "Wprowadzenie do alfabetu hebrajskiego",
                introMarkdown = intro,
                alphabet = CourseContent.hebrewAlphabet,
                vowels = CourseContent.hebrewVowels,
                practice = CourseContent.hebrewPractice,
                ttsLanguage = "he-IL",
            )
        }
        cache[language] = course
        return course
    }

    internal fun parseLessons(vocabJson: String, textField: String): List<Lesson> {
        val root = json.parseToJsonElement(vocabJson).jsonObject
        return root.entries.map { (name, array) ->
            val words = array.jsonArray.map { element ->
                val obj = element.jsonObject
                Word(
                    text = obj.getValue(textField).jsonPrimitive.content,
                    translit = obj["translit"]?.jsonPrimitive?.content.orEmpty(),
                    polish = obj.getValue("polish").jsonPrimitive.content,
                )
            }
            Lesson(
                name = name,
                number = name.filter { it.isDigit() }.toIntOrNull() ?: 0,
                words = words,
            )
        }.sortedBy { it.number }
    }
}

/** Fragment hasła, który ma przeczytać syntezator mowy (bez form gramatycznych). */
fun Word.spokenForm(language: Language): String {
    val base = when (language) {
        Language.GREEK -> text.substringBefore(',').substringBefore('(')
        Language.HEBREW -> text.substringBefore('/').substringBefore('…')
    }
    return base.replace("[", "").replace("]", "").trim()
}
