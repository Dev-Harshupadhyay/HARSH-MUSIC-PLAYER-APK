package fr.spotifeur.data.preferences

import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class HarshExperienceTest {
    @Test fun firstInstallShowsPopupAndOptionalSetupInEnglish() {
        val profile = HarshExperience()
        assertFalse(profile.hideWelcome)
        assertFalse(profile.setupComplete)
        assertFalse(profile.hindi)
        assertTrue(profile.artists.isEmpty())
    }

    @Test fun preferenceAndDoNotShowChoiceRoundTrip() {
        val value = HarshExperience("hi", true, true, listOf("Hindi", "Punjabi"), listOf("Arijit Singh"), listOf("Chill"))
        assertEquals(value, HarshExperience.fromJson(value.toJson()))
    }

    @Test fun invalidAndDuplicateOptionsAreRemoved() {
        val value = HarshExperience.fromJson(JSONObject("""{"language":"invalid","musicLanguages":["Hindi","Hindi","invalid",17],"moods":["Chill","unknown"]}"""))
        assertEquals("en", value.language)
        assertEquals(listOf("Hindi"), value.musicLanguages)
        assertEquals(listOf("Chill"), value.moods)
    }

    @Test fun artistsAreTrimmedDeduplicatedAndBounded() {
        assertEquals(listOf("Arijit Singh", "Shreya Ghoshal"), HarshExperience.normalizeArtists(" Arijit Singh, arijit singh,\nShreya Ghoshal, "))
        assertEquals(5, HarshExperience.normalizeArtists("A,B,C,D,E,F").size)
        assertEquals(60, HarshExperience.normalizeArtists("A".repeat(100)).single().length)
    }

    @Test fun displayLanguageAndPopupChoiceDoNotChangeDiscoveryKey() {
        val value = HarshExperience(musicLanguages = listOf("Hindi"))
        assertEquals(value.profileKey, value.copy(language = "hi", hideWelcome = true, setupComplete = true).profileKey)
        assertNotEquals(value.profileKey, value.copy(artists = listOf("Harsh" )).profileKey)
    }

    @Test fun skippingSetupDoesNotInventATasteProfile() {
        val skipped = HarshExperience().copy(setupComplete = true)
        assertTrue(skipped.musicLanguages.isEmpty())
        assertTrue(skipped.artists.isEmpty())
        assertTrue(skipped.moods.isEmpty())
    }
}
