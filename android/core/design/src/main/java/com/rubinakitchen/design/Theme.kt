package com.rubinakitchen.design

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object RubinaColors {
    val VegGreen = Color(0xFF16A34A)
    val NonVegRed = Color(0xFFDC2626)

    val LightPrimary = Color(0xFF00652C)
    val LightOnPrimary = Color(0xFFFFFFFF)
    val LightPrimaryContainer = Color(0xFFD8F3E1)
    val LightOnPrimaryContainer = Color(0xFF003916)
    val LightSecondary = Color(0xFF191C1A)
    val LightOnSecondary = Color(0xFFFFFFFF)
    val LightSecondaryContainer = Color(0xFFE1E3DF)
    val LightOnSecondaryContainer = Color(0xFF191C1A)
    val LightError = Color(0xFFBF0715)
    val LightErrorContainer = Color(0xFFFFDAD6)
    val LightOnErrorContainer = Color(0xFF93000B)
    val LightSurface = Color(0xFFF8FAF6)
    val LightSurfaceLowest = Color(0xFFFFFFFF)
    val LightSurfaceLow = Color(0xFFF0F3EE)
    val LightSurfaceContainer = Color(0xFFE8ECE6)
    val LightSurfaceVariant = Color(0xFFDAE6D7)
    val LightOnSurface = Color(0xFF191C1A)
    val LightOnSurfaceVariant = Color(0xFF3F493F)
    val LightOutline = Color(0xFF6F7A6E)
    val LightOutlineVariant = Color(0xFFC5CFC3)

    val DarkPrimary = Color(0xFF79DB8D)
    val DarkOnPrimary = Color(0xFF003916)
    val DarkPrimaryContainer = Color(0xFF15803D)
    val DarkOnPrimaryContainer = Color(0xFFD3FFD5)
    val DarkSecondary = Color(0xFFE1E3DF)
    val DarkOnSecondary = Color(0xFF141715)
    val DarkSecondaryContainer = Color(0xFF282B28)
    val DarkOnSecondaryContainer = Color(0xFFE1E3DF)
    val DarkError = Color(0xFFFFB4AB)
    val DarkErrorContainer = Color(0xFF93000B)
    val DarkOnErrorContainer = Color(0xFFFFDAD6)
    val DarkSurface = Color(0xFF0C0F0D)
    val DarkSurfaceLowest = Color(0xFF141815)
    val DarkSurfaceLow = Color(0xFF191E1B)
    val DarkSurfaceContainer = Color(0xFF1F2521)
    val DarkSurfaceVariant = Color(0xFF293329)
    val DarkOnSurface = Color(0xFFE8ECE8)
    val DarkOnSurfaceVariant = Color(0xFFBECABC)
    val DarkOutline = Color(0xFF889487)
    val DarkOutlineVariant = Color(0xFF2F3A30)
}

private val LightColors = lightColorScheme(
    primary = RubinaColors.LightPrimary,
    onPrimary = RubinaColors.LightOnPrimary,
    primaryContainer = RubinaColors.LightPrimaryContainer,
    onPrimaryContainer = RubinaColors.LightOnPrimaryContainer,
    secondary = RubinaColors.LightSecondary,
    onSecondary = RubinaColors.LightOnSecondary,
    secondaryContainer = RubinaColors.LightSecondaryContainer,
    onSecondaryContainer = RubinaColors.LightOnSecondaryContainer,
    error = RubinaColors.LightError,
    errorContainer = RubinaColors.LightErrorContainer,
    onErrorContainer = RubinaColors.LightOnErrorContainer,
    background = RubinaColors.LightSurface,
    onBackground = RubinaColors.LightOnSurface,
    surface = RubinaColors.LightSurface,
    onSurface = RubinaColors.LightOnSurface,
    surfaceVariant = RubinaColors.LightSurfaceVariant,
    onSurfaceVariant = RubinaColors.LightOnSurfaceVariant,
    surfaceContainerLowest = RubinaColors.LightSurfaceLowest,
    surfaceContainerLow = RubinaColors.LightSurfaceLow,
    surfaceContainer = RubinaColors.LightSurfaceContainer,
    outline = RubinaColors.LightOutline,
    outlineVariant = RubinaColors.LightOutlineVariant,
)

private val DarkColors = darkColorScheme(
    primary = RubinaColors.DarkPrimary,
    onPrimary = RubinaColors.DarkOnPrimary,
    primaryContainer = RubinaColors.DarkPrimaryContainer,
    onPrimaryContainer = RubinaColors.DarkOnPrimaryContainer,
    secondary = RubinaColors.DarkSecondary,
    onSecondary = RubinaColors.DarkOnSecondary,
    secondaryContainer = RubinaColors.DarkSecondaryContainer,
    onSecondaryContainer = RubinaColors.DarkOnSecondaryContainer,
    error = RubinaColors.DarkError,
    errorContainer = RubinaColors.DarkErrorContainer,
    onErrorContainer = RubinaColors.DarkOnErrorContainer,
    background = RubinaColors.DarkSurface,
    onBackground = RubinaColors.DarkOnSurface,
    surface = RubinaColors.DarkSurface,
    onSurface = RubinaColors.DarkOnSurface,
    surfaceVariant = RubinaColors.DarkSurfaceVariant,
    onSurfaceVariant = RubinaColors.DarkOnSurfaceVariant,
    surfaceContainerLowest = RubinaColors.DarkSurfaceLowest,
    surfaceContainerLow = RubinaColors.DarkSurfaceLow,
    surfaceContainer = RubinaColors.DarkSurfaceContainer,
    outline = RubinaColors.DarkOutline,
    outlineVariant = RubinaColors.DarkOutlineVariant,
)

private val RubinaTypography = Typography(
    displaySmall = TextStyle(fontSize = 28.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.25).sp),
    headlineMedium = TextStyle(fontSize = 24.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp),
    headlineSmall = TextStyle(fontSize = 20.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold),
    titleLarge = TextStyle(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 16.sp, lineHeight = 22.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 16.sp, lineHeight = 24.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontSize = 14.sp, lineHeight = 20.sp, fontWeight = FontWeight.SemiBold),
    labelMedium = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.SemiBold),
    labelSmall = TextStyle(fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Medium),
)

val MonoFont = FontFamily.Monospace

private val RubinaShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun RubinaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = RubinaTypography,
        shapes = RubinaShapes,
        content = content,
    )
}
