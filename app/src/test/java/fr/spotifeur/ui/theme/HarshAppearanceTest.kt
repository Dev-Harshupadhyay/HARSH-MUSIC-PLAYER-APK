package fr.spotifeur.ui.theme

import androidx.compose.ui.graphics.Color
import fr.spotifeur.data.preferences.HarshExperience
import org.junit.Assert.*
import org.junit.Test

class HarshAppearanceTest {
    @Test fun greenIdentityDoesNotLeakPurpleFixedRoles() {
        val p = harshColorScheme(HarshExperience(appearance = "green_light"))
        assertEquals(Color(0xFF1DB954), p.primary)
        assertEquals(p.primary, p.tertiaryFixedDim)
        assertEquals(p.primary, p.secondaryFixedDim)
        assertEquals(Color.White, p.background)
    }
    @Test fun animeDarkUsesCinematicBackgroundAndReadableText() {
        val p = harshColorScheme(HarshExperience())
        assertEquals(Color(0xFF080510), p.background)
        assertEquals(Color(0xFF171025), p.surface)
        assertEquals(p.onSurface, p.onPrimaryContainer)
    }
    @Test fun animeLightKeepsThePurpleIdentityWithLightSurfaces() {
        val p = harshColorScheme(HarshExperience(appearance = "anime_light"))
        assertEquals(Color(0xFFFAF7FF), p.background)
        assertEquals(Color(0xFF8B5CF6), p.primary)
        assertEquals(Color.White, p.surface)
    }
}
