package com.rubinakitchen.design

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
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * RUBINA KITCHEN — "Monochrome Editorial" design system.
 *
 * Pure gallery-white surfaces, deep obsidian ink, alabaster tonal washes,
 * and fine 1px hairlines so home-cooked food photography carries all the color.
 * Instrument Serif is used for display / headings; Inter for UI copy;
 * JetBrains Mono for tabular prices, order codes, and counters.
 */

object RubinaFonts {
    val Display: FontFamily = FontFamily(
        Font(R.font.instrument_serif_regular, FontWeight.Normal),
    )

    val Sans: FontFamily = FontFamily(
        Font(R.font.inter_regular, FontWeight.Normal),
        Font(R.font.inter_medium, FontWeight.Medium),
        Font(R.font.inter_semibold, FontWeight.SemiBold),
        Font(R.font.inter_bold, FontWeight.Bold),
        Font(R.font.inter_extrabold, FontWeight.ExtraBold),
    )

    val Mono: FontFamily = FontFamily(
        Font(R.font.jetbrains_mono_medium, FontWeight.Medium),
        Font(R.font.jetbrains_mono_semibold, FontWeight.SemiBold),
    )
}

/** Raw brand palette (kept for places that need literal brand colors). */
object RubinaColors {
    val Saffron = Color(0xFF0A0A0A)
    val SaffronDeep = Color(0xFF18181B)
    val SaffronSoft = Color(0xFFF4F4F5)
    val Forest = Color(0xFF0A0A0A)
    val ForestDeep = Color(0xFF18181B)
    val ForestSoft = Color(0xFFF4F4F5)
    val Terracotta = Color(0xFFDC2626)
    val TerracottaSoft = Color(0xFFFEE2E2)
    val Gold = Color(0xFF18181B)
    val Cream = Color(0xFFFFFFFF)
    val Ink = Color(0xFF0A0A0A)
    val VegGreen = Color(0xFF16A34A)
    val NonVegRed = Color(0xFFDC2626)
}

/**
 * Extra semantic tokens that Material 3's ColorScheme has no slot for.
 * Read with [MaterialTheme.rubina].
 * Property names are preserved for compatibility across app modules.
 */
@Immutable
data class RubinaExtra(
    val saffron: Color,
    val saffronDeep: Color,
    val saffronSoft: Color,
    val forest: Color,
    val forestDeep: Color,
    val forestSoft: Color,
    val terracotta: Color,
    val terracottaSoft: Color,
    val gold: Color,
    val veg: Color,
    val nonVeg: Color,
    val hairline: Color,
    val raised: Color,
    val ink: Color,
    val inkMuted: Color,
    val paper: Color,
    val isDark: Boolean,
)

private val LightExtra = RubinaExtra(
    saffron = Color(0xFF0A0A0A),
    saffronDeep = Color(0xFF18181B),
    saffronSoft = Color(0xFFF4F4F5),
    forest = Color(0xFF0A0A0A),
    forestDeep = Color(0xFF18181B),
    forestSoft = Color(0xFFF4F4F5),
    terracotta = Color(0xFFDC2626),
    terracottaSoft = Color(0xFFFEE2E2),
    gold = Color(0xFF18181B),
    veg = Color(0xFF16A34A),
    nonVeg = Color(0xFFDC2626),
    hairline = Color(0xFFE4E4E7),
    raised = Color(0xFFFFFFFF),
    ink = Color(0xFF0A0A0A),
    inkMuted = Color(0xFF6F6F78),
    paper = Color(0xFFFFFFFF),
    isDark = false,
)

private val DarkExtra = RubinaExtra(
    saffron = Color(0xFFF4F4F5),
    saffronDeep = Color(0xFFFAFAFA),
    saffronSoft = Color(0xFF1C1C1F),
    forest = Color(0xFFF4F4F5),
    forestDeep = Color(0xFFFAFAFA),
    forestSoft = Color(0xFF1C1C1F),
    terracotta = Color(0xFFF87171),
    terracottaSoft = Color(0xFF3F1515),
    gold = Color(0xFFF4F4F5),
    veg = Color(0xFF22C55E),
    nonVeg = Color(0xFFF87171),
    hairline = Color(0xFF27272A),
    raised = Color(0xFF111113),
    ink = Color(0xFFFAFAFA),
    inkMuted = Color(0xFFA1A1AA),
    paper = Color(0xFF0A0A0A),
    isDark = true,
)

private val LocalRubinaExtra = staticCompositionLocalOf { LightExtra }

/** Monochrome Editorial semantic colors, e.g. `MaterialTheme.rubina.ink`. */
val MaterialTheme.rubina: RubinaExtra
    @Composable
    @ReadOnlyComposable
    get() = LocalRubinaExtra.current

private val LightColors = lightColorScheme(
    primary = Color(0xFF0A0A0A),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF18181B),
    onPrimaryContainer = Color(0xFFFFFFFF),
    inversePrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFF52525B),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFF4F4F5),
    onSecondaryContainer = Color(0xFF0A0A0A),
    tertiary = Color(0xFF27272A),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF4F4F5),
    onTertiaryContainer = Color(0xFF18181B),
    background = Color(0xFFFFFFFF),
    onBackground = Color(0xFF0A0A0A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0A0A0A),
    surfaceVariant = Color(0xFFF4F4F5),
    onSurfaceVariant = Color(0xFF6F6F78),
    surfaceTint = Color(0xFF0A0A0A),
    inverseSurface = Color(0xFF18181B),
    inverseOnSurface = Color(0xFFFFFFFF),
    error = Color(0xFFDC2626),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF991B1B),
    outline = Color(0xFF71717A),
    outlineVariant = Color(0xFFE4E4E7),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceDim = Color(0xFFE4E4E7),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF7F7F5),
    surfaceContainer = Color(0xFFF4F4F5),
    surfaceContainerHigh = Color(0xFFE4E4E7),
    surfaceContainerHighest = Color(0xFFD4D4D8),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFF4F4F5),
    onPrimary = Color(0xFF0A0A0A),
    primaryContainer = Color(0xFF27272A),
    onPrimaryContainer = Color(0xFFFAFAFA),
    inversePrimary = Color(0xFF0A0A0A),
    secondary = Color(0xFFA1A1AA),
    onSecondary = Color(0xFF0A0A0A),
    secondaryContainer = Color(0xFF1C1C1F),
    onSecondaryContainer = Color(0xFFFAFAFA),
    tertiary = Color(0xFFD4D4D8),
    onTertiary = Color(0xFF0A0A0A),
    tertiaryContainer = Color(0xFF1C1C1F),
    onTertiaryContainer = Color(0xFFFAFAFA),
    background = Color(0xFF0A0A0A),
    onBackground = Color(0xFFFAFAFA),
    surface = Color(0xFF111113),
    onSurface = Color(0xFFFAFAFA),
    surfaceVariant = Color(0xFF18181B),
    onSurfaceVariant = Color(0xFFA1A1AA),
    surfaceTint = Color(0xFFF4F4F5),
    inverseSurface = Color(0xFFFAFAFA),
    inverseOnSurface = Color(0xFF18181B),
    error = Color(0xFFF87171),
    onError = Color(0xFF450A0A),
    errorContainer = Color(0xFF3F1515),
    onErrorContainer = Color(0xFFFECACA),
    outline = Color(0xFF52525B),
    outlineVariant = Color(0xFF27272A),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF18181B),
    surfaceDim = Color(0xFF09090B),
    surfaceContainerLowest = Color(0xFF09090B),
    surfaceContainerLow = Color(0xFF141416),
    surfaceContainer = Color(0xFF18181B),
    surfaceContainerHigh = Color(0xFF27272A),
    surfaceContainerHighest = Color(0xFF3F3F46),
)

private val RubinaTypography = Typography(
    // Display & headings — Instrument Serif
    displayLarge = TextStyle(fontFamily = RubinaFonts.Display, fontSize = 40.sp, lineHeight = 44.sp, fontWeight = FontWeight.Normal, letterSpacing = (-0.5).sp),
    displayMedium = TextStyle(fontFamily = RubinaFonts.Display, fontSize = 36.sp, lineHeight = 40.sp, fontWeight = FontWeight.Normal, letterSpacing = (-0.4).sp),
    displaySmall = TextStyle(fontFamily = RubinaFonts.Display, fontSize = 32.sp, lineHeight = 36.sp, fontWeight = FontWeight.Normal, letterSpacing = (-0.4).sp),
    headlineLarge = TextStyle(fontFamily = RubinaFonts.Display, fontSize = 28.sp, lineHeight = 32.sp, fontWeight = FontWeight.Normal, letterSpacing = (-0.25).sp),
    headlineMedium = TextStyle(fontFamily = RubinaFonts.Display, fontSize = 24.sp, lineHeight = 28.sp, fontWeight = FontWeight.Normal, letterSpacing = (-0.15).sp),
    headlineSmall = TextStyle(fontFamily = RubinaFonts.Display, fontSize = 20.sp, lineHeight = 24.sp, fontWeight = FontWeight.Normal, letterSpacing = 0.sp),
    // Titles & body — Inter
    titleLarge = TextStyle(fontFamily = RubinaFonts.Sans, fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontFamily = RubinaFonts.Sans, fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontFamily = RubinaFonts.Sans, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontFamily = RubinaFonts.Sans, fontSize = 15.sp, lineHeight = 22.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontFamily = RubinaFonts.Sans, fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontFamily = RubinaFonts.Sans, fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Normal, letterSpacing = 0.1.sp),
    labelLarge = TextStyle(fontFamily = RubinaFonts.Sans, fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.1.sp),
    labelMedium = TextStyle(fontFamily = RubinaFonts.Sans, fontSize = 12.sp, lineHeight = 14.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.25.sp),
    labelSmall = TextStyle(fontFamily = RubinaFonts.Sans, fontSize = 11.sp, lineHeight = 14.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.25.sp),
)

val MonoFont: FontFamily = RubinaFonts.Mono

private val RubinaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun RubinaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalRubinaExtra provides if (darkTheme) DarkExtra else LightExtra) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = RubinaTypography,
            shapes = RubinaShapes,
            content = content,
        )
    }
}
