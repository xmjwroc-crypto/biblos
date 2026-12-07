package pl.biblos.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.time.TimeSource
import pl.biblos.app.data.Language
import pl.biblos.app.ui.ActionButton
import pl.biblos.app.ui.BiblosColors
import pl.biblos.app.ui.BiblosScreen
import pl.biblos.app.ui.Tile

@Composable
fun HomeScreen(
    onStart: () -> Unit,
    onResetAll: () -> Unit,
) {
    var resetStep by remember { mutableIntStateOf(0) }
    var showAbout by remember { mutableStateOf(false) }
    var resetDone by remember { mutableStateOf(false) }
    // Ukryte „O twórcy”: trzy szybkie stuknięcia w tytuł (jak w wersji webowej).
    val clock = remember { TimeSource.Monotonic }
    var lastTap by remember { mutableStateOf(clock.markNow()) }
    var taps by remember { mutableIntStateOf(0) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BiblosColors.Background)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.padding(24.dp).widthIn(max = 420.dp),
        ) {
            Text(
                "BIBLOS",
                fontSize = 56.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Serif,
                color = BiblosColors.Primary,
                modifier = Modifier.clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) {
                    taps = if (lastTap.elapsedNow().inWholeMilliseconds < 500) taps + 1 else 1
                    lastTap = clock.markNow()
                    if (taps >= 3) {
                        taps = 0
                        showAbout = true
                    }
                },
            )
            Text(
                "Nauka języków biblijnych",
                fontSize = 16.sp,
                color = BiblosColors.Text.copy(alpha = 0.75f),
            )
            Spacer(Modifier.height(12.dp))
            ActionButton("Rozpocznij naukę", BiblosColors.Primary, Modifier.fillMaxWidth(), onClick = onStart)
            ActionButton("Resetuj wszystkie postępy", BiblosColors.Archive, Modifier.fillMaxWidth()) { resetStep = 1 }
        }
    }

    when (resetStep) {
        1 -> AlertDialog(
            onDismissRequest = { resetStep = 0 },
            title = { Text("Reset postępów") },
            text = { Text("Czy na pewno chcesz skasować wszystkie swoje postępy w nauce? Tej operacji nie da się cofnąć.") },
            confirmButton = { TextButton(onClick = { resetStep = 2 }) { Text("Tak") } },
            dismissButton = { TextButton(onClick = { resetStep = 0 }) { Text("Anuluj") } },
        )
        2 -> AlertDialog(
            onDismissRequest = { resetStep = 0 },
            title = { Text("OSTATNIE OSTRZEŻENIE") },
            text = { Text("Stracisz wszystkie zaliczone lekcje i powtórki. Kontynuować?") },
            confirmButton = {
                TextButton(onClick = {
                    onResetAll()
                    resetStep = 0
                    resetDone = true
                }) { Text("Skasuj", color = BiblosColors.Danger) }
            },
            dismissButton = { TextButton(onClick = { resetStep = 0 }) { Text("Anuluj") } },
        )
    }
    if (resetDone) {
        AlertDialog(
            onDismissRequest = { resetDone = false },
            text = { Text("Dane zostały wyczyszczone.") },
            confirmButton = { TextButton(onClick = { resetDone = false }) { Text("OK") } },
        )
    }
    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            title = { Text("O twórcy") },
            text = {
                Text(
                    "Ksiądz Marcin Krzysztof Januszkiewicz\nPWT Wrocław\n\nAplikacja Biblos 2026",
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = { TextButton(onClick = { showAbout = false }) { Text("Zamknij") } },
        )
    }
}

@Composable
fun LanguageScreen(
    loading: Boolean,
    onSelect: (Language) -> Unit,
    onBack: () -> Unit,
) {
    BiblosScreen(title = "Wybierz język", onBack = onBack) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Tile(
                icon = "ת",
                label = "Język hebrajski",
                subtitle = "T. Lambdin",
                enabled = !loading,
                modifier = Modifier.fillMaxWidth(),
            ) { onSelect(Language.HEBREW) }
            Tile(
                icon = "Α",
                label = "Język grecki NT",
                subtitle = "A. Piwowar",
                enabled = !loading,
                modifier = Modifier.fillMaxWidth(),
            ) { onSelect(Language.GREEK) }
            if (loading) {
                Text(
                    "Wczytywanie słownika…",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    color = BiblosColors.Text,
                )
            }
        }
    }
}
