package eu.kanade.presentation.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val MESH_LOOP_MILLIS = 26_000

/**
 * One soft circle of light that fades out completely at its edge. It is drawn only inside its own
 * square instead of across the whole screen, which keeps the per-frame fill cost low.
 */
private fun DrawScope.meshBloom(
    center: Offset,
    radius: Float,
    core: Color,
    coreAlpha: Float,
    mid: Color,
    midAlpha: Float,
) {
    translate(left = center.x - radius, top = center.y - radius) {
        drawRect(
            brush = Brush.radialGradient(
                colorStops = arrayOf(
                    0.00f to core.copy(alpha = coreAlpha),
                    0.55f to mid.copy(alpha = midAlpha),
                    1.00f to Color.Transparent,
                ),
                center = Offset(radius, radius),
                radius = radius,
            ),
            size = Size(radius * 2f, radius * 2f),
        )
    }
}

/**
 * The quiet, near-black backdrop used across the app: three dim steel-blue blooms drifting on a slow
 * 26 second loop over a black-navy base. No violet, no bright wash, just enough movement that the
 * surface feels alive while text stays perfectly readable.
 *
 * Each bloom is drawn inside its own square (not full screen), so the cost per frame is a fraction of
 * a full-screen gradient. The animation is read in the draw phase, so it never recomposes the screen.
 */
@Composable
fun Modifier.orbisymMeshBackdrop(): Modifier {
    val drift = rememberInfiniteTransition(label = "orbisym-mesh")
        .animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = MESH_LOOP_MILLIS, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "orbisym-drift",
        )

    return this.drawBehind {
        val cycle = drift.value * 2f * PI.toFloat()
        val w = size.width
        val h = size.height

        // Black-navy base, matching the flat background of the More tab.
        drawRect(Color(0xFF05080F))

        // Steel blue glow wandering through the upper half.
        meshBloom(
            center = Offset(w * (0.46f + 0.12f * cos(cycle)), h * (0.28f + 0.07f * sin(cycle + 0.6f))),
            radius = w * 0.70f,
            core = Color(0xFF162A52),
            coreAlpha = 0.55f,
            mid = Color(0xFF0A1226),
            midAlpha = 0.22f,
        )

        // Cool teal breathes in from the bottom right.
        meshBloom(
            center = Offset(w * (0.88f + 0.08f * cos(cycle + 2.1f)), h * (0.94f + 0.06f * sin(cycle + 1.3f))),
            radius = w * 0.62f,
            core = Color(0xFF123441),
            coreAlpha = 0.45f,
            mid = Color(0xFF08171F),
            midAlpha = 0.18f,
        )

        // Faint navy pool drifting along the bottom left, so the light never sits still.
        meshBloom(
            center = Offset(w * (0.14f + 0.10f * sin(cycle + 3.4f)), h * (1.00f + 0.04f * cos(cycle))),
            radius = w * 0.55f,
            core = Color(0xFF1A2148),
            coreAlpha = 0.38f,
            mid = Color(0xFF0B1024),
            midAlpha = 0.16f,
        )

        // Quiet scrim over the header area so the title always has a calm surface behind it.
        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.00f to Color.Black.copy(alpha = 0.50f),
                    1.00f to Color.Transparent,
                ),
                startY = 0f,
                endY = h * 0.32f,
            ),
            size = Size(w, h * 0.32f),
        )
    }
}
