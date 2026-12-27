package com.samsara.udaya.ui.theme

import android.os.Build
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.samsara.udaya.domain.model.ThemeMode

private val UdayaDarkColorScheme: ColorScheme = darkColorScheme(
    primary = Color(0xFFFFC5A6),
    onPrimary = Color(0xFF532200),
    primaryContainer = Color(0xFFFF9E64),
    onPrimaryContainer = Color(0xFF3D1800),
    secondary = Color(0xFFF1BB9E),
    onSecondary = Color(0xFF492814),
    secondaryContainer = Color(0xFF4E3222),
    onSecondaryContainer = Color(0xFFFFD6A5),
    tertiary = Color(0xFF69E3EC),
    onTertiary = Color(0xFF00363A),
    tertiaryContainer = Color(0xFF004F54),
    onTertiaryContainer = Color(0xFFB2EEF2),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF0D1226),
    onBackground = Color(0xFFFFF1E6),
    surface = Color(0xFF0D1226),
    onSurface = Color(0xFFFFF1E6),
    surfaceVariant = Color(0xFF312B38),
    onSurfaceVariant = Color(0xFFDAC2B6),
    outline = Color(0xFFA28C81),
    outlineVariant = Color(0xFF3A3F57),
    inverseSurface = Color(0xFFFFF1E6),
    inverseOnSurface = Color(0xFF161B2E),
    inversePrimary = Color(0xFF954A16),
    surfaceDim = Color(0xFF0D1226),
    surfaceBright = Color(0xFF33384D),
    surfaceContainerLowest = Color(0xFF080D20),
    surfaceContainerLow = Color(0xFF161B2E),
    surfaceContainer = Color(0xFF1A1F33),
    surfaceContainerHigh = Color(0xFF24293D),
    surfaceContainerHighest = Color(0xFF2F3449)
)

private val UdayaLightColorScheme: ColorScheme = lightColorScheme(
    primary = Color(0xFF954A16),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFF9E64),
    onPrimaryContainer = Color(0xFF4D1E00),
    secondary = Color(0xFF7E553D),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFDC6A8),
    onSecondaryContainer = Color(0xFF4A2916),
    tertiary = Color(0xFF00696F),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFB2EEF2),
    onTertiaryContainer = Color(0xFF00363A),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF93000A),
    background = Color(0xFFFFF8F6),
    onBackground = Color(0xFF221A16),
    surface = Color(0xFFFFF8F6),
    onSurface = Color(0xFF221A16),
    surfaceVariant = Color(0xFFF7DDD1),
    onSurfaceVariant = Color(0xFF54433A),
    outline = Color(0xFF877369),
    outlineVariant = Color(0xFFDAC2B6),
    inverseSurface = Color(0xFF382E2A),
    inverseOnSurface = Color(0xFFFEEDE6),
    inversePrimary = Color(0xFFFFB68D),
    surfaceDim = Color(0xFFE7D7D0),
    surfaceBright = Color(0xFFFFF8F6),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFF1EB),
    surfaceContainer = Color(0xFFFBEBE3),
    surfaceContainerHigh = Color(0xFFF5E5DD),
    surfaceContainerHighest = Color(0xFFF0DFD8)
)

@Immutable
data class UdayaAccents(
    val vrat: Color,
    val festival: Color,
    val india: Color,
    val global: Color,
    val sunArc: Color,
    val moonGlow: Color,
    val auspiciousContainer: Color,
    val onAuspiciousContainer: Color,
    val cautionContainer: Color,
    val onCautionContainer: Color
)

private val DarkAccents = UdayaAccents(
    vrat = Color(0xFFFF9E64),
    festival = Color(0xFFFFD6A5),
    india = Color(0xFF47C7D0),
    global = Color(0xFFA6AAC4),
    sunArc = Color(0xFFFF9E64),
    moonGlow = Color(0xFFFFD6A5),
    auspiciousContainer = Color(0xFF202B23),
    onAuspiciousContainer = Color(0xFFCDE2D1),
    cautionContainer = Color(0xFF2E2223),
    onCautionContainer = Color(0xFFE7CDCB)
)

private val LightAccents = UdayaAccents(
    vrat = Color(0xFFC25B1A),
    festival = Color(0xFF954A16),
    india = Color(0xFF00696F),
    global = Color(0xFF5B607A),
    sunArc = Color(0xFFD96D27),
    moonGlow = Color(0xFF954A16),
    auspiciousContainer = Color(0xFFE6EFE8),
    onAuspiciousContainer = Color(0xFF223C28),
    cautionContainer = Color(0xFFF3E6E5),
    onCautionContainer = Color(0xFF462424)
)

val LocalUdayaAccents = staticCompositionLocalOf { DarkAccents }

val UdayaTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.5).sp,
        fontFeatureSettings = "tnum"
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.25).sp,
        fontFeatureSettings = "tnum"
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 22.sp,
        lineHeight = 30.sp,
        fontFeatureSettings = "tnum"
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 26.sp,
        fontFeatureSettings = "tnum"
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.1.sp,
        fontFeatureSettings = "tnum"
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp,
        fontFeatureSettings = "tnum"
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.15.sp,
        fontFeatureSettings = "tnum"
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp,
        fontFeatureSettings = "tnum"
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.25.sp,
        fontFeatureSettings = "tnum"
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.3.sp,
        fontFeatureSettings = "tnum"
    )
)

val UdayaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object UdayaMotion {
    fun <T> expressiveSpring() = spring<T>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessLow
    )

    fun <T> chipSpring() = spring<T>(
        dampingRatio = Spring.DampingRatioMediumBouncy,
        stiffness = Spring.StiffnessMediumLow
    )
}

@Composable
fun UdayaTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    useDynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }

    val context = LocalContext.current
    val useDynamic = useDynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val colorScheme = when {
        useDynamic && darkTheme -> dynamicDarkColorScheme(context)
        useDynamic && !darkTheme -> dynamicLightColorScheme(context)
        darkTheme -> UdayaDarkColorScheme
        else -> UdayaLightColorScheme
    }

    val semanticColors = if (darkTheme) DarkAccents else LightAccents
    val accents = if (useDynamic) {
        UdayaAccents(
            vrat = colorScheme.primary,
            festival = colorScheme.secondary,
            india = colorScheme.tertiary,
            global = colorScheme.outline,
            sunArc = colorScheme.primary,
            moonGlow = colorScheme.secondary,
            auspiciousContainer = semanticColors.auspiciousContainer,
            onAuspiciousContainer = semanticColors.onAuspiciousContainer,
            cautionContainer = semanticColors.cautionContainer,
            onCautionContainer = semanticColors.onCautionContainer
        )
    } else {
        semanticColors
    }

    CompositionLocalProvider(LocalUdayaAccents provides accents) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = UdayaTypography,
            shapes = UdayaShapes,
            content = content
        )
    }
}
