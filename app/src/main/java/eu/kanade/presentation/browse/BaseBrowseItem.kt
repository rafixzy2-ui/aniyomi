package eu.kanade.presentation.browse

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.components.orbisymGlass
import tachiyomi.presentation.core.components.material.padding

@Composable
fun BaseBrowseItem(
    modifier: Modifier = Modifier,
    onClickItem: () -> Unit = {},
    onLongClickItem: () -> Unit = {},
    shape: Shape = BrowseRowShape,
    verticalPadding: Dp = 4.dp,
    icon: @Composable RowScope.() -> Unit = {},
    action: @Composable RowScope.() -> Unit = {},
    content: @Composable RowScope.() -> Unit = {},
) {
    Row(
        modifier = modifier
            // Frosted glass row. Rows of the same section share one card, so only the first and
            // the last row of a section keep the rounded corners.
            .padding(horizontal = 10.dp, vertical = verticalPadding)
            .orbisymGlass(fill = 0.06f, borderAlpha = 0.12f, shape = shape)
            .combinedClickable(
                onClick = onClickItem,
                onLongClick = onLongClickItem,
            )
            .padding(
                horizontal = MaterialTheme.padding.medium,
                vertical = MaterialTheme.padding.small,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icon()
        content()
        action()
    }
}

val BrowseRowShape = RoundedCornerShape(22.dp)

/**
 * Shape of one row of a section. Rows inside a section are square so that they join into a
 * single glass card, and only the first and last row keep the rounded corners.
 */
fun browseSectionShape(isFirst: Boolean, isLast: Boolean): Shape = RoundedCornerShape(
    topStart = if (isFirst) 22.dp else 0.dp,
    topEnd = if (isFirst) 22.dp else 0.dp,
    bottomEnd = if (isLast) 22.dp else 0.dp,
    bottomStart = if (isLast) 22.dp else 0.dp,
)
