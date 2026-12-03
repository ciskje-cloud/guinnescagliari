package it.prova.guinnesscagliari.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val StoutBlack = Color(0xFF14110F)
val StoutBrown = Color(0xFF2B1A12)
val Surface = Color(0xFF1E1A17)
val SurfaceHigh = Color(0xFF29231F)
val Cream = Color(0xFFF3E6C8)
val Gold = Color(0xFFD4A84B)
val Harp = Color(0xFF7FB77E)   // verde "confermata"
val Amber = Color(0xFFE0A15A)  // arancio "probabile"
val Grey = Color(0xFF9A918A)   // grigio "da verificare"

private val ColorScheme = darkColorScheme(
    primary = Gold,
    onPrimary = StoutBlack,
    secondary = Cream,
    onSecondary = StoutBlack,
    background = StoutBlack,
    onBackground = Cream,
    surface = Surface,
    onSurface = Cream,
    surfaceVariant = SurfaceHigh,
    onSurfaceVariant = Cream.copy(alpha = 0.75f),
    outline = Gold.copy(alpha = 0.4f)
)

@Composable
fun GuinnessTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = ColorScheme, content = content)
}
