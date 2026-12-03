package eu.kanade.presentation.more

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.HelpOutline
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.Label
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.GetApp
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.QueryStats
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.VideoSettings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import eu.kanade.domain.ui.model.NavStyle
import eu.kanade.tachiyomi.R
import eu.kanade.tachiyomi.core.common.Constants
import eu.kanade.tachiyomi.ui.more.DownloadQueueState
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.components.ScrollbarLazyColumn
import tachiyomi.presentation.core.components.material.Scaffold
import tachiyomi.presentation.core.i18n.pluralStringResource
import tachiyomi.presentation.core.i18n.stringResource

@Composable
fun MoreScreen(
    downloadQueueStateProvider: () -> DownloadQueueState,
    downloadedOnly: Boolean,
    onDownloadedOnlyChange: (Boolean) -> Unit,
    incognitoMode: Boolean,
    onIncognitoModeChange: (Boolean) -> Unit,
    navStyle: NavStyle,
    onClickAlt: () -> Unit,
    onClickDownloadQueue: () -> Unit,
    onClickCategories: () -> Unit,
    onClickStats: () -> Unit,
    onClickStorage: () -> Unit,
    onClickDataAndStorage: () -> Unit,
    onClickPlayerSettings: () -> Unit,
    onClickSettings: () -> Unit,
    onClickLibrary: () -> Unit,
    onClickUpdates: () -> Unit,
    onClickAbout: () -> Unit,
) {
    val uriHandler = LocalUriHandler.current

    Scaffold { contentPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to MaterialTheme.colorScheme.primary.copy(alpha = 0.18f),
                        0.5f to Color.Transparent,
                    ),
                ),
        ) {
            ScrollbarLazyColumn(
                modifier = Modifier.padding(contentPadding),
            ) {
                item {
                    LogoHeader()
                }
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        MoreGroup {
                            MoreRow(
                                title = stringResource(MR.strings.label_downloaded_only),
                                subtitle = stringResource(MR.strings.downloaded_only_summary),
                                icon = Icons.Outlined.CloudOff,
                                trailing = {
                                    Switch(
                                        checked = downloadedOnly,
                                        onCheckedChange = onDownloadedOnlyChange,
                                    )
                                },
                            )
                            MoreDivider()
                            MoreRow(
                                title = stringResource(MR.strings.pref_incognito_mode),
                                subtitle = stringResource(AYMR.strings.pref_incognito_mode_summary),
                                icon = ImageVector.vectorResource(R.drawable.ic_glasses_24dp),
                                trailing = {
                                    Switch(
                                        checked = incognitoMode,
                                        onCheckedChange = onIncognitoModeChange,
                                    )
                                },
                            )
                        }

                        MoreGroup {
                            MoreRow(
                                title = navStyle.moreTab.options.title,
                                icon = navStyle.moreIcon,
                                onClick = onClickAlt,
                            )
                            MoreDivider()
                            MoreRow(
                                title = "Library",
                                icon = Icons.Outlined.Storage,
                                onClick = onClickLibrary,
                            )
                            MoreDivider()
                            MoreRow(
                                title = "Updates",
                                icon = Icons.Outlined.GetApp,
                                onClick = onClickUpdates,
                            )
                            MoreDivider()
                            val downloadQueueState = downloadQueueStateProvider()
                            MoreRow(
                                title = stringResource(MR.strings.label_download_queue),
                                subtitle = when (downloadQueueState) {
                                    DownloadQueueState.Stopped -> null
                                    is DownloadQueueState.Paused -> {
                                        val pending = downloadQueueState.pending
                                        if (pending == 0) {
                                            stringResource(MR.strings.paused)
                                        } else {
                                            "${stringResource(MR.strings.paused)} • ${
                                                pluralStringResource(
                                                    MR.plurals.download_queue_summary,
                                                    count = pending,
                                                    pending,
                                                )
                                            }"
                                        }
                                    }

                                    is DownloadQueueState.Downloading -> {
                                        val pending = downloadQueueState.pending
                                        pluralStringResource(
                                            MR.plurals.download_queue_summary,
                                            count = pending,
                                            pending,
                                        )
                                    }
                                },
                                icon = Icons.Outlined.GetApp,
                                onClick = onClickDownloadQueue,
                            )
                            MoreDivider()
                            MoreRow(
                                title = stringResource(AYMR.strings.general_categories),
                                icon = Icons.AutoMirrored.Outlined.Label,
                                onClick = onClickCategories,
                            )
                            MoreDivider()
                            MoreRow(
                                title = stringResource(MR.strings.label_stats),
                                icon = Icons.Outlined.QueryStats,
                                onClick = onClickStats,
                            )
                            MoreDivider()
                            MoreRow(
                                title = stringResource(MR.strings.label_data_storage),
                                icon = Icons.Outlined.Storage,
                                onClick = onClickDataAndStorage,
                            )
                        }

                        MoreGroup {
                            MoreRow(
                                title = stringResource(MR.strings.label_settings),
                                icon = Icons.Outlined.Settings,
                                onClick = onClickSettings,
                            )
                            MoreDivider()
                            MoreRow(
                                title = stringResource(AYMR.strings.label_player_settings),
                                icon = Icons.Outlined.VideoSettings,
                                onClick = onClickPlayerSettings,
                            )
                            MoreDivider()
                            MoreRow(
                                title = stringResource(MR.strings.pref_category_about),
                                icon = Icons.Outlined.Info,
                                onClick = onClickAbout,
                            )
                            MoreDivider()
                            MoreRow(
                                title = stringResource(MR.strings.label_help),
                                icon = Icons.AutoMirrored.Outlined.HelpOutline,
                                onClick = { uriHandler.openUri(Constants.URL_HELP) },
                            )
                        }

                        // Room so the last entries can scroll above the floating navigation bar
                        Spacer(modifier = Modifier.height(96.dp))
                    }
                }
            }
        }
    }
}

/** A rounded panel that holds a few option rows, like a single frosted glass card. */
@Composable
private fun MoreGroup(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MoreGroupShape)
            .background(Color.White.copy(alpha = 0.06f))
            .border(width = 1.dp, color = Color.White.copy(alpha = 0.12f), shape = MoreGroupShape),
        content = content,
    )
}

@Composable
private fun MoreDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 70.dp),
        thickness = 1.dp,
        color = Color.White.copy(alpha = 0.08f),
    )
}

@Composable
private fun MoreRow(
    title: String,
    icon: ImageVector,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = onClick != null, onClick = { onClick?.invoke() })
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(MoreIconTileShape)
                .background(Color.White.copy(alpha = 0.07f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        if (trailing != null) {
            trailing()
        } else if (onClick != null) {
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.35f),
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

private val MoreGroupShape = RoundedCornerShape(22.dp)
private val MoreIconTileShape = RoundedCornerShape(12.dp)
