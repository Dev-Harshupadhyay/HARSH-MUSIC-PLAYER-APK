package fr.spotifeur.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp

/** Frosted translucent fill plus a fine specular edge; leaves other appearances untouched. */
@Composable
fun Modifier.liquidGlassSurface(shape: Shape = RoundedCornerShape(20.dp)): Modifier {
    if (!LocalHarshAppearance.current.liquidGlass) return this
    val accent = androidx.compose.material3.MaterialTheme.colorScheme.primary
    return clip(shape)
        .background(
            Brush.linearGradient(
                listOf(Color.White.copy(alpha = .17f), accent.copy(alpha = .11f), Color.White.copy(alpha = .035f)),
            ),
            shape,
        )
        .border(
            1.dp,
            Brush.linearGradient(listOf(Color.White.copy(alpha = .52f), accent.copy(alpha = .34f), Color.White.copy(alpha = .12f))),
            shape,
        )
}
