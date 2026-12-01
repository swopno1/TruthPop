package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

@Immutable
data class TruthPopSemanticColors(
    val truthAccent: Color,
    val truthCardBg: Color,
    val truthShareBg: Color,
    val dareAccent: Color,
    val dareCardBg: Color,
    val dareShareBg: Color,
    val randomAccent: Color,
    val subCardBg: Color,
    val subCardBorder: Color,
    val hintBg: Color,
    val hintBorder: Color,
    val hintText: Color,
    val cardPrimaryText: Color,
    val cardSecondaryText: Color,
    val cardMetaText: Color
)

private val LightSemanticColors = TruthPopSemanticColors(
    truthAccent = TruthColor,
    truthCardBg = TruthCardSurfaceLight,
    truthShareBg = TruthShareSurfaceLight,
    dareAccent = DareColor,
    dareCardBg = DareCardSurfaceLight,
    dareShareBg = DareShareSurfaceLight,
    randomAccent = RandomColor,
    subCardBg = LightSubCardSurface,
    subCardBorder = LightSubCardBorder,
    hintBg = LightHintBg,
    hintBorder = LightHintBorder,
    hintText = LightHintText,
    cardPrimaryText = LightOnSurface,
    cardSecondaryText = Color(0xFF1E293B),
    cardMetaText = Color(0xFF334155)
)

private val DarkSemanticColors = TruthPopSemanticColors(
    truthAccent = TruthColorDark,
    truthCardBg = TruthCardSurfaceDark,
    truthShareBg = TruthShareSurfaceDark,
    dareAccent = DareColorDark,
    dareCardBg = DareCardSurfaceDark,
    dareShareBg = DareShareSurfaceDark,
    randomAccent = RandomColorDark,
    subCardBg = DarkSubCardSurface,
    subCardBorder = DarkSubCardBorder,
    hintBg = DarkHintBg,
    hintBorder = DarkHintBorder,
    hintText = DarkHintText,
    cardPrimaryText = DarkOnSurface,
    cardSecondaryText = Color(0xFFE2E8F0),
    cardMetaText = Color(0xFFCBD5E1)
)

val LocalTruthPopColors = staticCompositionLocalOf { LightSemanticColors }

private val DarkColorScheme = darkColorScheme(
    primary = NeonPurpleLight,
    onPrimary = Color(0xFF1B093B),
    primaryContainer = DeepViolet,
    onPrimaryContainer = Color(0xFFEDE9FE),
    secondary = RandomColorDark,
    onSecondary = Color(0xFF3E0521),
    secondaryContainer = Color(0xFF5B1136),
    onSecondaryContainer = Color(0xFFFFD8E9),
    tertiary = ElectricCyan,
    onTertiary = Color(0xFF002730),
    tertiaryContainer = Color(0xFF083F4C),
    onTertiaryContainer = Color(0xFFCFFAFE),
    background = DarkBg,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = Color(0xFF584A84),
    outlineVariant = DarkOutlineVariant
)

private val LightColorScheme = lightColorScheme(
    primary = NeonPurple,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEDE9FE),
    onPrimaryContainer = Color(0xFF2E1065),
    secondary = NeonPink,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFCE7F3),
    onSecondaryContainer = Color(0xFF500724),
    tertiary = Color(0xFF0284C7),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFE0F2FE),
    onTertiaryContainer = Color(0xFF0C4A6E),
    background = LightBg,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = Color(0xFF8C82AD),
    outlineVariant = LightOutlineVariant
)

object TruthPopTheme {
    val colors: TruthPopSemanticColors
        @Composable
        @ReadOnlyComposable
        get() = LocalTruthPopColors.current
}

@Composable
fun TruthPopTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

    CompositionLocalProvider(LocalTruthPopColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
