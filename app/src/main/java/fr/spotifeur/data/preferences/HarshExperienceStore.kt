package fr.spotifeur.data.preferences

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

/** Only optional music preferences, never account credentials or a person's identity. */
data class HarshExperience(
    val language: String = "en",
    val hideWelcome: Boolean = false,
    val setupComplete: Boolean = false,
    val musicLanguages: List<String> = emptyList(),
    val artists: List<String> = emptyList(),
    val moods: List<String> = emptyList(),
    val appearance: String = "green_dark",
    val classicArtwork: Boolean = false,
    val appIcon: String = "original",
    val welcomeRequested: Boolean = false,
) {
    val dark: Boolean get() = appearance != "anime_light"
    val green: Boolean get() = appearance.startsWith("green_")
    val liquidGlass: Boolean get() = appearance == "liquid_glass"
    val hindi: Boolean get() = language == "hi"
    /** Display language and welcome dismissal must not restart catalogue queries. */
    val profileKey: String get() = listOf(musicLanguages, artists, moods).joinToString("|") { it.joinToString(",") }

    fun normalized() = copy(
        appearance = if (appearance == "green_light") "green_dark" else appearance.takeIf { it in APPEARANCES } ?: "green_dark",
        appIcon = appIcon.takeIf { it in APP_ICONS } ?: "original",
        language = if (hindi) "hi" else "en",
        musicLanguages = musicLanguages.filter { it in MUSIC_LANGUAGES }.distinct().take(8),
        artists = normalizeArtists(artists.joinToString(",")),
        moods = moods.filter { it in MOODS }.distinct().take(6),
    )

    fun toJson(): JSONObject = normalized().let { value ->
        JSONObject().put("welcomeRequested", value.welcomeRequested).put("appearance", value.appearance).put("classicArtwork", value.classicArtwork).put("appIcon", value.appIcon).put("language", value.language).put("hideWelcome", value.hideWelcome)
            .put("setupComplete", value.setupComplete).put("musicLanguages", JSONArray(value.musicLanguages))
            .put("artists", JSONArray(value.artists)).put("moods", JSONArray(value.moods))
    }

    companion object {
        val APPEARANCES = listOf("green_dark", "anime_dark", "anime_light", "liquid_glass")
        val APP_ICONS = listOf("original", "anime_purple", "liquid_glass", "aurora")
        val MUSIC_LANGUAGES = listOf("Hindi", "Punjabi", "English", "Tamil", "Telugu", "Bengali", "Marathi", "Bhojpuri")
        val MOODS = listOf("Chill", "Romantic", "Workout", "Party", "Focus", "Devotional")
        fun normalizeArtists(text: String): List<String> = text.split(',', '\n').map { it.trim().take(60) }
            .filter(String::isNotEmpty).distinctBy { it.lowercase(Locale.ROOT) }.take(5)

        fun fromJson(json: JSONObject): HarshExperience {
            fun strings(key: String): List<String> = json.optJSONArray(key)?.let { a ->
                (0 until a.length()).mapNotNull { a.opt(it) as? String }
            }.orEmpty()
            return HarshExperience(language = json.optString("language", "en"),
                appearance = json.optString("appearance", "green_dark"), classicArtwork = json.optBoolean("classicArtwork"),
                appIcon = json.optString("appIcon", "original"), welcomeRequested = json.optBoolean("welcomeRequested"),
                hideWelcome = json.optBoolean("hideWelcome"), setupComplete = json.optBoolean("setupComplete"),
                musicLanguages = strings("musicLanguages"), artists = strings("artists"), moods = strings("moods")).normalized()
        }
    }
}

/** Follows the existing SettingsStore pattern; state is immediately visible across app screens. */
class HarshExperienceStore private constructor(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences("harsh_experience", Context.MODE_PRIVATE)
    private val mutable = MutableStateFlow(runCatching {
        HarshExperience.fromJson(JSONObject(preferences.getString("profile", "{}") ?: "{}"))
    }.getOrDefault(HarshExperience()))
    val state = mutable.asStateFlow()

    fun update(change: (HarshExperience) -> HarshExperience) {
        mutable.update { change(it).normalized() }
        preferences.edit { putString("profile", mutable.value.toJson().toString()) }
    }

    companion object {
        @Volatile private var instance: HarshExperienceStore? = null
        fun get(context: Context): HarshExperienceStore = instance ?: synchronized(this) {
            instance ?: HarshExperienceStore(context).also { instance = it }
        }
    }
}
