package app.tailender.ui.theme

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import app.tailender.R
import app.tailender.design.Palette
import app.tailender.design.Tokens
import app.tailender.theme.Theme

val Long.color: Color get() = Color(this)

private val Geist = FontFamily(
    Font(R.font.geist_regular, FontWeight.Normal),
    Font(R.font.geist_medium, FontWeight.Medium),
    Font(R.font.geist_semibold, FontWeight.SemiBold),
)
private val GeistMono = FontFamily(
    Font(R.font.geist_mono_regular, FontWeight.Normal),
    Font(R.font.geist_mono_medium, FontWeight.Medium),
    Font(R.font.geist_mono_semibold, FontWeight.SemiBold),
)

/** DESIGN-SPEC §3.5. Every number that changes uses [mono] or [rideNumber] (tabular figures). */
@Immutable
data class TType(
    val title: TextStyle = TextStyle(fontFamily = Geist, fontSize = 28.sp, lineHeight = 34.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.025).em),
    val section: TextStyle = TextStyle(fontFamily = Geist, fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.015).em),
    val body: TextStyle = TextStyle(fontFamily = Geist, fontSize = 15.sp, lineHeight = 22.sp),
    val row: TextStyle = TextStyle(fontFamily = Geist, fontSize = 15.5.sp, lineHeight = 21.sp, fontWeight = FontWeight.Medium),
    val caption: TextStyle = TextStyle(fontFamily = Geist, fontSize = 12.5.sp, lineHeight = 18.sp),
    val eyebrow: TextStyle = TextStyle(fontFamily = Geist, fontSize = 11.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.1.em),
    val button: TextStyle = TextStyle(fontFamily = Geist, fontSize = 16.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
    val mono: TextStyle = TextStyle(fontFamily = GeistMono, fontSize = 15.sp, lineHeight = 22.sp, fontFeatureSettings = "tnum"),
    val code: TextStyle = TextStyle(fontFamily = GeistMono, fontSize = 24.sp, lineHeight = 28.sp, fontWeight = FontWeight.Medium, fontFeatureSettings = "tnum"),
    val rideNumber: TextStyle = TextStyle(fontFamily = GeistMono, fontSize = 44.sp, lineHeight = 46.sp, fontWeight = FontWeight.Medium, letterSpacing = (-0.04).em, fontFeatureSettings = "tnum"),
)

private val LocalPalette = staticCompositionLocalOf { Tokens.night }
private val LocalType = staticCompositionLocalOf { TType() }

object T {
    val palette: Palette @Composable get() = LocalPalette.current
    val type: TType @Composable get() = LocalType.current
}

@Composable
fun TailenderTheme(theme: Theme, content: @Composable () -> Unit) {
    val p = if (theme == Theme.DAY) Tokens.day else Tokens.night
    val type = TType()
    // Material parts (switches, sheets, text selection) read these, so they follow the tokens too.
    val scheme = lightColorScheme(
        primary = p.ink.color, onPrimary = p.onInk.color,
        secondary = p.signal.color, onSecondary = p.onSignal.color,
        background = p.bg.color, onBackground = p.text.color,
        surface = p.surface.color, onSurface = p.text.color,
        surfaceVariant = p.surfaceInset.color, onSurfaceVariant = p.textSecondary.color,
        surfaceContainerLow = p.surface.color, surfaceContainer = p.surfaceRaised.color, surfaceContainerHigh = p.surfaceRaised.color,
        outline = p.borderStrong.color, outlineVariant = p.border.color,
        error = p.danger.color, onError = p.onInk.color,
    )
    CompositionLocalProvider(LocalPalette provides p, LocalType provides type) {
        MaterialTheme(colorScheme = scheme) {
            CompositionLocalProvider(LocalContentColor provides p.text.color, LocalTextStyle provides type.body, content = content)
        }
    }
}
