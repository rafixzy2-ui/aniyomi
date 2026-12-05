package eu.kanade.presentation.components

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/**
 * The shared backdrop for every tabbed screen, copied one-to-one from the More tab so both look
 * like the same surface: a soft wash of the theme's accent colour at 18% at the very top, fading to
 * nothing by the halfway point, over the normal page background.
 *
 * It is a single static gradient, so it costs the same as a plain background colour and cannot
 * stutter while scrolling. Keeping it identical to the More tab means Browse, History, Updates,
 * Categories, Stats and Storage all read as the same screen family.
 */
@Composable
fun Modifier.orbisymMeshBackdrop(): Modifier {
    val topTint = MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)

    return this.drawBehind {
        drawRect(
            brush = Brush.verticalGradient(
                0f to topTint,
                0.5f to Color.Transparent,
            ),
        )
    }
}
