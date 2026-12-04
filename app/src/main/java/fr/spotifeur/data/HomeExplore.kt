package fr.spotifeur.data

import fr.spotifeur.data.youtube.YouTubeMusic
import fr.spotifeur.data.youtube.parseTrackRows
import fr.spotifeur.data.youtube.walkJson
import org.json.JSONObject

internal data class HomeExplore(val chartTitle: String = "", val charts: List<Music> = emptyList(), val playlists: List<Music> = emptyList())

/** Browse-only catalogue adapter. Never alters playback/stream resolution or invents popularity ranks. */
internal object HomeExploreParser {
    fun parse(json: JSONObject): HomeExplore {
        val tracks = parseTrackRows(json).distinctBy(Music::id).take(12)
        val playlists = mutableListOf<Music>()
        var chartTitle = ""
        walkJson(json) { node ->
            node.optJSONObject("musicCarouselShelfRenderer")?.let { shelf ->
                val title = shelf.optJSONObject("header")?.optJSONObject("musicCarouselShelfBasicHeaderRenderer")
                    ?.optJSONObject("title")?.optJSONArray("runs")?.optJSONObject(0)?.optString("text").orEmpty()
                if (chartTitle.isBlank() && title.isNotBlank() && parseTrackRows(shelf).isNotEmpty()) chartTitle = title
            }
            val tile = node.optJSONObject("musicTwoRowItemRenderer") ?: return@walkJson
            val id = tile.optJSONObject("navigationEndpoint")?.optJSONObject("browseEndpoint")?.optString("browseId").orEmpty()
            if (!id.startsWith("VL") || id.length <= 2) return@walkJson
            val title = tile.optJSONObject("title")?.optJSONArray("runs")?.optJSONObject(0)?.optString("text").orEmpty()
            if (title.isBlank()) return@walkJson
            var image: String? = null
            walkJson(tile.optJSONObject("thumbnailRenderer")) { obj ->
                val thumbnails = obj.optJSONArray("thumbnails")
                val url = thumbnails?.optJSONObject(thumbnails.length() - 1)?.optString("url")
                if (url?.startsWith("https://") == true) image = url
            }
            playlists += Music("ytm:playlist:${id.removePrefix("VL")}", title, "YouTube Music", MusicKind.Playlist, imageUrl = image)
        }
        return HomeExplore("Charts", tracks, playlists.distinctBy(Music::id).take(10))
    }

    fun fetch(): HomeExplore = parse(YouTubeMusic.browseRequest("browse", JSONObject().put("browseId", "FEmusic_charts")))
}
