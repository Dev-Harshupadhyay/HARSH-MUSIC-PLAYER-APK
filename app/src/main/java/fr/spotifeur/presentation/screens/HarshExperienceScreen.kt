package fr.spotifeur.presentation.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import fr.spotifeur.R
import fr.spotifeur.SpotifeurModel
import fr.spotifeur.data.preferences.HarshExperience

@Composable
internal fun experienceString(@StringRes english: Int, @StringRes hindiText: Int, hindi: Boolean): String =
    stringResource(if (hindi) hindiText else english)

/** Each chip names the language it selects, never the opposite/action language. */
@Composable
internal fun ExperienceLanguageSelector(hindi: Boolean, onSelected: (Boolean) -> Unit, dark: Boolean = false) {
    val colors = FilterChipDefaults.filterChipColors(
        containerColor = Color.Transparent, labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = .22f), selectedLabelColor = MaterialTheme.colorScheme.onSurface,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 4.dp)) {
        FilterChip(selected = !hindi, onClick = { onSelected(false) },
            label = { Text(stringResource(R.string.welcome_english_button)) }, colors = colors)
        FilterChip(selected = hindi, onClick = { onSelected(true) },
            label = { Text(stringResource(R.string.welcome_hindi_button)) }, colors = colors)
    }
}

@Composable
fun StartupExperience(model: SpotifeurModel, launch: WelcomeViewModel, content: @Composable () -> Unit) {
    val profile by model.experience.state.collectAsStateWithLifecycle()
    if (profile.setupComplete) content() else ReferenceStartupContent(firstUse = true, onContinue = {
        model.continueWithoutAccount()
        model.experience.update { it.copy(setupComplete = true, hideWelcome = true, welcomeRequested = false) }
    }, hindi = profile.hindi, onLanguage = { selected ->
        launch.selectLanguage(selected)
        model.experience.update { it.copy(language = if (selected) "hi" else "en") }
    })
}

/** Existing first-use entry, without the rejected popup/checkbox or forced taste form. */
@Composable
internal fun ReferenceStartupContent(firstUse: Boolean, onContinue: () -> Unit, hindi: Boolean, onLanguage: (Boolean) -> Unit) {
    var entered by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { entered = true }
    val entrance by androidx.compose.animation.core.animateFloatAsState(if (entered) 1f else 0f,
        androidx.compose.animation.core.tween(400), label = "Theme startup entrance")
    val profile = fr.spotifeur.ui.theme.LocalHarshAppearance.current
    val colors = MaterialTheme.colorScheme
    Box(Modifier.fillMaxSize().background(colors.background)) {
        fr.spotifeur.ui.theme.HarshThemeBackdrop(Modifier.fillMaxSize())
        Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            if (firstUse) ExperienceLanguageSelector(hindi, onLanguage)
            Spacer(Modifier.height(if (firstUse) 32.dp else 72.dp))
            androidx.compose.foundation.Image(painterResource(if (profile.green) R.drawable.harsh_approved_logo_green else R.drawable.harsh_approved_logo),
                "HARSH MUSIC logo", Modifier.size(160.dp).graphicsLayer { scaleX = .92f + .08f * entrance; scaleY = .92f + .08f * entrance; alpha = entrance })
            Spacer(Modifier.height(28.dp))
            Text("HARSH MUSIC", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = colors.primary)
            Text("Your Music. Your World.", style = MaterialTheme.typography.titleMedium, color = colors.onBackground)
            Spacer(Modifier.height(24.dp))
            if (firstUse) {
                Text(if (hindi) "संगीत खोजें, सुनें और महसूस करें।" else "Discover, Play and Feel the Music", color = colors.onSurfaceVariant)
                Spacer(Modifier.height(28.dp))
                listOf("♫  High Quality Audio" to "Crystal clear sound", "♡  Smart Playlists" to "Your mood, your mix", "↓  Offline Mode" to "Listen anytime, anywhere").forEach { (title, detail) ->
                    Column(Modifier.fillMaxWidth().padding(vertical = 8.dp, horizontal = 16.dp)) {
                        Text(title, fontWeight = FontWeight.SemiBold, color = colors.onBackground)
                        Text(detail, style = MaterialTheme.typography.bodySmall, color = colors.onSurfaceVariant)
                    }
                }
                Button(onClick = onContinue, modifier = Modifier.fillMaxWidth().padding(top = 24.dp).height(56.dp)) {
                    Text(if (hindi) "शुरू करें →" else "Get Started →")
                }
            }
            Spacer(Modifier.height(28.dp))
            Text("Made by Harsh", color = colors.primary, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ListeningProfileForm(initial: HarshExperience, onSave: (HarshExperience) -> Unit, onSkip: (() -> Unit)? = null) {
    var languages by rememberSaveable(initial.musicLanguages.joinToString("|")) { mutableStateOf(initial.musicLanguages.joinToString("|")) }
    var moods by rememberSaveable(initial.moods.joinToString("|")) { mutableStateOf(initial.moods.joinToString("|")) }
    var artists by rememberSaveable(initial.artists.joinToString(", ")) { mutableStateOf(initial.artists.joinToString(", ")) }
    fun selected(value: String) = value.split('|').filter(String::isNotEmpty)
    fun toggle(value: String, key: String): String = selected(value).let { list ->
        (if (key in list) list - key else list + key).joinToString("|")
    }
    val hindi = initial.hindi
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(experienceString(R.string.hx_setup_title, R.string.hx_setup_title_hi, hindi), style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold)
        Text(experienceString(R.string.hx_setup_body, R.string.hx_setup_body_hi, hindi), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(experienceString(R.string.hx_music_languages, R.string.hx_music_languages_hi, hindi), style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HarshExperience.MUSIC_LANGUAGES.forEach { option ->
                FilterChip(selected = option in selected(languages), onClick = { languages = toggle(languages, option) },
                    label = { Text(profileOptionLabel(option, hindi)) })
            }
        }
        OutlinedTextField(value = artists, onValueChange = { artists = it.take(360) }, modifier = Modifier.fillMaxWidth(),
            label = { Text(experienceString(R.string.hx_artists, R.string.hx_artists_hi, hindi)) }, maxLines = 3,
            supportingText = { Text(experienceString(R.string.hx_artists_hint, R.string.hx_artists_hint_hi, hindi)) })
        Text(experienceString(R.string.hx_moods, R.string.hx_moods_hi, hindi), style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            HarshExperience.MOODS.forEach { option ->
                FilterChip(selected = option in selected(moods), onClick = { moods = toggle(moods, option) },
                    label = { Text(profileOptionLabel(option, hindi)) })
            }
        }
        Text(experienceString(R.string.hx_privacy, R.string.hx_privacy_hi, hindi), style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Button(onClick = { onSave(initial.copy(musicLanguages = selected(languages), moods = selected(moods),
            artists = HarshExperience.normalizeArtists(artists)).normalized()) }, modifier = Modifier.fillMaxWidth()) {
            Text(experienceString(R.string.hx_save_taste, R.string.hx_save_taste_hi, hindi))
        }
        if (onSkip != null) TextButton(onClick = onSkip, modifier = Modifier.fillMaxWidth()) {
            Text(experienceString(R.string.hx_skip, R.string.hx_skip_hi, hindi))
        }
    }
}

/** Native names are intentionally shown even when they are not the app's own UI locale. */
private fun profileOptionLabel(key: String, hindi: Boolean): String = if (!hindi) key else when (key) {
    "Hindi" -> "हिन्दी"; "Punjabi" -> "पंजाबी"; "English" -> "अंग्रेज़ी"; "Tamil" -> "तमिल"
    "Telugu" -> "तेलुगु"; "Bengali" -> "बंगाली"; "Marathi" -> "मराठी"; "Bhojpuri" -> "भोजपुरी"
    "Chill" -> "सुकून"; "Romantic" -> "रोमांटिक"; "Workout" -> "वर्कआउट"; "Party" -> "पार्टी"
    "Focus" -> "एकाग्रता"; "Devotional" -> "भक्ति"; else -> key
}
