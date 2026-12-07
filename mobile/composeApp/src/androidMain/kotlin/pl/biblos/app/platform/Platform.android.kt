package pl.biblos.app.platform

import android.annotation.SuppressLint
import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import java.time.LocalDate
import java.util.Locale

@SuppressLint("StaticFieldLeak") // przechowujemy wyłącznie applicationContext
object AppContext {
    private var appContext: Context? = null

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    val context: Context
        get() = appContext ?: error("AppContext.init() nie został wywołany w MainActivity")
}

private class AndroidKeyValueStore(context: Context) : KeyValueStore {
    private val prefs = context.getSharedPreferences("biblos", Context.MODE_PRIVATE)

    override fun getString(key: String): String? = prefs.getString(key, null)

    override fun putString(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    override fun removeAll(prefix: String) {
        val editor = prefs.edit()
        prefs.all.keys.filter { it.startsWith(prefix) }.forEach { editor.remove(it) }
        editor.apply()
    }
}

private class AndroidSpeaker(context: Context) : Speaker, TextToSpeech.OnInitListener {
    private var ready = false
    private var pending: Pair<String, String>? = null
    private val tts: TextToSpeech = TextToSpeech(context, this)

    override fun onInit(status: Int) {
        ready = status == TextToSpeech.SUCCESS
        val waiting = pending
        pending = null
        if (ready && waiting != null) speak(waiting.first, waiting.second)
    }

    override fun speak(text: String, languageTag: String) {
        if (!ready) {
            pending = text to languageTag
            return
        }
        tts.language = Locale.forLanguageTag(languageTag)
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "biblos")
    }
}

private var speakerInstance: Speaker? = null

actual fun createKeyValueStore(): KeyValueStore = AndroidKeyValueStore(AppContext.context)

actual fun createSpeaker(): Speaker =
    speakerInstance ?: AndroidSpeaker(AppContext.context).also { speakerInstance = it }

actual fun currentEpochDay(): Long = LocalDate.now().toEpochDay()

@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) {
    BackHandler(enabled = enabled, onBack = onBack)
}
