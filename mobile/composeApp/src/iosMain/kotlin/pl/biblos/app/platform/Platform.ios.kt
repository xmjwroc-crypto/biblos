package pl.biblos.app.platform

import androidx.compose.runtime.Composable
import platform.AVFAudio.AVSpeechSynthesisVoice
import platform.AVFAudio.AVSpeechSynthesizer
import platform.AVFAudio.AVSpeechUtterance
import platform.Foundation.NSDate
import platform.Foundation.NSTimeZone
import platform.Foundation.NSUserDefaults
import platform.Foundation.localTimeZone
import platform.Foundation.timeIntervalSince1970
import kotlin.math.floor

private class IosKeyValueStore : KeyValueStore {
    private val defaults = NSUserDefaults.standardUserDefaults

    override fun getString(key: String): String? = defaults.stringForKey(key)

    override fun putString(key: String, value: String) {
        defaults.setObject(value, forKey = key)
    }

    override fun removeAll(prefix: String) {
        defaults.dictionaryRepresentation().keys
            .filterIsInstance<String>()
            .filter { it.startsWith(prefix) }
            .forEach { defaults.removeObjectForKey(it) }
    }
}

private class IosSpeaker : Speaker {
    private val synthesizer = AVSpeechSynthesizer()

    override fun speak(text: String, languageTag: String) {
        val utterance = AVSpeechUtterance(string = text)
        utterance.voice = AVSpeechSynthesisVoice.voiceWithLanguage(languageTag)
        utterance.rate = 0.4f
        synthesizer.speakUtterance(utterance)
    }
}

private var speakerInstance: Speaker? = null

actual fun createKeyValueStore(): KeyValueStore = IosKeyValueStore()

actual fun createSpeaker(): Speaker =
    speakerInstance ?: IosSpeaker().also { speakerInstance = it }

actual fun currentEpochDay(): Long {
    val now = NSDate()
    val offset = NSTimeZone.localTimeZone.secondsFromGMTForDate(now).toDouble()
    return floor((now.timeIntervalSince1970 + offset) / 86_400.0).toLong()
}

@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) {
    // iOS nie ma systemowego przycisku „wstecz” – nawigacja odbywa się przyciskami w aplikacji.
}
