package fr.spotifeur

import android.content.Context
import android.os.Bundle
import android.os.Build
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.spotifeur.presentation.SpotifeurMain
import fr.spotifeur.data.model.Song
import fr.spotifeur.data.preferences.AppSettings
import fr.spotifeur.presentation.components.subcomps.LocalTrackQuality
import fr.spotifeur.ui.theme.LocalShowScrollbar
import fr.spotifeur.ui.theme.SpotifeurTheme
import fr.spotifeur.utils.AppLocales

class MainActivity : ComponentActivity() {
    private val launchWelcome: fr.spotifeur.presentation.screens.WelcomeViewModel by viewModels()

    override fun attachBaseContext(newBase: Context) = super.attachBaseContext(AppLocales.wrap(newBase))

    override fun onStart() {
        super.onStart()
        fr.spotifeur.update.AppUpdater.get(this).check()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val launchStore = fr.spotifeur.data.preferences.HarshExperienceStore.get(this)
        val launchProfile = launchStore.state.value
        fr.spotifeur.data.preferences.LauncherIconManager.apply(this, launchProfile.appIcon)
        // Preferences are read synchronously by the existing store before composing any app UI.
        window.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(
            if (!launchProfile.dark) 0xFFFCF8FF.toInt() else if (launchProfile.green) 0xFF000804.toInt()
            else if (launchProfile.liquidGlass) 0xFF080613.toInt() else 0xFF05020C.toInt()))
        launchWelcome.initializePopup(hidden = true, completed = false)
        if (launchProfile.welcomeRequested) launchStore.update { it.copy(welcomeRequested = false) }
        setContent {
            val welcome = launchWelcome
            val welcomeRemaining by welcome.remaining.collectAsStateWithLifecycle()
            val welcomeComplete = welcomeRemaining == 0L
            val model: SpotifeurModel = viewModel()
            val experience by model.experience.state.collectAsStateWithLifecycle()
            val popupDismissed by welcome.popupDismissed.collectAsStateWithLifecycle()
            val startupReady = welcomeComplete && popupDismissed && experience.setupComplete
            LaunchedEffect(experience.language) { welcome.selectLanguage(experience.hindi) }
            val settings by model.ui.settings.collectAsStateWithLifecycle()
            val downloads by model.ui.downloadCollections.collectAsStateWithLifecycle()
            val notifications = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
            // Asked once, at first launch, so local files are in the library right away.
            val media = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
                if (granted) model.refreshLocalTracks()
            }
            LaunchedEffect(startupReady) {
                if (!startupReady) return@LaunchedEffect
                val preferences = getSharedPreferences("first_launch", MODE_PRIVATE)
                if (!preferences.getBoolean("media_requested", false)) {
                    preferences.edit().putBoolean("media_requested", true).apply()
                    if (ContextCompat.checkSelfPermission(this@MainActivity, fr.spotifeur.data.LocalLibrary.PERMISSION) != PackageManager.PERMISSION_GRANTED) {
                        media.launch(fr.spotifeur.data.LocalLibrary.PERMISSION)
                    }
                }
            }
            val downloading = downloads.values.any { it.isActive }
            LaunchedEffect(downloading, startupReady) {
                if (startupReady && downloading && Build.VERSION.SDK_INT >= 33 &&
                    ContextCompat.checkSelfPermission(this@MainActivity, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                    val preferences = getSharedPreferences("download_notifications", MODE_PRIVATE)
                    if (!preferences.getBoolean("requested", false)) {
                        preferences.edit().putBoolean("requested", true).apply()
                        notifications.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            }
            SpotifeurTheme(darkTheme = experience.dark, appearance = experience) {
                val qualityRevision by model.ui.qualityRevision.collectAsStateWithLifecycle()
                val quality = remember(settings.showQualityInLists, qualityRevision) {
                    { song: Song -> if (settings.showQualityInLists) model.ui.qualityOf(song) else null }
                }
                val swipe = remember(settings.swipeRight, settings.swipeLeft) {
                    fr.spotifeur.presentation.components.TrackSwipeConfig(
                        fr.spotifeur.presentation.components.TrackSwipeAction.of(settings.swipeRight),
                        fr.spotifeur.presentation.components.TrackSwipeAction.of(settings.swipeLeft),
                    ) { action, song ->
                        when (action) {
                            fr.spotifeur.presentation.components.TrackSwipeAction.ADD_TO_QUEUE -> model.ui.addSongToQueue(song)
                            fr.spotifeur.presentation.components.TrackSwipeAction.PLAY_NEXT -> model.ui.addSongNextToQueue(song)
                            fr.spotifeur.presentation.components.TrackSwipeAction.LIKE -> model.ui.toggleFavoriteSpecificSong(song)
                            else -> Unit
                        }
                    }
                }
                CompositionLocalProvider(
                    LocalShowScrollbar provides settings.showScrollbar, LocalTrackQuality provides quality,
                    fr.spotifeur.presentation.components.LocalCompactLists provides settings.compactLists,
                    fr.spotifeur.presentation.components.LocalSourceBadges provides settings.showSourceBadges,
                    fr.spotifeur.presentation.components.LocalTrackSwipe provides swipe,
                ) {
                    fr.spotifeur.presentation.screens.WelcomeGate(welcome, onLanguage = { selected ->
                        model.experience.update { it.copy(language = if (selected) "hi" else "en") }
                    }) {
                        fr.spotifeur.presentation.screens.StartupExperience(model, welcome) {
                            SpotifeurMain(model)
                            fr.spotifeur.update.UpdatePrompt()
                        }
                    }
                }
            }
        }
    }
}
