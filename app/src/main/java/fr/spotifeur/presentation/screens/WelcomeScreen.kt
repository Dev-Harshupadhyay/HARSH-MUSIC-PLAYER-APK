package fr.spotifeur.presentation.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import androidx.lifecycle.repeatOnLifecycle
import fr.spotifeur.R
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.sin

/** Saved per activity launch, not per destination or process-wide playback service. */
class WelcomeViewModel(private val saved: SavedStateHandle) : ViewModel() {
    val remaining = saved.getStateFlow("welcome_remaining", WelcomeTiming.DURATION_MS)
    val hindi = saved.getStateFlow("welcome_hindi", false)

    fun finishStartup() { saved["welcome_remaining"] = 0L }

    fun advance(elapsedMs: Long) {
        saved["welcome_remaining"] = WelcomeTiming.remaining(remaining.value, elapsedMs)
    }

    fun toggleLanguage() { selectLanguage(!hindi.value) }
    fun selectLanguage(hindi: Boolean) { saved["welcome_hindi"] = hindi }
    val popupDismissed = saved.getStateFlow("welcome_popup_dismissed", false)
    fun dismissPopup() { saved["welcome_popup_dismissed"] = true }
    /** Snapshot the preference once per launch, never while navigating internal settings. */
    fun initializePopup(hidden: Boolean, completed: Boolean = false) {
        if (saved.get<Boolean>("welcome_popup_initialized") == true) return
        saved["welcome_popup_initialized"] = true
        saved["welcome_popup_dismissed"] = hidden
        if (completed) finishStartup()
    }
}

internal object WelcomeTiming {
    const val DURATION_MS = 2_500L
    fun remaining(currentMs: Long, elapsedMs: Long): Long =
        (currentMs - elapsedMs.coerceAtLeast(0L)).coerceAtLeast(0L)
}

/** Keeps the existing NavHost intact. Only the launch gate owns the welcome UI. */
@Composable
fun WelcomeGate(model: WelcomeViewModel, onLanguage: (Boolean) -> Unit, content: @Composable () -> Unit) {
    val remaining by model.remaining.collectAsState()
    val hindi by model.hindi.collectAsState()
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    LaunchedEffect(model, lifecycle) {
        // Cancels on background/rotation; only foreground time consumes the welcome budget.
        lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            var previous = android.os.SystemClock.elapsedRealtime()
            while (model.remaining.value > 0L) {
                delay(25L)
                val now = android.os.SystemClock.elapsedRealtime()
                model.advance(now - previous)
                previous = now
            }
        }
    }
    Crossfade(targetState = remaining == 0L, animationSpec = tween(350), label = "Welcome to music") { complete ->
        if (complete) content() else {
            BackHandler { /* Do not navigate the home stack during startup. */ }
            WelcomeScreen(hindi) { selected -> model.selectLanguage(selected); onLanguage(selected) }
        }
    }
}

@Composable
private fun WelcomeScreen(hindi: Boolean, onLanguage: (Boolean) -> Unit) {
    val state by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val active = state.isAtLeast(Lifecycle.State.RESUMED)
    val entrance = remember { Animatable(0f) }
    LaunchedEffect(active) {
        if (active) entrance.animateTo(1f, tween(700))
    }
    val colors = MaterialTheme.colorScheme
    val violet = colors.primary
    Box(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(colors.background, colors.surfaceContainerHigh, colors.background)))
    ) {
        // Removing this composable when paused disposes its infinite animation clock.
        if (active) AnimatedMusicGlow() else MusicGlow(0f)
        Column(
            Modifier.fillMaxSize().safeDrawingPadding().padding(horizontal = 28.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(stringResource(R.string.app_name), color = colors.onBackground, fontWeight = FontWeight.Bold,
                fontSize = 14.sp, letterSpacing = 2.sp)
            ExperienceLanguageSelector(hindi, onLanguage, dark = true)
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            Column(
                Modifier.widthIn(max = 440.dp).verticalScroll(rememberScrollState())
                    .padding(vertical = 16.dp).graphicsLayer {
                    alpha = entrance.value
                    scaleX = 0.88f + entrance.value * 0.12f
                    scaleY = scaleX
                }, horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                androidx.compose.material3.Icon(
                    painterResource(R.drawable.ic_harsh_music), null,
                    Modifier.size(160.dp), tint = if (fr.spotifeur.ui.theme.LocalHarshAppearance.current.green) colors.primary else Color.Unspecified,
                )
                Spacer(Modifier.height(40.dp))
                Text(stringResource(if (hindi) R.string.welcome_heading_hi else R.string.welcome_heading),
                    color = colors.onBackground, fontSize = 29.sp, lineHeight = 38.sp,
                    letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Spacer(Modifier.height(16.dp))
                Text(stringResource(if (hindi) R.string.welcome_supporting_hi else R.string.welcome_supporting),
                    color = colors.onSurfaceVariant, fontSize = 17.sp, textAlign = TextAlign.Center)
            }
            }
            Text(stringResource(if (hindi) R.string.welcome_credit_hi else R.string.welcome_credit),
                color = violet, fontSize = 11.sp, letterSpacing = 3.sp, textAlign = TextAlign.Center)
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun AnimatedMusicGlow() {
    val transition = rememberInfiniteTransition(label = "Music glow")
    val phase by transition.animateFloat(0f, 1f,
        infiniteRepeatable(tween(4000), RepeatMode.Reverse), label = "Purple waves")
    MusicGlow(phase)
}

@Composable
private fun MusicGlow(phase: Float) {
    val accent = MaterialTheme.colorScheme.primary
    Canvas(Modifier.fillMaxSize()) {
        val center = Offset(size.width * 0.5f, size.height * 0.44f)
        drawCircle(Brush.radialGradient(listOf(accent.copy(alpha = .2f), Color.Transparent), center,
            size.width * 0.75f), size.width * 0.75f, center)
        repeat(27) { i ->
            val x = size.width * (i + 1) / 28f
            val wave = sin(i * 0.5f + phase * PI.toFloat())
            val y = size.height * 0.73f + wave * 12.dp.toPx()
            val height = (5f + (wave + 1f) * 12f).dp.toPx()
            drawLine(accent.copy(alpha = 0.10f + (wave + 1f) * 0.05f),
                Offset(x, y - height), Offset(x, y + height), 2.dp.toPx(), StrokeCap.Round)
        }
        repeat(19) { i ->
            val x = size.width * ((i * 37 % 97) + 1) / 100f
            val y = size.height * (((i * 23 % 89) + 5) / 100f) - phase * (6 + i % 4).dp.toPx()
            drawCircle(accent.copy(alpha = 0.10f + (i % 4) * 0.05f),
                (1f + i % 2).dp.toPx(), Offset(x, y))
        }
    }
}
