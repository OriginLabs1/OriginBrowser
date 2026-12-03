package cc.origin.browser.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cc.origin.browser.R

object OriginColors {
    val Void = Color(0xFF070A08)
    val Deep = Color(0xFF0B120E)
    val Surface = Color(0xFF101812)
    val SurfaceHigh = Color(0xFF17221A)
    val Line = Color(0xFF243127)
    val Ivory = Color(0xFFF2EEE3)
    val Muted = Color(0xFF9BAA9D)
    val Lime = Color(0xFFB9F26D)
    val Moss = Color(0xFF7FA98B)
    val Copper = Color(0xFFD8A46A)
    val Danger = Color(0xFFFF8A80)
}

val Sora = FontFamily(
    Font(R.font.sora_light, FontWeight.Light),
    Font(R.font.sora_regular, FontWeight.Normal),
    Font(R.font.sora_semibold, FontWeight.SemiBold),
)

val Instrument = FontFamily(
    Font(R.font.instrument_serif, FontWeight.Normal, FontStyle.Normal),
    Font(R.font.instrument_serif_italic, FontWeight.Normal, FontStyle.Italic),
)

private val OriginColorScheme = darkColorScheme(
    primary = OriginColors.Lime,
    onPrimary = OriginColors.Deep,
    secondary = OriginColors.Copper,
    onSecondary = OriginColors.Deep,
    background = OriginColors.Void,
    onBackground = OriginColors.Ivory,
    surface = OriginColors.Surface,
    onSurface = OriginColors.Ivory,
    surfaceVariant = OriginColors.SurfaceHigh,
    onSurfaceVariant = OriginColors.Muted,
    outline = OriginColors.Line,
    error = OriginColors.Danger,
    onError = OriginColors.Deep,
)

private val OriginTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = Instrument,
        fontWeight = FontWeight.Normal,
        fontSize = 46.sp,
        lineHeight = 45.sp,
        letterSpacing = (-0.6).sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = Instrument,
        fontWeight = FontWeight.Normal,
        fontSize = 34.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.3).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = Instrument,
        fontWeight = FontWeight.Normal,
        fontSize = 27.sp,
        lineHeight = 30.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = Sora,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 23.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = Sora,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = Sora,
        fontSize = 14.sp,
        lineHeight = 21.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = Sora,
        fontSize = 13.sp,
        lineHeight = 19.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = Sora,
        fontSize = 11.sp,
        lineHeight = 16.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = Sora,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = Sora,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        letterSpacing = 0.5.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = Sora,
        fontWeight = FontWeight.SemiBold,
        fontSize = 9.sp,
        letterSpacing = 1.sp,
    ),
)

private val OriginShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
)

@Composable
fun OriginTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = OriginColorScheme,
        typography = OriginTypography,
        shapes = OriginShapes,
        content = content,
    )
}
