package com.shafii.encyclopedia.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import com.shafii.encyclopedia.model.ReadingTheme

@Immutable
data class ShafiiExtendedColors(
    val emeraldDeep: Color,
    val emeraldContainer: Color,
    val goldAccent: Color,
    val goldContainer: Color,
    val quoteBackground: Color,
    val quoteBorder: Color,
    val cardBorder: Color,
    val oldOpinionBg: Color,
    val oldOpinionAccent: Color,
    val newOpinionBg: Color,
    val newOpinionAccent: Color,
    val verifiedPrimary: Color,
    val verifiedSecondary: Color,
    val warningAmber: Color,
    val mutedText: Color,
    val heroGradientStart: Color,
    val heroGradientEnd: Color
)

private val ParchmentExtended = ShafiiExtendedColors(
    emeraldDeep = Color(0xFF0F4C3A),
    emeraldContainer = Color(0xFFE4F1EC),
    goldAccent = Color(0xFFA67828),
    goldContainer = Color(0xFFF9F1DF),
    quoteBackground = Color(0xFFF4EFE4),
    quoteBorder = Color(0xFFC9A052),
    cardBorder = Color(0xFFE6DEC9),
    oldOpinionBg = Color(0xFFFAF1EA),
    oldOpinionAccent = Color(0xFF8C4A27),
    newOpinionBg = Color(0xFFEAF4EF),
    newOpinionAccent = Color(0xFF0F5943),
    verifiedPrimary = Color(0xFF146C43),
    verifiedSecondary = Color(0xFF1B5E7A),
    warningAmber = Color(0xFFB56B15),
    mutedText = Color(0xFF5D655F),
    heroGradientStart = Color(0xFF0C3E2F),
    heroGradientEnd = Color(0xFF19634D)
)

private val SepiaExtended = ShafiiExtendedColors(
    emeraldDeep = Color(0xFF1C4A3B),
    emeraldContainer = Color(0xFFE4E2D0),
    goldAccent = Color(0xFF966B1F),
    goldContainer = Color(0xFFEDE2C8),
    quoteBackground = Color(0xFFECE2CC),
    quoteBorder = Color(0xFFB88A3B),
    cardBorder = Color(0xFFD9CCA9),
    oldOpinionBg = Color(0xFFF0E2D3),
    oldOpinionAccent = Color(0xFF7D4020),
    newOpinionBg = Color(0xFFE3EAD8),
    newOpinionAccent = Color(0xFF1B543E),
    verifiedPrimary = Color(0xFF1B6441),
    verifiedSecondary = Color(0xFF26576E),
    warningAmber = Color(0xFF9F5E11),
    mutedText = Color(0xFF5D5342),
    heroGradientStart = Color(0xFF193C30),
    heroGradientEnd = Color(0xFF295B4A)
)

private val NightExtended = ShafiiExtendedColors(
    emeraldDeep = Color(0xFF4FC39B),
    emeraldContainer = Color(0xFF162D26),
    goldAccent = Color(0xFFD9AE5F),
    goldContainer = Color(0xFF2B2416),
    quoteBackground = Color(0xFF15201D),
    quoteBorder = Color(0xFF9E7B3B),
    cardBorder = Color(0xFF23332E),
    oldOpinionBg = Color(0xFF241A15),
    oldOpinionAccent = Color(0xFFE0986E),
    newOpinionBg = Color(0xFF132620),
    newOpinionAccent = Color(0xFF5CCBA5),
    verifiedPrimary = Color(0xFF57C998),
    verifiedSecondary = Color(0xFF6BB5D6),
    warningAmber = Color(0xFFE5A44D),
    mutedText = Color(0xFF9FB0A9),
    heroGradientStart = Color(0xFF0B251D),
    heroGradientEnd = Color(0xFF153D31)
)

val LocalShafiiColors = staticCompositionLocalOf { ParchmentExtended }

private val ParchmentColorScheme = lightColorScheme(
    primary = Color(0xFF0F4C3A),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD8EFE6),
    onPrimaryContainer = Color(0xFF06291F),
    secondary = Color(0xFFB0802F),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF8ECD4),
    onSecondaryContainer = Color(0xFF3E2904),
    tertiary = Color(0xFF245B6E),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFFAF7F0),
    onBackground = Color(0xFF1A221E),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1A221E),
    surfaceVariant = Color(0xFFF1ECE0),
    onSurfaceVariant = Color(0xFF4F5954),
    outline = Color(0xFFD9D0BC)
)

private val SepiaColorScheme = lightColorScheme(
    primary = Color(0xFF1C4A3B),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFDDE6D5),
    onPrimaryContainer = Color(0xFF0D2920),
    secondary = Color(0xFF9C6F22),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEDE0C4),
    onSecondaryContainer = Color(0xFF3A2605),
    background = Color(0xFFF4ECD8),
    onBackground = Color(0xFF2B2418),
    surface = Color(0xFFFAF3E3),
    onSurface = Color(0xFF2B2418),
    surfaceVariant = Color(0xFFE9DEC5),
    onSurfaceVariant = Color(0xFF5C503D),
    outline = Color(0xFFD1C2A3)
)

private val NightColorScheme = darkColorScheme(
    primary = Color(0xFF54C49D),
    onPrimary = Color(0xFF05291E),
    primaryContainer = Color(0xFF133A2E),
    onPrimaryContainer = Color(0xFFC2F2DF),
    secondary = Color(0xFFDDB264),
    onSecondary = Color(0xFF2E2005),
    secondaryContainer = Color(0xFF362A14),
    onSecondaryContainer = Color(0xFFF8E2B4),
    background = Color(0xFF0E1715),
    onBackground = Color(0xFFE7EFEA),
    surface = Color(0xFF15201D),
    onSurface = Color(0xFFE7EFEA),
    surfaceVariant = Color(0xFF1D2B27),
    onSurfaceVariant = Color(0xFFA6B7B0),
    outline = Color(0xFF2D3F39)
)

private val ShafiiTypography = Typography(
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 36.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 32.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 27.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 22.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp
    )
)

@Composable
fun ShafiiEncyclopediaTheme(
    readingTheme: ReadingTheme = ReadingTheme.PARCHMENT,
    content: @Composable () -> Unit
) {
    val (colorScheme, extended) = when (readingTheme) {
        ReadingTheme.PARCHMENT -> ParchmentColorScheme to ParchmentExtended
        ReadingTheme.SEPIA -> SepiaColorScheme to SepiaExtended
        ReadingTheme.NIGHT -> NightColorScheme to NightExtended
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalShafiiColors provides extended
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = ShafiiTypography,
            content = content
        )
    }
}
