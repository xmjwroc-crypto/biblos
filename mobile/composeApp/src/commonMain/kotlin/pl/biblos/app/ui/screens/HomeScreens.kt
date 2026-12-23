package pl.biblos.app.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.time.TimeSource
import pl.biblos.app.data.Language
import pl.biblos.app.resources.Res
import pl.biblos.app.ui.ActionButton
import pl.biblos.app.ui.BiblosColors
import pl.biblos.app.ui.OutlineButton
import pl.biblos.app.ui.biblicalFont
import pl.biblos.app.ui.titleFont

/** Jasnoniebieskie tło i biały kontener ekranu startowego (index.html / app.html). */
@Composable
private fun StartLayout(content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(32.dp)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BiblosColors.SkyBackground)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .shadow(24.dp, shape, ambientColor = Color(0x1F000000), spotColor = Color(0x1F000000))
                .clip(shape)
                .background(Color.White)
                .border(1.dp, Color(0x14000000), shape)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp, vertical = 40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content,
        )
    }
}

/** Tytuł „BIBLOS” w ozdobnej czcionce z gradientem złoto–błękit. */
@Composable
private fun BiblosTitle(fontSize: Int, modifier: Modifier = Modifier) {
    Text(
        "BIBLOS",
        modifier = modifier,
        style = TextStyle(
            brush = BiblosColors.TitleGradient,
            fontFamily = titleFont(),
            fontWeight = FontWeight.Black,
            fontSize = fontSize.sp,
            letterSpacing = 6.sp,
        ),
    )
}

@Composable
fun HomeScreen(
    onStart: () -> Unit,
    onResetAll: () -> Unit,
) {
    var resetStep by remember { mutableIntStateOf(0) }
    var showAbout by remember { mutableStateOf(false) }
    var showLicenses by remember { mutableStateOf(false) }
    var resetDone by remember { mutableStateOf(false) }
    // Ukryte „O twórcy”: trzy szybkie stuknięcia w tytuł (jak w wersji webowej).
    val clock = remember { TimeSource.Monotonic }
    var lastTap by remember { mutableStateOf(clock.markNow()) }
    var taps by remember { mutableIntStateOf(0) }

    StartLayout {
        Spacer(Modifier.height(20.dp))
        BiblosTitle(
            fontSize = 52,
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
        Spacer(Modifier.height(48.dp))
        ActionButton(
            text = "ROZPOCZNIJ NAUKĘ",
            color = BiblosColors.Greek,
            brush = BiblosColors.StartButtonGradient,
            fontSize = 20,
            modifier = Modifier.fillMaxWidth().height(64.dp),
            onClick = onStart,
        )
        Spacer(Modifier.height(56.dp))
        Text(
            "Resetuj wszystkie postępy",
            color = BiblosColors.MutedLight,
            fontSize = 15.sp,
            textDecoration = TextDecoration.Underline,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable { resetStep = 1 }
                .padding(10.dp),
        )
        Text(
            "O aplikacji i licencje",
            color = BiblosColors.MutedLight,
            fontSize = 15.sp,
            textDecoration = TextDecoration.Underline,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable { showLicenses = true }
                .padding(10.dp),
        )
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
    if (showLicenses) {
        LicensesDialog(onClose = { showLicenses = false })
    }
    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            containerColor = Color.White,
            shape = RoundedCornerShape(28.dp),
            title = {
                Text(
                    "O twórcy",
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    style = TextStyle(
                        fontFamily = titleFont(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 26.sp,
                        color = BiblosColors.Greek,
                    ),
                )
            },
            text = {
                Text(
                    "Ksiądz Marcin Krzysztof Januszkiewicz\nPWT Wrocław\n\nAplikacja Biblos 2026",
                    textAlign = TextAlign.Center,
                    fontSize = 16.sp,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = { TextButton(onClick = { showAbout = false }) { Text("Zamknij") } },
        )
    }
}

/** Podręczniki, na których oparto kursy, oraz pełne licencje czcionek (wymóg SIL OFL). */
@Composable
private fun LicensesDialog(onClose: () -> Unit) {
    var fontLicenses by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        fontLicenses = listOf("files/licenses/OFL-Cardo.txt", "files/licenses/OFL-CinzelDecorative.txt")
            .map { Res.readBytes(it).decodeToString().trim() }
            .joinToString("\n\n———\n\n")
    }
    AlertDialog(
        onDismissRequest = onClose,
        containerColor = Color.White,
        title = { Text("O aplikacji") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    "Autor: ks. Marcin Krzysztof Januszkiewicz, PWT Wrocław\n\n" +
                        "Układ lekcji według podręczników:\n" +
                        "A. Piwowar, Język grecki Nowego Testamentu\n" +
                        "T. Lambdin, Wprowadzenie do hebrajskiego biblijnego\n\n" +
                        "Aplikacja nie zbiera żadnych danych. Postępy w nauce są zapisane tylko na tym urządzeniu.\n\n" +
                        "Czcionki Cardo i Cinzel Decorative: SIL Open Font License 1.1.",
                    fontSize = 15.sp,
                )
                Spacer(Modifier.height(16.dp))
                Text(fontLicenses, fontSize = 11.sp, color = BiblosColors.Muted)
            }
        },
        confirmButton = { TextButton(onClick = onClose) { Text("Zamknij") } },
    )
}

@Composable
fun LanguageScreen(
    loading: Boolean,
    onSelect: (Language) -> Unit,
    onBack: () -> Unit,
) {
    StartLayout {
        BiblosTitle(fontSize = 44)
        Spacer(Modifier.height(32.dp))
        Column(verticalArrangement = Arrangement.spacedBy(24.dp)) {
            LanguageCard(
                glyph = "ת",
                glyphBrush = BiblosColors.GoldGradient,
                glyphFont = biblicalFont(),
                label = "Język hebrajski",
                accent = BiblosColors.Hebrew,
                enabled = !loading,
            ) { onSelect(Language.HEBREW) }
            LanguageCard(
                glyph = "Α",
                glyphBrush = BiblosColors.TurquoiseGradient,
                glyphFont = FontFamily.Serif,
                label = "Język grecki NT",
                accent = BiblosColors.Greek,
                enabled = !loading,
            ) { onSelect(Language.GREEK) }
        }
        Spacer(Modifier.height(28.dp))
        if (loading) {
            Text("Wczytywanie słownika…", color = BiblosColors.Muted, fontSize = 15.sp)
            Spacer(Modifier.height(16.dp))
        }
        OutlineButton("← Strona główna", onClick = onBack)
    }
}

/** Karta języka z dużą literą w gradiencie i kolorową ramką (app.html). */
@Composable
private fun LanguageCard(
    glyph: String,
    glyphBrush: Brush,
    glyphFont: FontFamily,
    label: String,
    accent: Color,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val lift by animateDpAsState(if (pressed) (-8).dp else 0.dp)
    val shape = RoundedCornerShape(32.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { translationY = lift.toPx() }
            .shadow(
                if (pressed) 22.dp else 10.dp,
                shape,
                ambientColor = accent,
                spotColor = accent,
            )
            .clip(shape)
            .background(BiblosColors.TileGradient)
            .border(3.dp, if (pressed) BiblosColors.HebrewHover else accent, shape)
            .clickable(interactionSource = interaction, indication = null, enabled = enabled, onClick = onClick)
            .padding(vertical = 24.dp, horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            glyph,
            style = TextStyle(
                brush = glyphBrush,
                fontFamily = glyphFont,
                fontWeight = FontWeight.Bold,
                fontSize = 76.sp,
                lineHeight = 86.sp,
            ),
        )
        Spacer(Modifier.height(8.dp))
        Text(label, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = BiblosColors.Slate)
    }
}
