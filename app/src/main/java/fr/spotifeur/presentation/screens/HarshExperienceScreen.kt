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
    val colors = if (dark) FilterChipDefaults.filterChipColors(
        containerColor = Color.Transparent, labelColor = Color(0xFFD8C7EC),
        selectedContainerColor = Color(0xFF684098), selectedLabelColor = Color.White,
    ) else FilterChipDefaults.filterChipColors()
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
    val dismissed by launch.popupDismissed.collectAsStateWithLifecycle()
    val setLanguage: (Boolean) -> Unit = { hindi ->
        launch.selectLanguage(hindi)
        model.experience.update { it.copy(language = if (hindi) "hi" else "en") }
    }
    when {
        !dismissed -> {
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF08050E), Color(0xFF24103D)))))
            WelcomeMessage(profile.hindi, setLanguage, onContinue = { hide ->
                model.experience.update { it.copy(hideWelcome = hide) }; model.continueWithoutAccount()
                launch.dismissPopup()
            }, onDismiss = launch::dismissPopup)
        }
        !profile.setupComplete -> Surface(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    ExperienceLanguageSelector(profile.hindi, setLanguage)
                    TextButton(onClick = { model.experience.update { it.copy(setupComplete = true) } }) {
                        Text(experienceString(R.string.hx_skip, R.string.hx_skip_hi, profile.hindi))
                    }
                }
                ListeningProfileForm(profile,
                    onSave = { saved -> model.experience.update { saved.copy(setupComplete = true) } },
                    onSkip = { model.experience.update { it.copy(setupComplete = true) } })
            }
        }
        else -> content()
    }
}

@Composable
private fun WelcomeMessage(hindi: Boolean, onLanguage: (Boolean) -> Unit, onContinue: (Boolean) -> Unit, onDismiss: () -> Unit) {
    var hide by rememberSaveable { mutableStateOf(false) }
    val violet = MaterialTheme.colorScheme.primary
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh, titleContentColor = MaterialTheme.colorScheme.onSurface, textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        icon = { Icon(painterResource(R.drawable.ic_harsh_music), null, Modifier.size(76.dp), tint = Color.Unspecified) },
        title = { Text(experienceString(R.string.hx_popup_title, R.string.hx_popup_title_hi, hindi), fontWeight = FontWeight.Bold) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ExperienceLanguageSelector(hindi, onLanguage)
                Text(experienceString(R.string.hx_popup_body, R.string.hx_popup_body_hi, hindi))
                Text(experienceString(R.string.hx_popup_credit, R.string.hx_popup_credit_hi, hindi), color = violet)
                Row(Modifier.fillMaxWidth().toggleable(hide, role = Role.Checkbox, onValueChange = { hide = it }).padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = hide, onCheckedChange = null,
                        colors = CheckboxDefaults.colors(checkedColor = violet, checkmarkColor = MaterialTheme.colorScheme.onPrimary, uncheckedColor = violet))
                    Text(experienceString(R.string.hx_dont_show, R.string.hx_dont_show_hi, hindi), Modifier.padding(start = 12.dp))
                }
            }
        },
        confirmButton = {
            Button(onClick = { onContinue(hide) }) {
                Text(experienceString(R.string.hx_get_started, R.string.hx_get_started_hi, hindi))
            }
        },
    )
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
