package eu.kanade.presentation.more.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastForEachIndexed
import eu.kanade.presentation.more.settings.screen.SearchableSettings
import eu.kanade.presentation.more.settings.widget.PreferenceGroupHeader
import kotlinx.coroutines.delay
import tachiyomi.presentation.core.components.ScrollbarLazyColumn
import kotlin.time.Duration.Companion.seconds

/**
 * Preference Screen composable which contains a list of [Preference] items
 * @param items [Preference] items which should be displayed on the preference screen. An item can be a single [PreferenceItem] or a group ([Preference.PreferenceGroup])
 * @param modifier [Modifier] to be applied to the preferenceScreen layout
 */
@Composable
fun PreferenceScreen(
    items: List<Preference>,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(0.dp),
) {
    val state = rememberLazyListState()
    val blocks = remember(items) { items.toPreferenceBlocks() }
    val highlightKey = SearchableSettings.highlightKey
    if (highlightKey != null) {
        LaunchedEffect(Unit) {
            val i = blocks.findHighlightedIndex(highlightKey)
            if (i >= 0) {
                delay(0.5.seconds)
                state.animateScrollToItem(i)
            }
            SearchableSettings.highlightKey = null
        }
    }

    ScrollbarLazyColumn(
        modifier = modifier,
        state = state,
        contentPadding = contentPadding,
    ) {
        blocks.fastForEachIndexed { i, block ->
            when (block) {
                // A titled group of options: one card, like a group in the More tab
                is PreferenceBlock.Section -> item {
                    Column {
                        PreferenceGroupHeader(title = block.group.title)
                        Column(modifier = PreferenceGroupCardModifier) {
                            block.group.preferenceItems.fastForEachIndexed { index, item ->
                                CompositionLocalProvider(
                                    LocalPreferenceInGroup provides true,
                                    LocalPreferenceShowDivider provides (index > 0),
                                ) {
                                    PreferenceItem(item = item, highlightKey = highlightKey)
                                }
                            }
                        }
                        if (i < blocks.lastIndex) Spacer(modifier = Modifier.height(12.dp))
                    }
                }

                // Options that are not in a group share one card, like a group in the More tab
                is PreferenceBlock.RowGroup -> item {
                    Column {
                        Column(modifier = PreferenceGroupCardModifier) {
                            block.items.fastForEachIndexed { index, item ->
                                CompositionLocalProvider(
                                    LocalPreferenceInGroup provides true,
                                    LocalPreferenceShowDivider provides (index > 0),
                                ) {
                                    PreferenceItem(item = item, highlightKey = highlightKey)
                                }
                            }
                        }
                        if (i < blocks.lastIndex) Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
        }
    }
}

private val PreferenceGroupShape = RoundedCornerShape(22.dp)

private val PreferenceGroupCardModifier: Modifier
    @Composable get() = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp)
        .clip(PreferenceGroupShape)
        .background(Color.White.copy(alpha = 0.06f))
        .border(1.dp, Color.White.copy(alpha = 0.12f), PreferenceGroupShape)

private sealed class PreferenceBlock {
    class Section(val group: Preference.PreferenceGroup) : PreferenceBlock()
    class RowGroup(val items: List<Preference.PreferenceItem<*>>) : PreferenceBlock()
}

private fun List<Preference>.toPreferenceBlocks(): List<PreferenceBlock> {
    val blocks = mutableListOf<PreferenceBlock>()
    val looseItems = mutableListOf<Preference.PreferenceItem<*>>()
    for (preference in this) {
        when (preference) {
            is Preference.PreferenceGroup -> {
                if (preference.enabled) {
                    if (looseItems.isNotEmpty()) {
                        blocks += PreferenceBlock.RowGroup(looseItems.toList())
                        looseItems.clear()
                    }
                    blocks += PreferenceBlock.Section(preference)
                }
            }
            is Preference.PreferenceItem<*> -> looseItems += preference
        }
    }
    if (looseItems.isNotEmpty()) {
        blocks += PreferenceBlock.RowGroup(looseItems.toList())
    }
    return blocks
}

private fun List<PreferenceBlock>.findHighlightedIndex(highlightKey: String): Int {
    forEachIndexed { index, block ->
        val found = when (block) {
            is PreferenceBlock.Section -> block.group.preferenceItems.any { it.title == highlightKey }
            is PreferenceBlock.RowGroup -> block.items.any { it.title == highlightKey }
        }
        if (found) return index
    }
    return -1
}
