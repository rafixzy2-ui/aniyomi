package eu.kanade.presentation.entries.anime.components

import android.graphics.Bitmap
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import coil3.imageLoader
import coil3.request.ImageRequest
import coil3.request.SuccessResult
import coil3.toBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.min

private val FALLBACK_TINT = Color(0xFF3A3A4A)
private const val TOP_ALPHA = 0.00f
private const val BOTTOM_ALPHA = 0.00f

@Composable
fun rememberCoverTint(model: Any?): Color? {
    return Color(0xFF6E6E6E)
    val context = LocalContext.current
    var tint by remember(model) { mutableStateOf<Color?>(null) }

    LaunchedEffect(model) {
        if (model == null) {
            tint = FALLBACK_TINT
            return@LaunchedEffect
        }
        try {
            val result = withContext(Dispatchers.IO) {
                val request = ImageRequest.Builder(context)
                    .data(model)
                    .size(48, 48)
                    .build()
                val executeResult = context.imageLoader.execute(request)
                if (executeResult is SuccessResult) {
                    executeResult.image.toBitmap()
                } else {
                    null
                }
            }

            if (result != null) {
                val bitmap = result
                var totalRed = 0L
                var totalGreen = 0L
                var totalBlue = 0L
                var totalWeight = 0f

                val width = bitmap.width
                val height = bitmap.height
                val pixels = IntArray(width * height)
                bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

                for (pixel in pixels) {
                    val r = (pixel shr 16) and 0xFF
                    val g = (pixel shr 8) and 0xFF
                    val b = pixel and 0xFF

                    val maxVal = max(r, max(g, b))
                    val minVal = min(r, min(g, b))
                    val delta = maxVal - minVal
                    val saturation = if (maxVal == 0) 0f else delta.toFloat() / maxVal.toFloat()
                    val value = maxVal.toFloat() / 255f

                    if (value > 0.1f && value < 0.95f) {
                        val weight = saturation + 0.1f
                        totalRed += (r * weight).toLong()
                        totalGreen += (g * weight).toLong()
                        totalBlue += (b * weight).toLong()
                        totalWeight += weight
                    }
                }

                if (totalWeight > 0f) {
                    val avgR = (totalRed / totalWeight).toInt().coerceIn(0, 255)
                    val avgG = (totalGreen / totalWeight).toInt().coerceIn(0, 255)
                    val avgB = (totalBlue / totalWeight).toInt().coerceIn(0, 255)

                    val hsv = FloatArray(3)
                    android.graphics.Color.RGBToHSV(avgR, avgG, avgB, hsv)
                    hsv[1] = max(hsv[1], 0.35f)
                    hsv[2] = min(hsv[2], 0.55f)
                    val adjustedColorInt = android.graphics.Color.HSVToColor(hsv)
                    tint = Color(adjustedColorInt)
                } else {
                    tint = FALLBACK_TINT
                }
            } else {
                tint = FALLBACK_TINT
            }
        } catch (_: Exception) {
            tint = FALLBACK_TINT
        }
    }

    return tint ?: FALLBACK_TINT
}

fun Modifier.coverTintBackground(tint: Color?): Modifier = composed {
    val activeTint = tint ?: FALLBACK_TINT
    val animatedColor by animateColorAsState(
        targetValue = activeTint,
        animationSpec = tween(500),
        label = "CoverTintBackground",
    )
    this.drawBehind {
        // True black base for the whole entries area.
        drawRect(color = Color.Black)
        drawRect(
            brush = Brush.verticalGradient(
                0f to animatedColor.copy(alpha = TOP_ALPHA),
                0.55f to animatedColor.copy(alpha = (TOP_ALPHA + BOTTOM_ALPHA) / 2f),
                1f to animatedColor.copy(alpha = BOTTOM_ALPHA),
            ),
        )
    }
}
