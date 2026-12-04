package eu.kanade.presentation.components

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * The poster-like masthead used by the tab screens: a tiny "// SECTION" kicker over a very large,
 * tight-tracked title. Sized to fit inside the 64dp top app bar without clipping.
 */
@Composable
fun OrbisymHeaderTitle(
    title: String?,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    count: Int = 0,
) {
    Column(modifier = modifier) {
        Text(
            text = "// ${title?.uppercase() ?: ""}",
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.40f),
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 3.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (count > 0) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = title ?: "",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 36.sp,
                    lineHeight = 38.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = (-1.3).sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, false),
                )
                val countAlpha = if (isSystemInDarkTheme()) 0.72f else 0.60f
                Text(
                    text = "$count",
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = countAlpha),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(start = 4.dp),
                )
            }
        } else {
            Text(
                text = title ?: "",
                color = MaterialTheme.colorScheme.onBackground,
                fontSize = 36.sp,
                lineHeight = 38.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = (-1.3).sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        subtitle?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.60f),
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
