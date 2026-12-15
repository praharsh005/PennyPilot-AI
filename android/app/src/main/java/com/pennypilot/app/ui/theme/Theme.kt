package com.pennypilot.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/*
 * PennyPilot AI design language
 * ----------------------------
 * A calm, editorial fintech palette: deep emerald for trust, warm paper
 * backgrounds instead of clinical white, and a muted brass accent. Typography
 * is tightly tracked on headlines and generous on body copy so screens read
 * like a well-set statement, not a dashboard template.
 */

private val LightScheme = lightColorScheme(
    primary = Color(0xFF0E5C4A),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD2EDE3),
    onPrimaryContainer = Color(0xFF05251D),
    inversePrimary = Color(0xFF7DD3B9),
    secondary = Color(0xFF4F6359),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD7E8DE),
    onSecondaryContainer = Color(0xFF0B1F16),
    tertiary = Color(0xFF3C5A8A),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD9E2F5),
    onTertiaryContainer = Color(0xFF0C1B31),
    background = Color(0xFFF6F7F3),
    onBackground = Color(0xFF141A17),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF141A17),
    surfaceVariant = Color(0xFFE7EDE8),
    onSurfaceVariant = Color(0xFF4C5A53),
    surfaceTint = Color(0xFF0E5C4A),
    inverseSurface = Color(0xFF2A312D),
    inverseOnSurface = Color(0xFFF1F4EF),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
    outline = Color(0xFF7C8A82),
    outlineVariant = Color(0xFFD5DED8),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceDim = Color(0xFFE4E9E3),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFAFBF8),
    surfaceContainer = Color(0xFFF1F4EF),
    surfaceContainerHigh = Color(0xFFEBEFE9),
    surfaceContainerHighest = Color(0xFFE4E9E3),
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFF7DD3B9),
    onPrimary = Color(0xFF00382C),
    primaryContainer = Color(0xFF0B4B3C),
    onPrimaryContainer = Color(0xFFB7F0DC),
    inversePrimary = Color(0xFF0E5C4A),
    secondary = Color(0xFFB6C9BF),
    onSecondary = Color(0xFF22352B),
    secondaryContainer = Color(0xFF36483E),
    onSecondaryContainer = Color(0xFFD2E5DA),
    tertiary = Color(0xFFA9C3E8),
    onTertiary = Color(0xFF12263F),
    tertiaryContainer = Color(0xFF243C5C),
    onTertiaryContainer = Color(0xFFD7E3F7),
    background = Color(0xFF0D1210),
    onBackground = Color(0xFFE4EAE5),
    surface = Color(0xFF131A16),
    onSurface = Color(0xFFE4EAE5),
    surfaceVariant = Color(0xFF2A342E),
    onSurfaceVariant = Color(0xFFB4C2B9),
    surfaceTint = Color(0xFF7DD3B9),
    inverseSurface = Color(0xFFE4EAE5),
    inverseOnSurface = Color(0xFF2A312D),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC),
    outline = Color(0xFF7E8C84),
    outlineVariant = Color(0xFF3B473F),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF273129),
    surfaceDim = Color(0xFF0A0F0C),
    surfaceContainerLowest = Color(0xFF0A0F0C),
    surfaceContainerLow = Color(0xFF161E19),
    surfaceContainer = Color(0xFF1A231D),
    surfaceContainerHigh = Color(0xFF202A23),
    surfaceContainerHighest = Color(0xFF273129),
)

@Immutable
data class PennyExtraColors(
    val income: Color,
    val expense: Color,
    val warning: Color,
    val accent: Color,
    val chartPalette: List<Color>,
)

private val LightExtraColors = PennyExtraColors(
    income = Color(0xFF1B7F5F),
    expense = Color(0xFFB4453A),
    warning = Color(0xFF9A6B0F),
    accent = Color(0xFF8A6A2F),
    chartPalette = listOf(
        Color(0xFF0E5C4A),
        Color(0xFF3C5A8A),
        Color(0xFF9A6B0F),
        Color(0xFF7A5588),
        Color(0xFFB4453A),
        Color(0xFF4F8A6B),
        Color(0xFF7A6A55),
        Color(0xFF5B7C8C),
    ),
)

private val DarkExtraColors = PennyExtraColors(
    income = Color(0xFF7DD3B9),
    expense = Color(0xFFF0A39B),
    warning = Color(0xFFE5C07B),
    accent = Color(0xFFE0C48A),
    chartPalette = listOf(
        Color(0xFF7DD3B9),
        Color(0xFFA9C3E8),
        Color(0xFFE5C07B),
        Color(0xFFC9A8D6),
        Color(0xFFF0A39B),
        Color(0xFF9FD3B4),
        Color(0xFFD6C6A8),
        Color(0xFFA9C7D6),
    ),
)

private val LocalPennyColors = staticCompositionLocalOf { LightExtraColors }

object PennyTheme {
    val colors: PennyExtraColors
        @Composable
        @ReadOnlyComposable
        get() = LocalPennyColors.current
}

private val PennyShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

private val PennyTypography = Typography(
    displayLarge = TextStyle(
        fontSize = 52.sp,
        lineHeight = 58.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-1.4).sp,
    ),
    displayMedium = TextStyle(
        fontSize = 42.sp,
        lineHeight = 48.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-1.0).sp,
    ),
    displaySmall = TextStyle(
        fontSize = 34.sp,
        lineHeight = 40.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.8).sp,
    ),
    headlineLarge = TextStyle(
        fontSize = 30.sp,
        lineHeight = 36.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.6).sp,
    ),
    headlineMedium = TextStyle(
        fontSize = 26.sp,
        lineHeight = 32.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.5).sp,
    ),
    headlineSmall = TextStyle(
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.3).sp,
    ),
    titleLarge = TextStyle(
        fontSize = 20.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.2).sp,
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.sp,
    ),
    titleSmall = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.sp,
    ),
    bodyLarge = TextStyle(
        fontSize = 16.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.1.sp,
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 21.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.15.sp,
    ),
    bodySmall = TextStyle(
        fontSize = 12.sp,
        lineHeight = 17.sp,
        fontWeight = FontWeight.Normal,
        letterSpacing = 0.2.sp,
    ),
    labelLarge = TextStyle(
        fontSize = 14.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.1.sp,
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.3.sp,
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.4.sp,
    ),
)

@Composable
fun PennyPilotTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(
        LocalPennyColors provides if (darkTheme) DarkExtraColors else LightExtraColors,
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkScheme else LightScheme,
            typography = PennyTypography,
            shapes = PennyShapes,
            content = content,
        )
    }
}
