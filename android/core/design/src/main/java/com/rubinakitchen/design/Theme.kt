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
import com.rubinakitchen.design.R

/**
 * RUBINA KITCHEN — "Warm Ghar" design system.
 *
 * Cream paper, saffron, forest green and a warm serif.
 * DM Serif Display is used only for greetings / big titles; Poppins carries everything else.
 */

object RubinaFonts {
    val Display: FontFamily = FontFamily(
        Font(R.font.dm_serif_display, FontWeight.Normal),
    )

    val Sans: FontFamily = FontFamily(
        Font(R.font.poppins_regular, FontWeight.Normal),
        Font(R.font.poppins_medium, FontWeight.Medium),
        Font(R.font.poppins_semibold, FontWeight.SemiBold),
        Font(R.font.poppins_bold, FontWeight.Bold),
        Font(R.font.poppins_extrabold, FontWeight.ExtraBold),
    )
}

/** Raw brand palette (kept for places that need literal brand colors). */
object RubinaColors {
    val Saffron = Color(0xFFD9640F)
    val SaffronDeep = Color(0xFFA94A06)
    val SaffronSoft = Color(0xFFFBE2C9)
    val Forest = Color(0xFF14532D)
    val ForestDeep = Color(0xFF0B3B1F)
    val ForestSoft = Color(0xFFDDF1E2)
    val Terracotta = Color(0xFFB4442F)
    val TerracottaSoft = Color(0xFFF8DED7)
    val Gold = Color(0xFFE9A23B)
    val Cream = Color(0xFFFAF3E7)
    val Ink = Color(0xFF221A11)
    val VegGreen = Color(0xFF2F7D32)
    val NonVegRed = Color(0xFFB3261E)
}

/**
 * Extra semantic tokens that Material 3's ColorScheme has no slot for.
 * Read with [MaterialTheme.rubina].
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
    saffron = Color(0xFFD9640F),
    saffronDeep = Color(0xFFA94A06),
    saffronSoft = Color(0xFFFBE2C9),
    forest = Color(0xFF14532D),
    forestDeep = Color(0xFF0B3B1F),
    forestSoft = Color(0xFFDDF1E2),
    terracotta = Color(0xFFB4442F),
    terracottaSoft = Color(0xFFF8DED7),
    gold = Color(0xFFE9A23B),
    veg = Color(0xFF2F7D32),
    nonVeg = Color(0xFFB3261E),
    hairline = Color(0xFFE9DBC6),
    raised = Color(0xFFFFFDF9),
    ink = Color(0xFF221A11),
    inkMuted = Color(0xFF6F6353),
    paper = Color(0xFFFAF3E7),
    isDark = false,
)

private val DarkExtra = RubinaExtra(
    saffron = Color(0xFFFFA95C),
    saffronDeep = Color(0xFFFFC08A),
    saffronSoft = Color(0xFF3B2613),
    forest = Color(0xFF8FD6A5),
    forestDeep = Color(0xFFA9E5BC),
    forestSoft = Color(0xFF16301F),
    terracotta = Color(0xFFEE9A85),
    terracottaSoft = Color(0xFF3B1F19),
    gold = Color(0xFFF2B95E),
    veg = Color(0xFF7BD88F),
    nonVeg = Color(0xFFFF9B8F),
    hairline = Color(0xFF3A2F22),
    raised = Color(0xFF1F1810),
    ink = Color(0xFFF7EEE1),
    inkMuted = Color(0xFFB6A794),
    paper = Color(0xFF141009),
    isDark = true,
)

private val LocalRubinaExtra = staticCompositionLocalOf { LightExtra }

/** Warm Ghar semantic colors, e.g. `MaterialTheme.rubina.saffron`. */
val MaterialTheme.rubina: RubinaExtra
    @Composable
    @ReadOnlyComposable
    get() = LocalRubinaExtra.current

private val LightColors = lightColorScheme(
    primary = Color(0xFFD9640F),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFBE2C9),
    onPrimaryContainer = Color(0xFF7A3402),
    inversePrimary = Color(0xFFFFB783),
    secondary = Color(0xFF14532D),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDDF1E2),
    onSecondaryContainer = Color(0xFF0B3B1F),
    tertiary = Color(0xFFB4442F),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFF8DED7),
    onTertiaryContainer = Color(0xFF5C1E12),
    background = Color(0xFFFAF3E7),
    onBackground = Color(0xFF221A11),
    surface = Color(0xFFFFFDF9),
    onSurface = Color(0xFF221A11),
    surfaceVariant = Color(0xFFF6ECDD),
    onSurfaceVariant = Color(0xFF6F6353),
    surfaceTint = Color(0xFFD9640F),
    inverseSurface = Color(0xFF322A20),
    inverseOnSurface = Color(0xFFFBF1E4),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF8DED7),
    onErrorContainer = Color(0xFF5C1E12),
    outline = Color(0xFF8A7A64),
    outlineVariant = Color(0xFFE9DBC6),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFFFFFDF9),
    surfaceDim = Color(0xFFEFE4D2),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFDF9),
    surfaceContainer = Color(0xFFF8EFE1),
    surfaceContainerHigh = Color(0xFFF3E8D6),
    surfaceContainerHighest = Color(0xFFEFE2CD),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFFA95C),
    onPrimary = Color(0xFF4B2300),
    primaryContainer = Color(0xFF3B2613),
    onPrimaryContainer = Color(0xFFFFD9B8),
    inversePrimary = Color(0xFFA94A06),
    secondary = Color(0xFF8FD6A5),
    onSecondary = Color(0xFF0A3418),
    secondaryContainer = Color(0xFF16301F),
    onSecondaryContainer = Color(0xFFAEECC2),
    tertiary = Color(0xFFEE9A85),
    onTertiary = Color(0xFF4A1508),
    tertiaryContainer = Color(0xFF3B1F19),
    onTertiaryContainer = Color(0xFFFFD9D0),
    background = Color(0xFF141009),
    onBackground = Color(0xFFF7EEE1),
    surface = Color(0xFF1F1810),
    onSurface = Color(0xFFF7EEE1),
    surfaceVariant = Color(0xFF2A2117),
    onSurfaceVariant = Color(0xFFC9B9A3),
    surfaceTint = Color(0xFFFFA95C),
    inverseSurface = Color(0xFFF7EEE1),
    inverseOnSurface = Color(0xFF322A20),
    error = Color(0xFFFFB4A8),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF5C1E12),
    onErrorContainer = Color(0xFFFFDAD5),
    outline = Color(0xFF8B7B66),
    outlineVariant = Color(0xFF3A2F22),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF2A2117),
    surfaceDim = Color(0xFF141009),
    surfaceContainerLowest = Color(0xFF181209),
    surfaceContainerLow = Color(0xFF1F1810),
    surfaceContainer = Color(0xFF241C13),
    surfaceContainerHigh = Color(0xFF2A2117),
    surfaceContainerHighest = Color(0xFF33291E),
)

private val RubinaTypography = Typography(
    // Display & headings — warm serif
    displayLarge = TextStyle(fontFamily = RubinaFonts.Display, fontSize = 42.sp, lineHeight = 46.sp, fontWeight = FontWeight.Normal, letterSpacing = (-0.4).sp),
    displayMedium = TextStyle(fontFamily = RubinaFonts.Display, fontSize = 36.sp, lineHeight = 40.sp, fontWeight = FontWeight.Normal, letterSpacing = (-0.3).sp),
    displaySmall = TextStyle(fontFamily = RubinaFonts.Display, fontSize = 30.sp, lineHeight = 34.sp, fontWeight = FontWeight.Normal, letterSpacing = (-0.2).sp),
    headlineLarge = TextStyle(fontFamily = RubinaFonts.Display, fontSize = 28.sp, lineHeight = 32.sp, fontWeight = FontWeight.Normal, letterSpacing = (-0.2).sp),
    headlineMedium = TextStyle(fontFamily = RubinaFonts.Display, fontSize = 24.sp, lineHeight = 28.sp, fontWeight = FontWeight.Normal, letterSpacing = (-0.1).sp),
    headlineSmall = TextStyle(fontFamily = RubinaFonts.Display, fontSize = 21.sp, lineHeight = 26.sp, fontWeight = FontWeight.Normal),
    // Titles & body — Poppins
    titleLarge = TextStyle(fontFamily = RubinaFonts.Sans, fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontFamily = RubinaFonts.Sans, fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.SemiBold),
    titleSmall = TextStyle(fontFamily = RubinaFonts.Sans, fontSize = 13.sp, lineHeight = 18.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontFamily = RubinaFonts.Sans, fontSize = 15.sp, lineHeight = 23.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontFamily = RubinaFonts.Sans, fontSize = 13.sp, lineHeight = 20.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontFamily = RubinaFonts.Sans, fontSize = 11.5.sp, lineHeight = 17.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontFamily = RubinaFonts.Sans, fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.1.sp),
    labelMedium = TextStyle(fontFamily = RubinaFonts.Sans, fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.1.sp),
    labelSmall = TextStyle(fontFamily = RubinaFonts.Sans, fontSize = 10.sp, lineHeight = 14.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
)

val MonoFont = FontFamily.Monospace

private val RubinaShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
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
