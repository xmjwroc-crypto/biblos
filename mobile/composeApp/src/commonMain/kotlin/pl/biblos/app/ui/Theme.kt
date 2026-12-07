package pl.biblos.app.ui

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import org.jetbrains.compose.resources.Font
import pl.biblos.app.resources.Res
import pl.biblos.app.resources.cardo_bold
import pl.biblos.app.resources.cardo_regular
import pl.biblos.app.resources.cinzel_decorative_black
import pl.biblos.app.resources.cinzel_decorative_bold

/** Jasna, radosna paleta: błękity i biel jak w wersji webowej. */
object BiblosColors {
    val Primary = Color(0xFF0284C7)
    val PrimaryLight = Color(0xFF0EA5E9)
    val Accent = Color(0xFFF59E0B)
    val Success = Color(0xFF22C55E)
    val SuccessLight = Color(0xFF4ADE80)
    val Warning = Color(0xFFF59E0B)
    val Danger = Color(0xFFEF4444)
    val Archive = Color(0xFF94A3B8)
    val Back = Color(0xFF94A3B8)
    val Text = Color(0xFF1E293B)
    val CardPressed = Color(0xFFFFFBEB)
    val CardBackText = Color(0xFF0369A1)

    // Ekran startowy (index.html / app.html)
    val Hebrew = Color(0xFFF59E0B)
    val HebrewHover = Color(0xFFFBBF24)
    val Greek = Color(0xFF0EA5E9)
    val Slate = Color(0xFF1E293B)
    val Muted = Color(0xFF64748B)
    val MutedLight = Color(0xFF94A3B8)

    val SkyBackground = Brush.linearGradient(
        listOf(Color(0xFFF0F9FF), Color(0xFFE0F2FE), Color(0xFFCFE8FC))
    )
    val HeaderGradient = Brush.horizontalGradient(listOf(Color(0xFF0EA5E9), Color(0xFF38BDF8)))
    val TitleGradient = Brush.horizontalGradient(listOf(Hebrew, Greek))
    val StartButtonGradient = Brush.linearGradient(listOf(Greek, Hebrew))
    val PrimaryButtonGradient = Brush.linearGradient(listOf(Color(0xFF38BDF8), Color(0xFF0284C7)))
    val CardBackGradient = Brush.linearGradient(listOf(Color(0xFFFFFBEB), Color(0xFFFEF3C7)))
    val TileGradient = Brush.linearGradient(listOf(Color.White, Color(0xFFF8FBFF)))
    val ProgressGradient = Brush.horizontalGradient(listOf(Success, SuccessLight))
    val GoldGradient = Brush.verticalGradient(listOf(Color(0xFFFCD34D), Color(0xFFD97706)))
    val TurquoiseGradient = Brush.verticalGradient(listOf(Color(0xFF67E8F9), Color(0xFF0284C7)))

    /** Animacja odwracania fiszki z wersji webowej: cubic-bezier(0.68, -0.55, 0.27, 1.55). */
    val FlipEasing = CubicBezierEasing(0.68f, -0.55f, 0.27f, 1.55f)
}

/** Czcionka tekstów biblijnych (grecka politoniczna i hebrajska z wokalizacją). */
@Composable
fun biblicalFont(): FontFamily = FontFamily(
    Font(Res.font.cardo_regular, FontWeight.Normal),
    Font(Res.font.cardo_bold, FontWeight.Bold),
)

/** Ozdobna czcionka tytułu „BIBLOS”. */
@Composable
fun titleFont(): FontFamily = FontFamily(
    Font(Res.font.cinzel_decorative_bold, FontWeight.Bold),
    Font(Res.font.cinzel_decorative_black, FontWeight.Black),
)

private val colors = lightColorScheme(
    primary = BiblosColors.Primary,
    onPrimary = Color.White,
    secondary = BiblosColors.Accent,
    onSecondary = Color.White,
    tertiary = BiblosColors.Success,
    background = Color(0xFFF0F9FF),
    onBackground = BiblosColors.Text,
    surface = Color.White,
    onSurface = BiblosColors.Text,
    error = BiblosColors.Danger,
)

@Composable
fun BiblosTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, content = content)
}
