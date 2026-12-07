package pl.biblos.app.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/** Kolory przeniesione z wersji webowej. */
object BiblosColors {
    val Primary = Color(0xFF2C5F7D)
    val PrimaryLight = Color(0xFF3E7A9E)
    val Accent = Color(0xFFB8860B)
    val Success = Color(0xFF27AE60)
    val Warning = Color(0xFFF39C12)
    val Danger = Color(0xFFE74C3C)
    val Archive = Color(0xFF95A5A6)
    val Text = Color(0xFF2C3E50)
    val Card = Color(0xEBFFFFFF)
    val CardBack = Color(0xFFF0E6D2)
    val CardBackText = Color(0xFF3E2723)
    val Turquoise = Color(0xFF1A8A8A)

    val Background = Brush.linearGradient(
        listOf(Color(0xFFF5F2EB), Color(0xFFE8DCD1), Color(0xFFD6C9B8))
    )
    val HeaderGradient = Brush.horizontalGradient(listOf(Primary, PrimaryLight))
}

private val colors = lightColorScheme(
    primary = BiblosColors.Primary,
    onPrimary = Color.White,
    secondary = BiblosColors.Accent,
    onSecondary = Color.White,
    tertiary = BiblosColors.Success,
    background = Color(0xFFF5F2EB),
    onBackground = BiblosColors.Text,
    surface = Color.White,
    onSurface = BiblosColors.Text,
    error = BiblosColors.Danger,
)

@Composable
fun BiblosTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, content = content)
}
