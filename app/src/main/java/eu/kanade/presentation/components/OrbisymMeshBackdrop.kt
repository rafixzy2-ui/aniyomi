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
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private const val MESH_LOOP_MILLIS = 26_000

/**
 * One soft circle of light that fades out completely at its edge, so blooms can overlap without
 * ever showing a hard rim.
 */
private fun DrawScope.meshBloom(
    center: Offset,
    radius: Float,
    core: Color,
    coreAlpha: Float,
    mid: Color,
    midAlpha: Float,
) {
    drawRect(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0.00f to core.copy(alpha = coreAlpha),
                0.55f to mid.copy(alpha = midAlpha),
                1.00f to Color.Transparent,
            ),
            center = center,
            radius = radius,
        ),
    )
}

/**
 * A slow, endlessly looping "living mesh" of light: five dim blooms drift on separate orbits, so the
 * glow rolls from the middle of the screen out to the corners and back. Everything sits on true
 * black and stays low alpha, so it reads as a dark glow instead of a flat wash and the text always
 * stays crisp.
 *
 * The animation value is read inside the draw block, so a new frame only redraws this background and
 * never recomposes the screen. No blur, no bitmaps, no new libraries.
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

        // True black base, so the whole thing stays dark.
        drawRect(Color(0xFF04040C))

        // Indigo core drifting through the upper half.
        meshBloom(
            center = Offset(w * (0.50f + 0.14f * cos(cycle)), h * (0.32f + 0.09f * sin(cycle + 0.6f))),
            radius = w * 1.10f,
            core = Color(0xFF33207A),
            coreAlpha = 0.42f,
            mid = Color(0xFF1B1244),
            midAlpha = 0.20f,
        )

        // Violet glow breathing in the bottom right corner.
        meshBloom(
            center = Offset(w * (0.86f + 0.09f * cos(cycle + 2.1f)), h * (0.92f + 0.07f * sin(cycle + 1.3f))),
            radius = w * 0.95f,
            core = Color(0xFF6B3FD0),
            coreAlpha = 0.34f,
            mid = Color(0xFF3A1E86),
            midAlpha = 0.16f,
        )

        // Cool blue shaft leaning in from the top left.
        meshBloom(
            center = Offset(w * (0.05f + 0.06f * sin(cycle * 0.8f)), h * 0.02f),
            radius = w * 0.90f,
            core = Color(0xFF2448C8),
            coreAlpha = 0.22f,
            mid = Color(0xFF152C7A),
            midAlpha = 0.08f,
        )

        // Two more dim blooms, so the light keeps wandering instead of circling one spot.
        meshBloom(
            center = Offset(w * (0.16f + 0.09f * sin(cycle + 3.4f)), h * 1.02f),
            radius = w * 0.78f,
            core = Color(0xFF3D2A9E),
            coreAlpha = 0.26f,
            mid = Color(0xFF221452),
            midAlpha = 0.12f,
        )
        meshBloom(
            center = Offset(w * 1.04f, h * (0.56f + 0.06f * sin(cycle * 0.6f + 1.1f))),
            radius = w * 0.88f,
            core = Color(0xFF2A1A6E),
            coreAlpha = 0.28f,
            mid = Color(0xFF181040),
            midAlpha = 0.12f,
        )

        // Quiet scrim over the header area so the title always has a calm surface behind it.
        drawRect(
            brush = Brush.verticalGradient(
                colorStops = arrayOf(
                    0.00f to Color.Black.copy(alpha = 0.62f),
                    0.35f to Color.Black.copy(alpha = 0.12f),
                    1.00f to Color.Transparent,
                ),
                startY = 0f,
                endY = h * 0.45f,
            ),
            size = Size(w, h * 0.45f),
        )
    }
}
