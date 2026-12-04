package fr.spotifeur.data

import fr.spotifeur.data.preferences.HarshExperience
import fr.spotifeur.data.youtube.YouTubeMusic
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.IOException
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.Locale
import java.util.concurrent.TimeUnit

/** Metadata is not a playable URI. A release must be searched on the existing music engine first. */
data class FreshRelease(val id: String, val title: String, val artist: String, val imageUrl: String?, val releasedAt: Instant) {
    val query: String get() = "$title $artist"
    val date: String get() = releasedAt.toString().take(10)
}

data class HomeSuggestions(
    val tracks: List<Music> = emptyList(),
    val releases: List<FreshRelease> = emptyList(),
    val charts: List<Music> = emptyList(),
    val chartTitle: String = "Charts",
    val playlists: List<Music> = emptyList(),
    val exploreFailed: Boolean = false,
    val loading: Boolean = false,
    val offline: Boolean = false,
    val tracksFailed: Boolean = false,
    val releasesFailed: Boolean = false,
)

internal object DiscoveryRules {
    private fun <T> rotate(values: List<T>, by: Int): List<T> = if (values.isEmpty()) values else
        Math.floorMod(by, values.size).let { values.drop(it) + values.take(it) }

    fun songQueries(profile: HarshExperience, rotation: Int = 0): List<String> {
        val clean = profile.normalized()
        val languages = rotate(clean.musicLanguages.ifEmpty { listOf("Hindi", "English") }, rotation)
        val mood = rotate(clean.moods, rotation).firstOrNull().orEmpty()
        return (rotate(clean.artists, rotation).take(2).map { "$it songs" } + languages.take(2).map {
            listOf(it, mood, "songs").filter(String::isNotBlank).joinToString(" ")
        }).distinct().take(3)
    }

    fun releaseQueries(profile: HarshExperience, rotation: Int = 0): List<String> = profile.normalized().let { clean ->
        rotate(clean.artists, rotation).take(2).ifEmpty {
            rotate(clean.musicLanguages.ifEmpty { listOf("Hindi", "English") }, rotation).take(2).map { "$it music" }
        }
    }

    fun needsRefresh(sameProfile: Boolean, fetchedAt: Long, now: Long, inFlight: Boolean, force: Boolean): Boolean =
        force || !sameProfile || (!inFlight && (fetchedAt <= 0L || now < fetchedAt || now - fetchedAt >= 30 * 60_000L))

    fun combine(tracks: List<List<Music>?>, releases: List<List<FreshRelease>?>): HomeSuggestions {
        val sources = tracks.filterNotNull().map { rows -> rows.filter { it.kind == MusicKind.Track } }
        val interleaved = (0 until (sources.maxOfOrNull { it.size } ?: 0)).flatMap { index ->
            sources.mapNotNull { it.getOrNull(index) }
        }
        return HomeSuggestions(
        tracks = interleaved.distinctBy(Music::id).take(15),
        releases = releases.filterNotNull().flatten().distinctBy(FreshRelease::id).sortedByDescending(FreshRelease::releasedAt).take(12),
        tracksFailed = tracks.isNotEmpty() && tracks.all { it == null },
        releasesFailed = releases.isNotEmpty() && releases.all { it == null },
        )
    }

    /** Never call an old, undated or future catalogue entry a recent release. */
    fun parseReleases(json: JSONObject, now: Instant): List<FreshRelease> {
        val results = json.optJSONArray("results") ?: return emptyList()
        return (0 until results.length()).mapNotNull { index ->
            val row = results.optJSONObject(index) ?: return@mapNotNull null
            if (row.optString("kind") != "song") return@mapNotNull null
            val released = runCatching { Instant.parse(row.optString("releaseDate")) }.getOrNull() ?: return@mapNotNull null
            if (released.isAfter(now) || released.isBefore(now.minus(90, ChronoUnit.DAYS))) return@mapNotNull null
            val title = row.optString("trackName").trim()
            val artist = row.optString("artistName").trim()
            val id = row.optLong("trackId", 0L).takeIf { it > 0L }?.toString() ?: return@mapNotNull null
            if (title.isEmpty() || artist.isEmpty() || id.isEmpty()) return@mapNotNull null
            FreshRelease(id, title, artist, row.optString("artworkUrl100").takeIf { it.startsWith("https://") }, released)
        }.distinctBy { it.title.lowercase(Locale.ROOT) + "|" + it.artist.lowercase(Locale.ROOT) }
            .sortedByDescending(FreshRelease::releasedAt)
    }
}

/** Discovery layer only: existing Spotify/YouTube playback, login and downloads are untouched. */
class HomeDiscoveryRepository : java.io.Closeable {
    private val http = OkHttpClient.Builder().addInterceptor { chain ->
        if (!NetworkMonitor.online.value) throw IOException("Offline")
        chain.proceed(chain.request())
    }.connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS).callTimeout(18, TimeUnit.SECONDS).build()

    private val networkListener = NetworkMonitor.onConnectionsInvalidated { http.dispatcher.cancelAll() }

    override fun close() {
        networkListener.close()
        http.dispatcher.cancelAll()
        http.connectionPool.evictAll()
        http.dispatcher.executorService.shutdown()
    }

    suspend fun load(profile: HarshExperience): HomeSuggestions = coroutineScope {
        // Rotate a bounded set of seeds so larger preference lists are not permanently ignored.
        val rotation = (System.currentTimeMillis() / (30 * 60_000L)).toInt()
        val songs = DiscoveryRules.songQueries(profile, rotation).map { query -> async(Dispatchers.IO) {
            attempt { YouTubeMusic.searchSongsPage(query).tracks }
        } }
        val dated = DiscoveryRules.releaseQueries(profile, rotation).map { query -> async(Dispatchers.IO) {
            attempt {
                val url = "https://itunes.apple.com/search".toHttpUrl().newBuilder()
                    .addQueryParameter("term", query).addQueryParameter("entity", "song")
                    .addQueryParameter("country", "IN").addQueryParameter("limit", "50").build()
                http.newCall(Request.Builder().url(url).build()).execute().use { response ->
                    if (!response.isSuccessful) throw IOException("Release metadata unavailable")
                    DiscoveryRules.parseReleases(JSONObject(response.body?.string().orEmpty()), Instant.now())
                }
            }
        } }
        val explore = async(Dispatchers.IO) { attempt { HomeExploreParser.fetch() } }
        val tracks = songs.map { it.await() }
        val releases = dated.map { it.await() }
        val extra = explore.await()
        DiscoveryRules.combine(tracks, releases).copy(charts = extra?.charts.orEmpty(),
            chartTitle = extra?.chartTitle ?: "Charts", playlists = extra?.playlists.orEmpty(), exploreFailed = extra == null)
    }

    private fun <T> attempt(block: () -> T): T? = try { block() }
    catch (cancelled: CancellationException) { throw cancelled }
    catch (_: Exception) { null }
}
