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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cc.origin.browser.R

/** Origin palette — kept stable as the brand's visual anchor. */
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

val GoogleSans = FontFamily(
    Font(R.font.google_sans_regular, FontWeight.Normal),
    Font(R.font.google_sans_medium, FontWeight.Medium),
    Font(R.font.google_sans_semibold, FontWeight.SemiBold),
    Font(R.font.google_sans_bold, FontWeight.Bold),
)

private val OriginColorScheme = darkColorScheme(
    primary = OriginColors.Lime,
    onPrimary = OriginColors.Deep,
    primaryContainer = OriginColors.SurfaceHigh,
    onPrimaryContainer = OriginColors.Lime,
    secondary = OriginColors.Copper,
    onSecondary = OriginColors.Deep,
    secondaryContainer = OriginColors.SurfaceHigh,
    onSecondaryContainer = OriginColors.Copper,
    tertiary = OriginColors.Moss,
    onTertiary = OriginColors.Deep,
    background = OriginColors.Void,
    onBackground = OriginColors.Ivory,
    surface = OriginColors.Surface,
    onSurface = OriginColors.Ivory,
    surfaceVariant = OriginColors.SurfaceHigh,
    onSurfaceVariant = OriginColors.Muted,
    outline = OriginColors.Line,
    outlineVariant = OriginColors.Line.copy(alpha = 0.7f),
    error = OriginColors.Danger,
    onError = OriginColors.Deep,
    inverseSurface = OriginColors.Ivory,
    inverseOnSurface = OriginColors.Deep,
    scrim = Color.Black,
)

private val OriginTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = GoogleSans,
        fontWeight = FontWeight.Normal,
        fontSize = 52.sp,
        lineHeight = 50.sp,
        letterSpacing = (-1.0).sp,
    ),
    displayMedium = TextStyle(
        fontFamily = GoogleSans,
        fontWeight = FontWeight.Normal,
        fontSize = 40.sp,
        lineHeight = 40.sp,
        letterSpacing = (-0.6).sp,
    ),
    headlineLarge = TextStyle(
        fontFamily = GoogleSans,
        fontWeight = FontWeight.Normal,
        fontSize = 34.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.3).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = GoogleSans,
        fontWeight = FontWeight.Normal,
        fontSize = 28.sp,
        lineHeight = 31.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = GoogleSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.1).sp,
    ),
    titleMedium = TextStyle(
        fontFamily = GoogleSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = GoogleSans,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = GoogleSans,
        fontSize = 13.sp,
        lineHeight = 19.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = GoogleSans,
        fontSize = 11.sp,
        lineHeight = 16.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = GoogleSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = GoogleSans,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        letterSpacing = 0.6.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = GoogleSans,
        fontWeight = FontWeight.SemiBold,
        fontSize = 9.sp,
        letterSpacing = 1.1.sp,
    ),
)

// Expressive, large radii for a bold modern feel.
private val OriginShapes = Shapes(
    extraSmall = RoundedCornerShape(12.dp),
    small = RoundedCornerShape(16.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp),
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
