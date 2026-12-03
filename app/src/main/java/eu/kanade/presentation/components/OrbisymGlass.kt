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
 * The soft violet and blue bloom from the design references, painted straight onto the canvas.
 *
 * Deliberately only three flat gradient fills: no blur, no animation, no bitmaps, so it costs the
 * same as a plain background colour and cannot stutter while scrolling. The colours are fixed on
 * purpose, so the effect looks identical whichever app theme is selected; because they are drawn
 * with transparency, light themes only get a soft lavender tint instead of unreadable text.
 */
fun Modifier.orbisymGlowBackdrop(): Modifier = drawBehind {
    val width = size.width
    val height = size.height

    // Large violet bloom near the top, fading into nothing.
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFF8B5CF6).copy(alpha = 0.55f),
                Color(0xFF6D28D9).copy(alpha = 0.22f),
                Color.Transparent,
            ),
            center = Offset(width * 0.5f, height * 0.08f),
            radius = width * 0.95f,
        ),
    )

    // A quieter blue bloom off to the side, so the two colours mix like the references.
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFF3B82F6).copy(alpha = 0.30f),
                Color.Transparent,
            ),
            center = Offset(width * 0.95f, height * 0.32f),
            radius = width * 0.8f,
        ),
    )

    // Deep base tint so the page fades back to black towards the bottom.
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF1E1B4B).copy(alpha = 0.30f),
                Color.Transparent,
            ),
            startY = 0f,
            endY = height * 0.75f,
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
