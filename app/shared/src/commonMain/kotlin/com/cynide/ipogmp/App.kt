package com.cynide.ipogmp

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.cynide.ipogmp.data.AppUpdateInfo
import com.cynide.ipogmp.ui.UpdateDownloadState
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.window.core.layout.WindowSizeClass
import com.cynide.ipogmp.model.IpoItem
import com.cynide.ipogmp.platform.PlatformBackHandler
import com.cynide.ipogmp.platform.PlatformServices
import com.cynide.ipogmp.platform.rememberNotificationPermissionLauncher
import com.cynide.ipogmp.ui.IpoViewModel
import com.cynide.ipogmp.ui.screens.AlertsScreen
import com.cynide.ipogmp.ui.screens.IpoDetailScreen
import com.cynide.ipogmp.ui.screens.IpoFeedScreen
import com.cynide.ipogmp.ui.screens.SettingsScreen
import com.cynide.ipogmp.ui.theme.IpoGmpTheme

private enum class AppDestination(
    val label: String,
    val icon: ImageVector,
) {
    GMP("IPO GMP", Icons.AutoMirrored.Filled.TrendingUp),
    ALERTS("Alerts", Icons.Filled.Notifications),
    SETTINGS("Themes", Icons.Filled.Palette),
}

@Composable
@Preview
fun App(
    viewModel: IpoViewModel = viewModel { IpoViewModel() },
) {
    val uiState by viewModel.uiState.collectAsState()
    var currentDestination by rememberSaveable { mutableStateOf(AppDestination.GMP) }
    val requestNotificationPermission = rememberNotificationPermissionLauncher { granted ->
        viewModel.updateNotificationPermission(granted)
    }

    // Clear unread badge once user visits Alerts; reappears automatically when new alerts trigger later
    LaunchedEffect(currentDestination, uiState.unreadAlertsCount) {
        if (currentDestination == AppDestination.ALERTS && uiState.unreadAlertsCount > 0) {
            viewModel.markAlertsSeen()
        }
    }

    val adaptiveInfo = currentWindowAdaptiveInfo()
    val isExpandedWidth = adaptiveInfo.windowSizeClass.isWidthAtLeastBreakpoint(
        WindowSizeClass.WIDTH_DP_EXPANDED_LOWER_BOUND,
    )
    val fullScreenDetailIpo = if (!isExpandedWidth) uiState.selectedIpo else null
    var lastDetailIpo by remember { mutableStateOf<IpoItem?>(null) }
    if (fullScreenDetailIpo != null) {
        lastDetailIpo = fullScreenDetailIpo
    }

    var showUpdateStatusPill by remember { mutableStateOf(false) }
    var statusPillTrigger by remember { mutableIntStateOf(0) }
    val openUpdateStatusPill: () -> Unit = {
        showUpdateStatusPill = true
        statusPillTrigger++
    }

    LaunchedEffect(uiState.updateDownloadState) {
        when (uiState.updateDownloadState) {
            is UpdateDownloadState.Failed -> {
                showUpdateStatusPill = true
                statusPillTrigger++
            }
            UpdateDownloadState.Idle -> showUpdateStatusPill = false
            else -> Unit
        }
    }

    LaunchedEffect(statusPillTrigger, showUpdateStatusPill) {
        if (!showUpdateStatusPill) return@LaunchedEffect
        val timeoutMs = if (uiState.updateDownloadState is UpdateDownloadState.Failed) 5000L else 3000L
        delay(timeoutMs)
        showUpdateStatusPill = false
    }

    PlatformBackHandler(
        enabled = fullScreenDetailIpo != null || currentDestination != AppDestination.GMP,
    ) {
        when {
            fullScreenDetailIpo != null -> viewModel.selectIpo(null)
            currentDestination != AppDestination.GMP -> currentDestination = AppDestination.GMP
        }
    }

    IpoGmpTheme(themeConfig = uiState.themeConfig) {
        Box(modifier = Modifier.fillMaxSize()) {
            NavigationSuiteScaffold(
                navigationSuiteItems = {
                    AppDestination.entries.forEach { destination ->
                        item(
                            selected = currentDestination == destination,
                            onClick = {
                                currentDestination = destination
                                if (destination == AppDestination.ALERTS) {
                                    viewModel.markAlertsSeen()
                                }
                            },
                            icon = {
                                if (destination == AppDestination.ALERTS && uiState.unreadAlertsCount > 0) {
                                    BadgedBox(
                                        badge = { Badge { Text("${uiState.unreadAlertsCount}") } },
                                    ) {
                                        Icon(destination.icon, contentDescription = destination.label)
                                    }
                                } else {
                                    Icon(destination.icon, contentDescription = destination.label)
                                }
                            },
                            label = { Text(destination.label) },
                        )
                    }
                },
            ) {
                AnimatedContent(
                    targetState = currentDestination,
                    transitionSpec = {
                        (fadeIn(tween(220)) + scaleIn(initialScale = 0.985f, animationSpec = tween(220)))
                            .togetherWith(fadeOut(tween(160)))
                    },
                    label = "destinationTransition",
                ) { destination ->
                    when (destination) {
                        AppDestination.GMP -> IpoFeedScreen(
                            uiState = uiState,
                            isExpandedWidth = isExpandedWidth,
                            onSelectTab = viewModel::selectTab,
                            onSelectSort = viewModel::selectSort,
                            onToggleSortDirection = viewModel::toggleSortDirection,
                            onToggleCategory = viewModel::toggleCategory,
                            onToggleClosedStatus = viewModel::toggleClosedStatus,
                            onToggleClosingToday = viewModel::toggleClosingToday,
                            onToggleAboveThreshold = viewModel::toggleAboveThreshold,
                            onOnlyPositiveGmpChange = viewModel::updateOnlyPositiveGmp,
                            onMinGmpChange = viewModel::updateMinGmpPercent,
                            onMinFireRatingChange = viewModel::updateMinFireRating,
                            onOnlyWithAlertChange = viewModel::updateOnlyWithAlert,
                            onClearFilters = viewModel::clearFilters,
                            onSelectIpo = viewModel::selectIpo,
                            onRequestTrend = viewModel::ensureTrendLoaded,
                            onSetPerIpoAlert = viewModel::setPerIpoAlert,
                            onRefresh = { viewModel.refresh(triggerNotifications = true) },
                            onInstallUpdate = viewModel::installReadyUpdate,
                            onTapUpdateStatus = openUpdateStatusPill,
                        )

                        AppDestination.ALERTS -> AlertsScreen(
                            uiState = uiState,
                            onUpdateGlobalAlert = viewModel::updateGlobalAlert,
                            onUpdateDailySync = viewModel::updateDailySync,
                            onUpdateNotifyOnce = viewModel::updateNotifyOnce,
                            onRemovePerIpoAlert = { ipoId -> viewModel.setPerIpoAlert(ipoId, null) },
                            onOpenIpo = { ipoId -> viewModel.selectIpo(ipoId) },
                            onRequestNotificationPermission = requestNotificationPermission,
                            onInstallUpdate = viewModel::installReadyUpdate,
                            onTapUpdateStatus = openUpdateStatusPill,
                        )

                        AppDestination.SETTINGS -> SettingsScreen(
                            uiState = uiState,
                            onThemeModeChange = viewModel::updateThemeMode,
                            onThemePaletteChange = viewModel::updateThemePalette,
                            onFontScaleChange = viewModel::updateFontScale,
                            onOpenDataSource = {
                                PlatformServices.openExternalUrl("https://www.investorgain.com/report/ipo-gmp-live/331/")
                            },
                            onInstallUpdate = viewModel::installReadyUpdate,
                            onTapUpdateStatus = openUpdateStatusPill,
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = fullScreenDetailIpo != null,
                enter = fadeIn(tween(200)),
                exit = fadeOut(tween(150)),
                modifier = Modifier.fillMaxSize(),
            ) {
                lastDetailIpo?.let { detailIpo ->
                    IpoDetailScreen(
                        item = detailIpo,
                        uiState = uiState,
                        onBack = { viewModel.selectIpo(null) },
                        onSetPerIpoAlert = viewModel::setPerIpoAlert,
                    )
                }
            }

            uiState.availableUpdate?.let { update ->
                AppUpdatePrompt(
                    update = update,
                    isExpandedWidth = isExpandedWidth,
                    onUpdate = { viewModel.startUpdateDownload() },
                    onDismiss = viewModel::dismissUpdate,
                )
            }

            UpdateStatusPill(
                visible = showUpdateStatusPill && uiState.updateDownloadState !is UpdateDownloadState.Idle,
                state = uiState.updateDownloadState,
                onInstall = {
                    showUpdateStatusPill = false
                    viewModel.installReadyUpdate()
                },
                onRetry = {
                    showUpdateStatusPill = false
                    viewModel.retryUpdateDownload()
                },
                modifier = Modifier
                    .align(if (isExpandedWidth) Alignment.BottomEnd else Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(
                        start = 16.dp,
                        end = if (isExpandedWidth) 24.dp else 16.dp,
                        bottom = if (isExpandedWidth) 24.dp else 92.dp,
                    ),
            )
        }
    }
}

@Composable
private fun UpdateStatusPill(
    visible: Boolean,
    state: UpdateDownloadState,
    onInstall: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var lastActive by remember { mutableStateOf<UpdateDownloadState?>(null) }
    if (state !is UpdateDownloadState.Idle) {
        lastActive = state
    }

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(tween(220)) { it / 2 } + fadeIn(tween(180)),
        exit = slideOutVertically(tween(180)) { it / 2 } + fadeOut(tween(150)),
        modifier = modifier,
    ) {
        val active = lastActive ?: return@AnimatedVisibility
        val isError = active is UpdateDownloadState.Failed
        val containerColor = if (isError) {
            MaterialTheme.colorScheme.errorContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHighest
        }
        val contentColor = if (isError) {
            MaterialTheme.colorScheme.onErrorContainer
        } else {
            MaterialTheme.colorScheme.onSurface
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = containerColor,
            contentColor = contentColor,
            tonalElevation = 4.dp,
            shadowElevation = 4.dp,
            border = BorderStroke(
                1.dp,
                if (isError) {
                    MaterialTheme.colorScheme.error.copy(alpha = 0.35f)
                } else {
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                },
            ),
            modifier = Modifier.widthIn(max = 320.dp),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = when (active) {
                        is UpdateDownloadState.Downloading -> Icons.Filled.Download
                        is UpdateDownloadState.ReadyToInstall -> Icons.Filled.CheckCircle
                        is UpdateDownloadState.Failed -> Icons.Filled.ErrorOutline
                        UpdateDownloadState.Idle -> Icons.Filled.Download
                    },
                    contentDescription = null,
                    tint = when (active) {
                        is UpdateDownloadState.Failed -> MaterialTheme.colorScheme.error
                        is UpdateDownloadState.ReadyToInstall -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.primary
                    },
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = when (active) {
                        is UpdateDownloadState.Downloading -> active.progress?.let {
                            "Downloading v${active.version} · ${(it * 100f).roundToInt()}%"
                        } ?: "Starting v${active.version}..."
                        is UpdateDownloadState.ReadyToInstall -> "v${active.version} ready"
                        is UpdateDownloadState.Failed -> active.message
                        UpdateDownloadState.Idle -> ""
                    },
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                when (active) {
                    is UpdateDownloadState.ReadyToInstall -> {
                        Surface(
                            onClick = onInstall,
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                        ) {
                            Text(
                                text = "Install",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }

                    is UpdateDownloadState.Failed -> {
                        Surface(
                            onClick = onRetry,
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError,
                        ) {
                            Text(
                                text = "Retry",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }

                    else -> Unit
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppUpdatePrompt(
    update: AppUpdateInfo,
    isExpandedWidth: Boolean,
    onUpdate: () -> Unit,
    onDismiss: () -> Unit,
) {
    if (isExpandedWidth) {
        Dialog(
            onDismissRequest = onDismiss,
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 6.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                modifier = Modifier
                    .padding(24.dp)
                    .widthIn(min = 340.dp, max = 460.dp),
            ) {
                AppUpdatePromptContent(
                    update = update,
                    onUpdate = onUpdate,
                    onDismiss = onDismiss,
                    modifier = Modifier.padding(24.dp),
                )
            }
        }
    } else {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = onDismiss,
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            AppUpdatePromptContent(
                update = update,
                onUpdate = onUpdate,
                onDismiss = onDismiss,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 24.dp),
            )
        }
    }
}

@Composable
private fun AppUpdatePromptContent(
    update: AppUpdateInfo,
    onUpdate: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(52.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.SystemUpdate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Update available",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = "v${update.currentVersion}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(13.dp),
                        )
                        Text(
                            text = "v${update.latestVersion}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }
            }
        }

        val notes = update.releaseNotes
        if (notes != null) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .heightIn(max = 220.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = "What's new",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = notes,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            Text(
                text = "A newer build of IPO GMP Live is ready with the latest fixes and improvements.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilledTonalButton(
                onClick = onDismiss,
                shape = CircleShape,
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                modifier = Modifier.weight(1f),
            ) {
                Text("Later", fontWeight = FontWeight.SemiBold)
            }
            Button(
                onClick = onUpdate,
                shape = CircleShape,
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                modifier = Modifier.weight(1.4f),
            ) {
                Icon(
                    imageVector = Icons.Filled.Download,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text("Update now", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
