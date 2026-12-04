package fr.spotifeur.data

import fr.spotifeur.data.preferences.HarshExperience
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test
import java.time.Instant

class HomeDiscoveryRulesTest {
    private val now = Instant.parse("2026-12-04T12:00:00Z")
    private fun track(id: Long, date: String, title: String = "Song $id", artist: String = "Artist") =
        JSONObject().put("kind", "song").put("trackId", id).put("trackName", title)
            .put("artistName", artist).put("releaseDate", date)
    private fun payload(vararg rows: JSONObject) = JSONObject().put("results", JSONArray(rows.toList()))

    @Test fun emptyProfileUsesGeneralMusicNotAnInventedIdentity() {
        assertEquals(listOf("Hindi songs", "English songs"), DiscoveryRules.songQueries(HarshExperience()))
    }

    @Test fun querySeedsUseSelectedArtistLanguageAndMood() {
        val profile = HarshExperience(musicLanguages = listOf("Punjabi"), artists = listOf("Diljit Dosanjh"), moods = listOf("Chill"))
        assertEquals(listOf("Diljit Dosanjh songs", "Punjabi Chill songs"), DiscoveryRules.songQueries(profile))
        assertEquals(listOf("Diljit Dosanjh"), DiscoveryRules.releaseQueries(profile))
    }

    @Test fun onlyRealDatedRecentSongsAreEligible() {
        val rows = payload(track(1, "2026-12-01T00:00:00Z"), track(2, "2024-01-01T00:00:00Z"),
            track(3, "2026-12-05T00:00:00Z"), track(4, "not a date"), track(0, "2026-12-01T00:00:00Z"),
            track(5, "2026-12-01T00:00:00Z").put("kind", "music-video"),
            track(6, "2026-12-01T00:00:00Z", artist = ""))
        assertEquals(listOf("1"), DiscoveryRules.parseReleases(rows, now).map(FreshRelease::id))
    }

    @Test fun newestFirstAndDuplicateRecordingRemoved() {
        val rows = payload(track(1, "2026-11-01T00:00:00Z", "Older"), track(2, "2026-12-02T00:00:00Z", "Newer"),
            track(3, "2026-12-02T00:00:00Z", "Newer"))
        assertEquals(listOf("Newer", "Older"), DiscoveryRules.parseReleases(rows, now).map(FreshRelease::title))
    }

    @Test fun emptyMetadataStaysEmptyRatherThanInventingNewSongs() {
        assertTrue(DiscoveryRules.parseReleases(JSONObject(), now).isEmpty())
    }

    @Test fun partialProviderFailureKeepsSuccessfulSongs() {
        val song = Music("ytm:one", "Song", "Artist", MusicKind.Track)
        val state = DiscoveryRules.combine(listOf(null, listOf(song, song)), listOf(null))
        assertEquals(listOf(song), state.tracks)
        assertFalse(state.tracksFailed)
        assertTrue(state.releasesFailed)
    }

    @Test fun successfulEmptyResultsAreNotNetworkFailure() {
        val state = DiscoveryRules.combine(listOf(emptyList()), listOf(emptyList()))
        assertFalse(state.tracksFailed)
        assertFalse(state.releasesFailed)
    }

    @Test fun cachedResultsDoNotStartDuplicateRequests() {
        assertFalse(DiscoveryRules.needsRefresh(true, 100L, 200L, false, false))
        assertFalse(DiscoveryRules.needsRefresh(true, 0L, 200L, true, false))
    }

    @Test fun offlineResetNewPreferencesExpiryAndRetryCanRefresh() {
        assertTrue(DiscoveryRules.needsRefresh(true, 0L, 200L, false, false))
        assertTrue(DiscoveryRules.needsRefresh(false, 100L, 200L, true, false))
        assertTrue(DiscoveryRules.needsRefresh(true, 100L, 1_800_100L, false, false))
        assertTrue(DiscoveryRules.needsRefresh(true, 100L, 200L, false, true))
    }

    @Test fun successfulSeedsAreInterleavedInsteadOfFirstArtistTakingAllSlots() {
        fun song(id: String) = Music(id, id, "Artist", MusicKind.Track)
        val first = (1..20).map { song("first-$it") }
        val second = (1..20).map { song("second-$it") }
        val state = DiscoveryRules.combine(listOf(first, second), emptyList())
        assertEquals(listOf("first-1", "second-1", "first-2", "second-2"), state.tracks.take(4).map(Music::id))
        assertEquals(15, state.tracks.size)
    }

    @Test fun preferenceSeedsCanRotateWithoutExtraRequests() {
        val profile = HarshExperience(artists = listOf("A", "B", "C"))
        assertEquals(listOf("C", "A"), DiscoveryRules.releaseQueries(profile, rotation = 2))
        assertEquals(listOf("A", "B"), DiscoveryRules.releaseQueries(profile, rotation = 0))
    }

}
