package fr.spotifeur.presentation.components.player

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.currentStateAsState
import fr.spotifeur.data.model.Song
import fr.spotifeur.presentation.components.OptimizedAlbumArt
import fr.spotifeur.presentation.components.LocalMaterialTheme
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlin.math.sin

/** Pure motion rules: independent of playback implementation and reproducible in JVM tests. */
internal object HarshMotion {
    fun advance(angle: Float, elapsedMs: Long, velocity: Float): Float =
        (angle + elapsedMs.coerceIn(0L, 64L) * .018f * velocity.coerceIn(0f, 1f)) % 360f
    fun bar(index: Int, phase: Float): Float = (.16f + .84f * kotlin.math.abs(sin(index * 1.81f + phase) * sin(index * .31f - phase * .67f))).coerceIn(.12f, 1f)
}

/** Frame work exists only while visible/resumed. Angle survives pause, recomposition and rotation. */
@Composable internal fun VinylArtwork(song: Song, playing: Boolean, visible: Boolean,
    onOpenAlbum: () -> Unit, onSwipe: (Boolean) -> Unit, modifier: Modifier = Modifier) {
    val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val active = visible && lifecycle.isAtLeast(Lifecycle.State.RESUMED)
    var angle by rememberSaveable { mutableFloatStateOf(0f) }
    val velocity = remember { Animatable(0f) }
    val latestPlaying by rememberUpdatedState(playing)
    LaunchedEffect(playing, active) { velocity.animateTo(if (playing && active) 1f else 0f, tween(380)) }
    LaunchedEffect(active, playing) {
        if (!active) return@LaunchedEffect
        var previous = withFrameNanos { it }
        while (isActive && (latestPlaying || velocity.value > .001f)) {
            if ((currentCoroutineContext()[MotionDurationScale]?.scaleFactor ?: 1f) == 0f) break
            withFrameNanos { now ->
                angle = HarshMotion.advance(angle, (now - previous) / 1_000_000L, velocity.value)
                previous = now
            }
        }
    }
    val accent = LocalMaterialTheme.current.primary
    var drag by remember { mutableFloatStateOf(0f) }
    Box(modifier.fillMaxWidth().aspectRatio(1f).padding(14.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.fillMaxSize().shadow(if (playing) 20.dp else 6.dp, CircleShape, ambientColor = accent, spotColor = accent)
            .border(1.dp, accent.copy(alpha = .45f), CircleShape).padding(8.dp)
            .pointerInput(song.id) {
                detectHorizontalDragGestures(onDragStart = { drag = 0f }, onHorizontalDrag = { change, amount -> change.consume(); drag += amount }, onDragEnd = { if (kotlin.math.abs(drag) > 60.dp.toPx()) onSwipe(drag < 0f) })
            }.clip(CircleShape).clickable(onClickLabel = "Open album", onClick = onOpenAlbum)
            .graphicsLayer { rotationZ = angle }
            .background(Brush.radialGradient(listOf(Color(0xFF30223F), Color(0xFF050409), Color(0xFF17121F))))) {
            Canvas(Modifier.fillMaxSize()) {
                for (i in 1..15) drawCircle(Color.White.copy(alpha = .035f), size.minDimension * (.19f + i * .018f), style = Stroke(1.dp.toPx()))
            }
            Crossfade(song.albumArtUriString, animationSpec = tween(420), modifier = Modifier.fillMaxSize(.76f).align(Alignment.Center).clip(CircleShape), label = "Actual song artwork") { uri ->
                if (uri.isNullOrBlank()) Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(accent.copy(alpha = .65f), Color(0xFF171025)))), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.MusicNote, song.title, Modifier.size(64.dp), tint = Color.White)
                } else OptimizedAlbumArt(uri, song.title, Modifier.fillMaxSize())
            }
            Box(Modifier.size(12.dp).align(Alignment.Center).clip(CircleShape).background(Color(0xFF09070D)).border(2.dp, Color.White.copy(alpha = .45f), CircleShape))
        }
    }
}

/** Decorative playback-state waveform, deliberately NOT represented as audio-frequency analysis. */
@Composable internal fun HarshWaveform(playing: Boolean, visible: Boolean, modifier: Modifier = Modifier) {
    val lifecycle by LocalLifecycleOwner.current.lifecycle.currentStateAsState()
    val active = playing && visible && lifecycle.isAtLeast(Lifecycle.State.RESUMED)
    var phase by rememberSaveable { mutableFloatStateOf(0f) }
    LaunchedEffect(active) {
        if (!active) return@LaunchedEffect
        var previous = withFrameNanos { it }
        while (isActive) {
            if ((currentCoroutineContext()[MotionDurationScale]?.scaleFactor ?: 1f) == 0f) break
            withFrameNanos { now -> phase += ((now - previous) / 1_000_000_000f).coerceAtMost(.064f) * 3f; previous = now }
        }
    }
    val accent = LocalMaterialTheme.current.primary
    Canvas(modifier.fillMaxWidth().height(36.dp).semantics { contentDescription = "Playback-state waveform" }.padding(horizontal = 24.dp, vertical = 4.dp)) {
        val count = 40
        val step = size.width / count
        for (i in 0 until count) {
            val h = size.height * HarshMotion.bar(i, phase)
            drawLine(accent.copy(alpha = if (playing) .55f + .45f * HarshMotion.bar(i, phase) else .25f),
                Offset(step * (i + .5f), (size.height - h) / 2), Offset(step * (i + .5f), (size.height + h) / 2),
                strokeWidth = (step * .42f).coerceAtLeast(1f), cap = StrokeCap.Round)
        }
    }
}

@Composable internal fun HarshTransportControls(playing: Boolean, previous: () -> Unit, toggle: () -> Unit, next: () -> Unit, modifier: Modifier) {
    val colors = LocalMaterialTheme.current
    Row(modifier.fillMaxWidth().height(80.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
        androidx.compose.material3.IconButton(onClick = previous, modifier = Modifier.size(56.dp)) {
            Icon(androidx.compose.material.icons.Icons.Rounded.SkipPrevious, "Previous", Modifier.size(34.dp), tint = colors.onSurface)
        }
        val interaction = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
        val pressed by interaction.collectIsPressedAsState()
        val scale by androidx.compose.animation.core.animateFloatAsState(if (pressed) .9f else 1f, androidx.compose.animation.core.spring(dampingRatio = .55f), label = "Touch spring")
        Box(Modifier.size(76.dp).graphicsLayer { scaleX = scale; scaleY = scale }
            .shadow(if (pressed) 18.dp else 8.dp, CircleShape, ambientColor = colors.primary, spotColor = colors.primary)
            .clip(CircleShape).background(Brush.linearGradient(listOf(colors.primary, colors.primary.copy(alpha = .82f))))
            .clickable(interactionSource = interaction, indication = androidx.compose.material3.ripple(color = colors.onPrimary), onClick = toggle), contentAlignment = Alignment.Center) {
            Crossfade(playing, label = "Play pause") { value ->
                Icon(if (value) androidx.compose.material.icons.Icons.Rounded.Pause else androidx.compose.material.icons.Icons.Rounded.PlayArrow,
                    if (value) "Pause" else "Play", Modifier.size(38.dp), tint = colors.onPrimary)
            }
        }
        androidx.compose.material3.IconButton(onClick = next, modifier = Modifier.size(56.dp)) {
            Icon(androidx.compose.material.icons.Icons.Rounded.SkipNext, "Next", Modifier.size(34.dp), tint = colors.onSurface)
        }
    }
}
