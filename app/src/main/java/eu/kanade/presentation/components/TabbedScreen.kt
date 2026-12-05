package eu.kanade.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.sp
import dev.icerock.moko.resources.StringResource
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.launch
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun TabbedScreen(
    titleRes: StringResource?,
    tabs: ImmutableList<TabContent>,
    modifier: Modifier = Modifier,
    state: PagerState = rememberPagerState { tabs.size },
    mangaSearchQuery: String? = null,
    onChangeMangaSearchQuery: (String?) -> Unit = {},
    scrollable: Boolean = false,
    animeSearchQuery: String? = null,
    onChangeAnimeSearchQuery: (String?) -> Unit = {},

) {
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // The nebula is painted behind the whole screen, header included, and both the scaffold and
    // the app bar are transparent so there is no strip or seam above the tabs at all.
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .orbisymMeshBackdrop(),
        )

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                if (titleRes != null) {
                    val tab = tabs[state.currentPage]
                    val searchEnabled = tab.searchEnabled

                    val actualQuery = when (state.currentPage % 2) {
                        1 -> mangaSearchQuery // History and Browse
                        else -> animeSearchQuery
                    }

                    val actualOnChange = when (state.currentPage % 2) {
                        1 -> onChangeMangaSearchQuery // History and Browse
                        else -> onChangeAnimeSearchQuery
                    }

                    SearchToolbar(
                        titleContent = {
                            OrbisymHeaderTitle(
                                title = stringResource(titleRes),
                                count = tab.numberTitle,
                            )
                        },
                        searchEnabled = searchEnabled,
                        searchQuery = if (searchEnabled) actualQuery else null,
                        onChangeSearchQuery = actualOnChange,
                        actions = { AppBarActions(tab.actions) },
                        navigateUp = tab.navigateUp,
                        backgroundColor = Color.Transparent,
                    )
                }
            },
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        ) { contentPadding ->
            Column(
                modifier = Modifier
                    .padding(
                        top = contentPadding.calculateTopPadding(),
                        start = contentPadding.calculateStartPadding(LocalLayoutDirection.current),
                        end = contentPadding.calculateEndPadding(LocalLayoutDirection.current),
                    )
                    .fillMaxSize(),
            ) {
                OrbisymTabRow(
                    tabs = tabs,
                    selectedTabIndex = state.currentPage,
                    onSelect = { index -> scope.launch { state.animateScrollToPage(index) } },
                )

                HorizontalPager(
                    modifier = Modifier.fillMaxSize(),
                    state = state,
                    verticalAlignment = Alignment.Top,
                ) { page ->
                    tabs[page].content(
                        PaddingValues(bottom = contentPadding.calculateBottomPadding()),
                        snackbarHostState,
                    )
                }
            }
        }
    }
}

/**
 * The page title, sized and spaced so it reads as a headline instead of default body text.
 */
@Composable
private fun OrbisymHeaderTitle(
    title: String,
    count: Int = 0,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = (-0.6).sp,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (count > 0) {
            Spacer(Modifier.width(8.dp))
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.85f),
                maxLines = 1,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.12f))
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            )
        }
    }
}

data class TabContent(
    val titleRes: StringResource,
    val badgeNumber: Int? = null,
    val searchEnabled: Boolean = false,
    val actions: ImmutableList<AppBar.AppBarAction> = persistentListOf(),
    val content: @Composable (contentPadding: PaddingValues, snackbarHostState: SnackbarHostState) -> Unit,
    val numberTitle: Int = 0,
    val cancelAction: () -> Unit = {},
    val navigateUp: (() -> Unit)? = null,
)

/**
 * The tab switcher: a row of frosted pills floating on the nebula. Only the selected pill is
 * filled, and every colour cross-fades, so tapping or swiping a tab glides the pill across
 * instead of snapping. The row itself scrolls sideways and keeps the selected pill in view.
 */
@Composable
private fun OrbisymTabRow(
    tabs: ImmutableList<TabContent>,
    selectedTabIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val chipShape = RoundedCornerShape(50)
    val listState = rememberLazyListState()

    LaunchedEffect(selectedTabIndex) {
        listState.animateScrollToItem((selectedTabIndex - 1).coerceAtLeast(0))
    }

    LazyRow(
        state = listState,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items(tabs.size) { index ->
            val tab = tabs[index]
            val selected = index == selectedTabIndex

            val chipBackground by animateColorAsState(
                targetValue = if (selected) Color.White.copy(alpha = 0.16f) else Color.Transparent,
                animationSpec = tween(durationMillis = 220),
            )
            val chipBorder by animateColorAsState(
                targetValue = if (selected) {
                    Color.White.copy(alpha = 0.34f)
                } else {
                    Color.White.copy(alpha = 0.10f)
                },
                animationSpec = tween(durationMillis = 220),
            )
            val chipText by animateColorAsState(
                targetValue = if (selected) {
                    MaterialTheme.colorScheme.onBackground
                } else {
                    MaterialTheme.colorScheme.onBackground.copy(alpha = 0.62f)
                },
                animationSpec = tween(durationMillis = 220),
            )

            Row(
                modifier = Modifier
                    .orbisymGlass(
                        fill = if (selected) 0.16f else 0.04f,
                        borderAlpha = if (selected) 0.32f else 0.10f,
                        shape = chipShape,
                    )
                    .clickable { onSelect(index) }
                    .padding(horizontal = 16.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(tab.titleRes),
                    fontSize = 13.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    letterSpacing = 0.2.sp,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    letterSpacing = 0.2.sp,
                    color = chipText,
                    maxLines = 1,
                )
                val badge = tab.badgeNumber
                if (badge != null) {
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = badge.toString(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        fontWeight = FontWeight.Medium,
                        color = chipText.copy(alpha = 0.75f),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
