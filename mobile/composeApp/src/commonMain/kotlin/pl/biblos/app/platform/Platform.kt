package pl.biblos.app.platform

import androidx.compose.runtime.Composable

/** Proste trwałe przechowywanie tekstów (SharedPreferences / NSUserDefaults). */
interface KeyValueStore {
    fun getString(key: String): String?
    fun putString(key: String, value: String)

    /** Usuwa wszystkie klucze zaczynające się od [prefix]. */
    fun removeAll(prefix: String)
}

/** Czytanie słówek na głos systemowym syntezatorem mowy. */
interface Speaker {
    /** [languageTag] w formacie BCP-47, np. "el-GR" albo "he-IL". */
    fun speak(text: String, languageTag: String)
}

expect fun createKeyValueStore(): KeyValueStore

expect fun createSpeaker(): Speaker

/** Bieżąca data jako liczba dni od 1970-01-01 w lokalnej strefie czasowej. */
expect fun currentEpochDay(): Long

/** Obsługa systemowego przycisku/gestu „wstecz” (Android); na iOS nic nie robi. */
@Composable
expect fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit)
