package eu.kanade.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val GlassPill = RoundedCornerShape(50)
private val GlassCard = RoundedCornerShape(16.dp)

fun Modifier.orbisymGlass(
    fill: Float = 0.24f,
    borderAlpha: Float = 0.48f,
    shape: Shape = GlassPill,
): Modifier = this
    .clip(shape)
    .background(Color.White.copy(alpha = fill))
    .border(width = 1.dp, color = Color.White.copy(alpha = borderAlpha), shape = shape)

fun Modifier.orbisymGlassCard(): Modifier = this.orbisymGlass(fill = 0.14f, borderAlpha = 0.30f, shape = GlassCard)

/**
 * The plum-on-black glow from the design references: dark at the very top, a soft magenta bloom
 * behind the first rows, and everything fading back to black at the bottom.
 *
 * The top is left fully black on purpose, so the header bar (which uses the page background colour)
 * and the content below it read as one continuous surface with no seam and no band.
 *
 * Deliberately only three flat gradient fills: no blur, no animation, no bitmaps, so it costs the
 * same as a plain background colour and cannot stutter while scrolling. The colours are fixed, so
 * the effect looks the same whichever app theme is selected; because they are drawn with
 * transparency, light themes just get a soft tint instead of unreadable text.
 */
fun Modifier.orbisymGlowBackdrop(): Modifier = drawBehind {
    val width = size.width
    val height = size.height

    // Black at the top, deep plum through the middle, black again at the bottom.
    drawRect(
        brush = Brush.verticalGradient(
            colorStops = arrayOf(
                0.00f to Color.Transparent,
                0.10f to Color(0xFF3B0F4D).copy(alpha = 0.55f),
                0.34f to Color(0xFF2A0B3D).copy(alpha = 0.40f),
                0.66f to Color(0xFF160A2B).copy(alpha = 0.26f),
                0.90f to Color.Transparent,
            ),
            startY = 0f,
            endY = height,
        ),
    )

    // The magenta bloom sitting behind the first rows, like the glow around the panel
    // in the reference. Wide and very soft, so it never reads as a band.
    drawRect(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0.00f to Color(0xFFB31FC0).copy(alpha = 0.34f),
                0.50f to Color(0xFF7C1FA0).copy(alpha = 0.16f),
                1.00f to Color.Transparent,
            ),
            center = Offset(width * 0.62f, height * 0.16f),
            radius = width * 0.95f,
        ),
    )

    // A cool indigo bloom in the lower right, so it reads deep and glassy
    // instead of one flat colour.
    drawRect(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0.00f to Color(0xFF2A3FD6).copy(alpha = 0.18f),
                1.00f to Color.Transparent,
            ),
            center = Offset(width * 1.02f, height * 0.72f),
            radius = width * 0.85f,
        ),
    )
}

@Composable
fun OrbisymGlassChip(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    Row(
        modifier = modifier.orbisymGlass().padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(12.dp),
            )
            Spacer(Modifier.width(4.dp))
        }
        Text(
            text = text,
            color = Color.White.copy(alpha = 0.95f),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 0.3.sp,
            maxLines = 1,
        )
    }
}

@Composable
fun OrbisymGlassCircle(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 38.dp,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.10f))
            .border(width = 1.dp, color = Color.White.copy(alpha = 0.22f), shape = CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White.copy(alpha = 0.92f),
            modifier = Modifier.size(size / 2),
        )
    }
}
