package fr.spotifeur.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.material3.ColorScheme
import fr.spotifeur.data.preferences.HarshExperience
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path

/** Fixed, theme-owned scenery. It deliberately takes no Song or album-colour argument. */
@Composable
fun HarshThemeBackdrop(modifier: Modifier = Modifier) {
    val p = LocalHarshAppearance.current
    val c = MaterialTheme.colorScheme
    Canvas(modifier) { drawScene(p,c) }
}

@Composable
fun Modifier.harshThemeBackground(): Modifier {
    val p=LocalHarshAppearance.current
    val c=MaterialTheme.colorScheme
    return if (p.liquidGlass) this else drawBehind { drawScene(p,c) }
}

private fun DrawScope.drawScene(p: HarshExperience,c: ColorScheme) {
        val w = size.width; val h = size.height
        drawRect(c.background)
        val center = Offset(w * .92f, h * .20f)
        drawCircle(Brush.radialGradient(listOf(c.primary.copy(alpha = if (p.dark) .065f else .10f), Color.Transparent), center, w * .85f), w * .85f, center)
        val curve = Path().apply {
            moveTo(w, h * .60f); cubicTo(w * .70f, h * .69f, w * 1.06f, h * .86f, w * .18f, h)
            lineTo(w, h); close()
        }
        drawPath(curve, Brush.linearGradient(listOf(c.primary.copy(alpha = if (p.dark) .15f else .12f), Color.Transparent), Offset(w,h), Offset(0f,h*.60f)))
        if (!p.dark) {
            drawCircle(c.primary.copy(alpha=.055f), w * .21f, Offset(w * .97f,h*.25f))
            drawCircle(c.primary.copy(alpha=.045f), w * .065f, Offset(w * .11f,h*.20f))
        }
        if (p.liquidGlass) {
            drawCircle(
                Brush.radialGradient(listOf(Color.White.copy(alpha=.09f), c.primary.copy(alpha=.10f), Color.Transparent), Offset(w*.16f,h*.15f), w*.72f),
                w*.72f, Offset(w*.16f,h*.15f)
            )
            drawCircle(c.primary.copy(alpha=.055f), w*.24f, Offset(w*.92f,h*.63f))
        }
}
