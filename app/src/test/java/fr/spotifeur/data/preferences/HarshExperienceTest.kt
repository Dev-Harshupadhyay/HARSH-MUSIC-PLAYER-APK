package fr.spotifeur.data.preferences

import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class HarshExperienceTest {
    @Test fun firstInstallRetainsEmptyMusicPreferencesInEnglish() {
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
    @Test fun freshInstallDefaultsToGreenDark() {
        val p = HarshExperience.fromJson(JSONObject("{}"))
        assertEquals("green_dark", p.appearance)
        assertTrue(p.dark)
        assertTrue(p.green)
    }
    @Test fun allAppearanceChoicesPersistWithoutLosingMusicPreferences() {
        for (choice in HarshExperience.APPEARANCES) {
            val p = HarshExperience(appearance = choice, artists = listOf("Arijit Singh"), setupComplete = true, classicArtwork = true)
            assertEquals(p, HarshExperience.fromJson(p.toJson()))
        }
    }
    @Test fun invalidAppearanceFallsBackWithoutClearingUserData() {
        val p = HarshExperience.fromJson(JSONObject("""{"appearance":"invalid","artists":["A"],"setupComplete":true}"""))
        assertEquals("green_dark", p.appearance)
        assertEquals(listOf("A"), p.artists)
        assertTrue(p.setupComplete)
    }
    @Test fun changingAppearanceDoesNotChangeCatalogueCacheKey() {
        val p = HarshExperience(artists = listOf("A"))
        assertEquals(p.profileKey, p.copy(appearance = "green_light").profileKey)
    }

    @Test fun allFourFinalThemesAreAvailable() {
        assertEquals(listOf("green_dark", "anime_dark", "anime_light", "liquid_glass"), HarshExperience.APPEARANCES)
    }

    @Test fun appIconChoicesPersistAndUnknownValuesFallBackSafely() {
        for (icon in HarshExperience.APP_ICONS) {
            val profile = HarshExperience(appIcon = icon, appearance = "liquid_glass")
            assertEquals(profile, HarshExperience.fromJson(profile.toJson()))
        }
        val invalid = HarshExperience.fromJson(JSONObject("""{"appIcon":"invalid"}"""))
        assertEquals("original", invalid.appIcon)
    }
    @Test fun legacyGreenLightMigratesToRequestedBlackGreenWithoutDataLoss() {
        val p=HarshExperience.fromJson(JSONObject("""{"appearance":"green_light","artists":["A"],"setupComplete":true}"""))
        assertEquals("green_dark",p.appearance)
        assertTrue(p.dark)
        assertEquals(listOf("A"),p.artists)
        assertTrue(p.setupComplete)
    }


    @Test fun hindiSingerPreferencesNeverOverrideAnyManuallySelectedTheme() {
        for (theme in HarshExperience.APPEARANCES) {
            val original = HarshExperience(appearance = theme, setupComplete = true)
            val changed = original.copy(language = "hi", musicLanguages = listOf("Hindi"), artists = listOf("Arijit Singh"))
            val restored = HarshExperience.fromJson(changed.toJson())
            assertEquals(theme, restored.appearance)
            assertEquals(listOf("Arijit Singh"), restored.artists)
            assertTrue(restored.setupComplete)
        }
    }
}
