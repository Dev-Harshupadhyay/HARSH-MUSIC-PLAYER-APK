package fr.spotifeur.ui.theme

import androidx.compose.ui.graphics.Color
import fr.spotifeur.data.preferences.HarshExperience
import org.junit.Assert.*
import org.junit.Test

class HarshAppearanceTest {
    @Test fun greenIdentityHasBlackBackgroundAndNoPurpleFixedRoles() {
        val p = harshColorScheme(HarshExperience(appearance = "green_dark"))
        assertEquals(Color(0xFF1ED760), p.primary)
        assertEquals(p.primary, p.tertiaryFixedDim)
        assertEquals(p.primary, p.secondaryFixedDim)
        assertEquals(Color(0xFF000804), p.background)
    }
    @Test fun animeDarkUsesCinematicBackgroundAndReadableText() {
        val p = harshColorScheme(HarshExperience(appearance = "anime_dark"))
        assertEquals(Color(0xFF05020C), p.background)
        assertEquals(Color(0xFF10091C), p.surface)
        assertEquals(p.onSurface, p.onPrimaryContainer)
    }
    @Test fun animeLightKeepsThePurpleIdentityWithLightSurfaces() {
        val p = harshColorScheme(HarshExperience(appearance = "anime_light"))
        assertEquals(Color(0xFFFCF8FF), p.background)
        assertEquals(Color(0xFF780AF4), p.primary)
        assertEquals(Color.White, p.surface)
    }

    @Test fun liquidGlassThemeUsesDarkVioletGlassTints() {
        val p = harshColorScheme(HarshExperience(appearance = "liquid_glass"))
        assertEquals(Color.Black, p.onPrimary)
        assertEquals(Color.Black, p.onSecondary)
        assertEquals(Color(0xFF080613), p.background)
        assertTrue(p.surface.alpha < 1f)
        assertTrue(p.surfaceContainerHigh.alpha < 1f)
        assertTrue(HarshExperience(appearance = "liquid_glass").liquidGlass)
    }
}
