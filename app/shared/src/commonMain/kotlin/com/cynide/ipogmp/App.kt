package com.cynide.ipogmp

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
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
                        )

                        AppDestination.ALERTS -> AlertsScreen(
                            uiState = uiState,
                            onUpdateGlobalAlert = viewModel::updateGlobalAlert,
                            onUpdateDailySync = viewModel::updateDailySync,
                            onRemovePerIpoAlert = { ipoId -> viewModel.setPerIpoAlert(ipoId, null) },
                            onOpenIpo = { ipoId -> viewModel.selectIpo(ipoId) },
                            onRequestNotificationPermission = requestNotificationPermission,
                        )

                        AppDestination.SETTINGS -> SettingsScreen(
                            uiState = uiState,
                            onThemeModeChange = viewModel::updateThemeMode,
                            onThemePaletteChange = viewModel::updateThemePalette,
                            onFontScaleChange = viewModel::updateFontScale,
                            onOpenDataSource = {
                                PlatformServices.openExternalUrl("https://www.investorgain.com/report/ipo-gmp-live/331/")
                            },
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
        }
    }
}
