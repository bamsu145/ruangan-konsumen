package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkErrorContainer = androidx.compose.ui.graphics.Color(0xFF5A1E19)

private val RuangPasDarkColorScheme = darkColorScheme(
    primary = DarkTerracotta,
    onPrimary = DarkWalnutBg,
    primaryContainer = TerracottaDark,
    onPrimaryContainer = TerracottaLight,
    secondary = DarkSlateTeal,
    onSecondary = DarkWalnutBg,
    secondaryContainer = SlateTealDark,
    onSecondaryContainer = SlateTealLight,
    tertiary = DarkHoneyOak,
    onTertiary = DarkWalnutBg,
    tertiaryContainer = HoneyOakOnContainer,
    onTertiaryContainer = HoneyOakLight,
    background = DarkWalnutBg,
    onBackground = DarkInk,
    surface = DarkWalnutSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkWalnutSurfaceHigh,
    onSurfaceVariant = DarkMutedInk,
    surfaceContainerLowest = DarkWalnutBg,
    surfaceContainerLow = DarkWalnutSurface,
    surfaceContainer = DarkWalnutSurfaceHigh,
    surfaceContainerHigh = DarkWalnutSurfaceHighest,
    surfaceContainerHighest = DarkOutline,
    outline = DarkOutline,
    outlineVariant = DarkWalnutSurfaceHighest,
    error = CollisionCoral,
    onError = IvorySurface,
    errorContainer = DarkErrorContainer,
    onErrorContainer = CollisionCoralContainer
)

private val RuangPasLightColorScheme = lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = IvorySurface,
    primaryContainer = TerracottaLight,
    onPrimaryContainer = TerracottaOnContainer,
    secondary = SlateTealSecondary,
    onSecondary = IvorySurface,
    secondaryContainer = SlateTealLight,
    onSecondaryContainer = SlateTealOnContainer,
    tertiary = HoneyOakTertiary,
    onTertiary = IvorySurface,
    tertiaryContainer = HoneyOakLight,
    onTertiaryContainer = HoneyOakOnContainer,
    background = LinenBackground,
    onBackground = CharcoalInk,
    surface = IvorySurface,
    onSurface = CharcoalInk,
    surfaceVariant = TravertineSurfaceVariant,
    onSurfaceVariant = WarmMutedInk,
    surfaceContainerLowest = IvorySurface,
    surfaceContainerLow = WarmContainerLow,
    surfaceContainer = TravertineSurfaceVariant,
    surfaceContainerHigh = WarmContainerHigh,
    surfaceContainerHighest = WarmContainerHighest,
    outline = HairlineOutline,
    outlineVariant = HairlineOutlineVariant,
    error = CollisionCoral,
    onError = IvorySurface,
    errorContainer = CollisionCoralContainer,
    onErrorContainer = androidx.compose.ui.graphics.Color(0xFF5C150F)
)

@Composable
fun RuangPasTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) RuangPasDarkColorScheme else RuangPasLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = RuangPasTypography,
        shapes = RuangPasShapes,
        content = content
    )
}
