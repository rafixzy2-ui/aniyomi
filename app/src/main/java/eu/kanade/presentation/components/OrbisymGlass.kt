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
 * "Deep Nebula": near-black at the very top, deep indigo through the middle and an electric
 * violet bloom rising out of the bottom right, with a cool light shaft spilling in from the
 * top left corner. Colours are taken straight from the reference palette (#000008, #080523,
 * #010094, #261598, #7548D2).
 *
 * The top stays almost black on purpose so the title and the tab row sit on a calm surface and
 * the header can be fully transparent, with no bar and no seam anywhere.
 *
 * Deliberately only three flat gradient fills: no blur, no animation, no bitmaps, so it costs the
 * same as a plain background colour and cannot stutter while scrolling. Because they are drawn
 * with transparency, light themes just get a soft tint instead of unreadable text.
 */
fun Modifier.orbisymGlowBackdrop(): Modifier = drawBehind {
    val width = size.width
    val height = size.height

    // Black -> deep indigo -> violet, running from the top left to the bottom right corner.
    drawRect(
        brush = Brush.linearGradient(
            colorStops = arrayOf(
                0.00f to Color(0xFF03040F).copy(alpha = 0.96f),
                0.28f to Color(0xFF080523).copy(alpha = 0.90f),
                0.55f to Color(0xFF010094).copy(alpha = 0.74f),
                0.80f to Color(0xFF261598).copy(alpha = 0.66f),
                1.00f to Color(0xFF7548D2).copy(alpha = 0.62f),
            ),
            start = Offset(0f, 0f),
            end = Offset(width, height),
        ),
    )

    // Cool light shaft pouring in from the top left corner.
    drawRect(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0.00f to Color(0xFF5B8CFF).copy(alpha = 0.22f),
                0.45f to Color(0xFF1E3ED6).copy(alpha = 0.10f),
                1.00f to Color.Transparent,
            ),
            center = Offset(0f, 0f),
            radius = width * 0.95f,
        ),
    )

    // The violet bloom that gives the nebula its glow.
    drawRect(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0.00f to Color(0xFF8B5CF6).copy(alpha = 0.40f),
                0.55f to Color(0xFF7548D2).copy(alpha = 0.20f),
                1.00f to Color.Transparent,
            ),
            center = Offset(width * 0.90f, height * 0.94f),
            radius = width * 0.95f,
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
