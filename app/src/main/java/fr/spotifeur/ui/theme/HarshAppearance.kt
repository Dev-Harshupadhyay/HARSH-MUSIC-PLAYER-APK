package fr.spotifeur.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import fr.spotifeur.data.preferences.HarshExperience

val LocalHarshAppearance = staticCompositionLocalOf { HarshExperience() }

/** Explicit palettes: device wallpaper and song art cannot silently change brand identity. */
fun harshColorScheme(profile: HarshExperience): ColorScheme {
    val dark = profile.dark
    val green = profile.green
    val glass = profile.liquidGlass
    val accent = Color(if (green) 0xFF1ED760 else if (glass) 0xFFD6A7FF else if (dark) 0xFFB52CFF else 0xFF780AF4)
    val control = Color(if (green) 0xFF1ED760 else if (glass) 0xFFAA64FF else 0xFF8B00FF)
    val background = Color(if (dark) { if (green) 0xFF000804 else if (glass) 0xFF080613 else 0xFF05020C } else { if (green) 0xFFFFFFFF else 0xFFFCF8FF })
    val surface = Color(if (glass) 0xB71A1428 else if (dark) { if (green) 0xFF07130D else 0xFF10091C } else 0xFFFFFFFF)
    val raised = Color(if (glass) 0xAA3A2C50 else if (dark) { if (green) 0xFF102019 else 0xFF201332 } else { if (green) 0xFFF0F6F1 else 0xFFF0E7FC })
    val text = Color(if (dark) 0xFFF9F7FF else 0xFF16111E)
    val secondary = Color(if (dark) 0xFFBDB5C9 else 0xFF645C70)
    val base = if (dark) darkColorScheme() else lightColorScheme()
    return base.copy(
        primary = accent, onPrimary = if (green || glass) Color.Black else Color.White,
        primaryContainer = raised, onPrimaryContainer = text,
        secondary = accent, onSecondary = if (green || glass) Color.Black else Color.White,
        secondaryContainer = raised, onSecondaryContainer = text,
        tertiary = accent, onTertiary = if (green || glass) Color.Black else Color.White,
        tertiaryContainer = raised, onTertiaryContainer = text,
        primaryFixed = raised, primaryFixedDim = accent, onPrimaryFixed = text, onPrimaryFixedVariant = text,
        secondaryFixed = raised, secondaryFixedDim = accent, onSecondaryFixed = text, onSecondaryFixedVariant = text,
        tertiaryFixed = raised, tertiaryFixedDim = accent, onTertiaryFixed = if (green || glass) Color.Black else Color.White, onTertiaryFixedVariant = text,
        background = background, onBackground = text,
        surface = surface, onSurface = text, onSurfaceVariant = secondary,
        surfaceVariant = raised, surfaceTint = accent,
        surfaceContainerLowest = background, surfaceContainerLow = surface,
        surfaceContainer = surface, surfaceContainerHigh = raised, surfaceContainerHighest = raised,
        surfaceBright = raised, surfaceDim = background,
        outline = secondary.copy(alpha = .65f), outlineVariant = secondary.copy(alpha = .22f),
        inverseSurface = text, inverseOnSurface = background, inversePrimary = control,
    )
}
