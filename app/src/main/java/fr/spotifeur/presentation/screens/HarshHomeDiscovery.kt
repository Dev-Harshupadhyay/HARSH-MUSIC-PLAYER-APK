package fr.spotifeur.presentation.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import fr.spotifeur.R
import fr.spotifeur.SpotifeurModel
import fr.spotifeur.data.FreshRelease
import fr.spotifeur.data.Music
import fr.spotifeur.data.model.toSong
import fr.spotifeur.presentation.navigation.Screen
import fr.spotifeur.presentation.navigation.navigateSafely
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.awaitCancellation

@Composable
internal fun HarshHomeDiscovery(model: SpotifeurModel, navController: NavHostController, onOptions: (Music) -> Unit) {
    val profile by model.experience.state.collectAsStateWithLifecycle()
    val suggestions by model.homeSuggestions.collectAsStateWithLifecycle()
    val settings by model.ui.settings.collectAsStateWithLifecycle()
    val online by model.online.collectAsStateWithLifecycle()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val hindi = profile.hindi
    var selectedRelease by remember { mutableStateOf<FreshRelease?>(null) }
    LaunchedEffect(profile.profileKey, online, settings.offlineMode, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            model.refreshHomeSuggestions()
            awaitCancellation()
        }
    }
    val forYou = experienceString(R.string.hx_for_you, R.string.hx_for_you_hi, hindi)
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Surface(Modifier.fillMaxWidth().padding(horizontal = 14.dp), shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.secondaryContainer) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(experienceString(R.string.hx_home_title, R.string.hx_home_title_hi, hindi),
                    style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(experienceString(R.string.hx_home_body, R.string.hx_home_body_hi, hindi), style = MaterialTheme.typography.bodyMedium)
                if (profile.musicLanguages.isNotEmpty() || profile.artists.isNotEmpty() || profile.moods.isNotEmpty()) {
                    Text((profile.musicLanguages + profile.artists + profile.moods).joinToString(" · "), style = MaterialTheme.typography.labelMedium)
                }
                TextButton(onClick = { navController.navigateSafely(Screen.SettingsCategory.createRoute("music_preferences")) }) {
                    Text(experienceString(R.string.hx_edit_taste, R.string.hx_edit_taste_hi, hindi))
                }
                TextButton(onClick = { model.refreshHomeSuggestions(force = true) }, enabled = !suggestions.loading && online && !settings.offlineMode) {
                    Text(experienceString(R.string.hx_refresh, R.string.hx_refresh_hi, hindi))
                }
            }
        }
        if (suggestions.offline) {
            Text(experienceString(R.string.hx_offline, R.string.hx_offline_hi, hindi), Modifier.padding(horizontal = 20.dp))
        } else {
            if (suggestions.loading) {
                LinearProgressIndicator(Modifier.fillMaxWidth().padding(horizontal = 20.dp))
                Text(experienceString(R.string.hx_loading, R.string.hx_loading_hi, hindi), Modifier.padding(horizontal = 20.dp),
                    style = MaterialTheme.typography.bodySmall)
            }
            Text(forYou, Modifier.padding(horizontal = 20.dp), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text(experienceString(R.string.hx_for_you_source, R.string.hx_for_you_source_hi, hindi), Modifier.padding(horizontal = 20.dp),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (suggestions.tracks.isNotEmpty()) LazyRow(contentPadding = PaddingValues(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(suggestions.tracks, key = Music::id) { track ->
                    ShelfCoverCard(track, model.ui, Modifier.width(160.dp), onClick = {
                        model.ui.playSongs(suggestions.tracks.map { it.toSong() }, track.toSong(), forYou)
                    }, onLongClick = { onOptions(track) })
                }
            } else if (!suggestions.loading) Text(experienceString(
                if (suggestions.tracksFailed) R.string.hx_songs_failed else R.string.hx_songs_empty,
                if (suggestions.tracksFailed) R.string.hx_songs_failed_hi else R.string.hx_songs_empty_hi, hindi), Modifier.padding(horizontal = 20.dp))

            Text(experienceString(R.string.hx_recent_releases, R.string.hx_recent_releases_hi, hindi), Modifier.padding(horizontal = 20.dp),
                style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
            Text(experienceString(R.string.hx_releases_source, R.string.hx_releases_source_hi, hindi), Modifier.padding(horizontal = 20.dp),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (suggestions.releases.isNotEmpty()) LazyRow(contentPadding = PaddingValues(horizontal = 14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                items(suggestions.releases, key = FreshRelease::id) { release ->
                    Card(onClick = { selectedRelease = release }, modifier = Modifier.width(168.dp), shape = RoundedCornerShape(24.dp)) {
                        AsyncImage(model = release.imageUrl, contentDescription = release.title,
                            contentScale = ContentScale.Crop, modifier = Modifier.fillMaxWidth().aspectRatio(1f))
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(release.title, maxLines = 2, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
                            Text(release.artist, maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall)
                            Text(release.date, style = MaterialTheme.typography.labelSmall)
                            Text(experienceString(R.string.hx_find_recording, R.string.hx_find_recording_hi, hindi),
                                style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            } else if (!suggestions.loading) Text(experienceString(
                if (suggestions.releasesFailed) R.string.hx_releases_failed else R.string.hx_releases_empty,
                if (suggestions.releasesFailed) R.string.hx_releases_failed_hi else R.string.hx_releases_empty_hi, hindi), Modifier.padding(horizontal = 20.dp))
        }
    }
    selectedRelease?.let { release -> FindReleaseDialog(model, release, hindi, online && !settings.offlineMode) { selectedRelease = null } }
}

/** The user chooses an actual existing catalogue recording; metadata is never sent to playback as a fake URI. */
@Composable
private fun FindReleaseDialog(model: SpotifeurModel, release: FreshRelease, hindi: Boolean, allowed: Boolean, onDismiss: () -> Unit) {
    var tracks by remember(release.id) { mutableStateOf<List<Music>>(emptyList()) }
    var loading by remember(release.id) { mutableStateOf(true) }
    var failed by remember(release.id) { mutableStateOf(false) }
    LaunchedEffect(release.query, allowed) {
        if (!allowed) { loading = false; return@LaunchedEffect }
        loading = true
        failed = false
        try { tracks = model.searchTracks(release.query, SpotifeurModel.TRACKS_YOUTUBE).take(6) }
        catch (cancelled: CancellationException) { throw cancelled }
        catch (_: Exception) { failed = true }
        finally { loading = false }
    }
    AlertDialog(onDismissRequest = onDismiss,
        title = { Text(release.title) },
        text = {
            Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(release.artist + " · " + release.date)
                Text(experienceString(R.string.hx_choose_recording, R.string.hx_choose_recording_hi, hindi), style = MaterialTheme.typography.bodySmall)
                when {
                    !allowed -> Text(experienceString(R.string.hx_offline, R.string.hx_offline_hi, hindi))
                    loading -> CircularProgressIndicator()
                    failed || tracks.isEmpty() -> Text(experienceString(R.string.hx_songs_empty, R.string.hx_songs_empty_hi, hindi))
                    else -> tracks.forEach { track ->
                        Surface(Modifier.fillMaxWidth().clickable { model.ui.playItem(track); onDismiss() },
                            color = MaterialTheme.colorScheme.surfaceContainerHigh, shape = RoundedCornerShape(16.dp)) {
                            Column(Modifier.padding(14.dp)) {
                                Text(track.title, fontWeight = FontWeight.SemiBold)
                                Text(track.subtitle, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(experienceString(R.string.hx_close, R.string.hx_close_hi, hindi)) } })
}
