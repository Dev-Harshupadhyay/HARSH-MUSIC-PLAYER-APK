package fr.spotifeur.data

import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Test

class HomeExploreTest {
    @Test fun emptyBrowseNeverInventsMusic() {
        val result = HomeExploreParser.parse(JSONObject())
        assertTrue(result.charts.isEmpty()); assertTrue(result.playlists.isEmpty())
    }
    @Test fun onlyPlayablePlaylistIdsWithActualTitlesAreAccepted() {
        val json = JSONObject("""{"items":[{"musicTwoRowItemRenderer":{"navigationEndpoint":{"browseEndpoint":{"browseId":"VLPL_REAL"}},"title":{"runs":[{"text":"Actual playlist"}]}}},{"musicTwoRowItemRenderer":{"navigationEndpoint":{"browseEndpoint":{"browseId":"UC_artist"}},"title":{"runs":[{"text":"Not a playlist"}]}}}]}""")
        val result = HomeExploreParser.parse(json)
        assertEquals(1, result.playlists.size)
        assertEquals("ytm:playlist:PL_REAL", result.playlists.single().id)
        assertEquals("Actual playlist", result.playlists.single().title)
    }
}
