package eu.kanade.tachiyomi.ui.discover

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage

@Composable
fun PremiumPosterCard(
    title: String,
    posterUrl: String?,
    scoreText: String?,
    rankText: String?,
    subtitle: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(targetValue = if (isPressed) 0.96f else 1.0f, label = "card_scale")

    val titleParts = remember(title) { splitSeasonLabel(title) }
    val cleanedTitle = titleParts.first
    val seasonLabel = titleParts.second

    val cardShape = RoundedCornerShape(16.dp)
    val badgeShape = RoundedCornerShape(8.dp)

    Column(
        modifier = modifier
            .width(140.dp)
            .scale(scale)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick,
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .shadow(elevation = 10.dp, shape = cardShape, clip = false)
                .clip(cardShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .border(
                    BorderStroke(
                        1.dp,
                        Brush.verticalGradient(
                            listOf(
                                Color.White.copy(alpha = 0.26f),
                                Color.White.copy(alpha = 0.06f),
                            ),
                        ),
                    ),
                    cardShape,
                ),
        ) {
            AsyncImage(
                model = posterUrl,
                contentDescription = null,
                modifier = Modifier.matchParentSize(),
                contentScale = ContentScale.Crop,
            )

            // Soft top scrim so the chips stay readable over bright artwork.
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color.Black.copy(alpha = 0.42f),
                                0.24f to Color.Transparent,
                            ),
                        ),
                    ),
            )

            if (rankText != null) {
                val parts = rankText.split(" ", limit = 2)
                val rankNum = parts.getOrNull(0) ?: ""
                val rankLabel = parts.getOrNull(1) ?: ""

                PosterBadge(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(6.dp)
                        .background(Color.Black.copy(alpha = 0.55f), badgeShape)
                        .border(0.5.dp, Color.White.copy(alpha = 0.16f), badgeShape),
                ) {
                    Text(
                        text = rankNum,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    if (rankLabel.isNotEmpty()) {
                        Text(
                            text = rankLabel.uppercase(),
                            color = Color.White.copy(alpha = 0.62f),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.8.sp,
                        )
                    }
                }
            }

            val scoreFloat = scoreText?.toFloatOrNull()
            if (scoreFloat != null) {
                val dotColor = when {
                    scoreFloat >= 8.0f -> Color(0xFF21D07A)
                    scoreFloat >= 6.5f -> Color(0xFFD2D531)
                    else -> Color(0xFFF65605)
                }
                PosterBadge(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .background(Color.Black.copy(alpha = 0.55f), badgeShape)
                        .border(0.5.dp, Color.White.copy(alpha = 0.16f), badgeShape),
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(dotColor, CircleShape)
                    )
                    Text(
                        text = scoreText,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }

        val displaySubtitle = remember(seasonLabel, subtitle) {
            when {
                seasonLabel != null && subtitle != null -> "$seasonLabel • $subtitle"
                seasonLabel != null -> seasonLabel
                else -> subtitle
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // The name lives under the card, like the reference: the studio artwork keeps its own title.
        Text(
            text = cleanedTitle,
            color = Color.White.copy(alpha = 0.95f),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 16.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )

        if (displaySubtitle != null) {
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = displaySubtitle,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.55f),
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun PosterBadge(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .height(23.dp)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            content = content,
        )
    }
}

private fun splitSeasonLabel(title: String): Pair<String, String?> {
    val patterns = listOf(
        Regex("""(?i)(?::\s*|\s+-\s+|\s+)(Season\s+\d+|[0-9]+(?:st|nd|rd|th)\s+Season|Part\s+\d+|Cour\s+\d+|The\s+Final\s+Season|Final\s+Season)(\s+(?:Season\s+\d+|[0-9]+(?:st|nd|rd|th)\s+Season|Part\s+\d+|Cour\s+\d+|The\s+Final\s+Season|Final\s+Season))*$""")
    )
    var bestClean = title.trim()
    var foundLabel: String? = null
    for (pattern in patterns) {
        val match = pattern.find(bestClean)
        if (match != null) {
            foundLabel = match.groupValues[1].trim()
            val remainder = bestClean.substring(0, match.range.first).trim()
            if (remainder.length >= 3) {
                bestClean = remainder
                break
            } else {
                foundLabel = null
            }
        }
    }
    return if (bestClean.length < 3) {
        Pair(title.trim(), null)
    } else {
        Pair(bestClean, foundLabel)
    }
}
