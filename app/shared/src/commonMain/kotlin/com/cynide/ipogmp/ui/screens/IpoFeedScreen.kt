package com.cynide.ipogmp.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import ipogmp.app.shared.generated.resources.Res
import ipogmp.app.shared.generated.resources.ic_app_logo
import ipogmp.app.shared.generated.resources.ic_app_logo_dark
import org.jetbrains.compose.resources.painterResource
import com.cynide.ipogmp.domain.IpoDateUtils
import com.cynide.ipogmp.model.ClosedStatusFilter
import com.cynide.ipogmp.model.IpoCategory
import com.cynide.ipogmp.model.IpoItem
import com.cynide.ipogmp.model.IpoSortOption
import com.cynide.ipogmp.model.IpoTab
import com.cynide.ipogmp.ui.IpoUiState
import com.cynide.ipogmp.ui.components.FilterBottomSheet
import com.cynide.ipogmp.ui.components.IpoCard
import com.cynide.ipogmp.ui.components.IpoDetailPane
import com.cynide.ipogmp.ui.components.PerIpoAlertDialog
import com.cynide.ipogmp.ui.components.UpdateTopBarAction

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IpoFeedScreen(
    uiState: IpoUiState,
    isExpandedWidth: Boolean,
    onSelectTab: (IpoTab) -> Unit,
    onSelectSort: (IpoSortOption) -> Unit,
    onToggleSortDirection: () -> Unit,
    onToggleCategory: (IpoCategory) -> Unit,
    onToggleClosedStatus: (ClosedStatusFilter) -> Unit,
    onToggleClosingToday: (Boolean) -> Unit,
    onToggleAboveThreshold: (Boolean) -> Unit,
    onOnlyPositiveGmpChange: (Boolean) -> Unit,
    onMinGmpChange: (Double?) -> Unit,
    onMinFireRatingChange: (Int) -> Unit,
    onOnlyWithAlertChange: (Boolean) -> Unit,
    onClearFilters: () -> Unit,
    onSelectIpo: (Int?) -> Unit,
    onRequestTrend: (Int) -> Unit,
    onSetPerIpoAlert: (Int, Double?) -> Unit,
    onRefresh: () -> Unit,
    onInstallUpdate: () -> Unit = {},
    onTapUpdateStatus: () -> Unit = {},
) {
    var showFilterSheet by rememberSaveable { mutableStateOf(false) }
    var alertDialogIpoId by rememberSaveable { mutableStateOf<Int?>(null) }

    val selectedIpo = uiState.selectedIpo
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = {
                    val isDarkSurface = MaterialTheme.colorScheme.surface.luminance() < 0.5f
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Image(
                                    painter = painterResource(
                                        if (isDarkSurface) Res.drawable.ic_app_logo_dark else Res.drawable.ic_app_logo,
                                    ),
                                    contentDescription = "IPO GMP Live",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(32.dp),
                                )
                                Text(
                                    text = "IPO GMP Live",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        },
                        actions = {
                            UpdateTopBarAction(
                                state = uiState.updateDownloadState,
                                onInstall = onInstallUpdate,
                                onTapStatus = onTapUpdateStatus,
                            )
                            IconButton(onClick = { showFilterSheet = true }) {
                                if (uiState.filter.activeFilterCount > 0) {
                                    BadgedBox(
                                        badge = { Badge { Text("${uiState.filter.activeFilterCount}") } },
                                    ) {
                                        Icon(Icons.Filled.Tune, contentDescription = "Sort and Filter IPOs")
                                    }
                                } else {
                                    Icon(Icons.Filled.Tune, contentDescription = "Sort and Filter IPOs")
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            scrolledContainerColor = MaterialTheme.colorScheme.background,
                        ),
                        scrollBehavior = scrollBehavior,
                    )
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    Column(
                        modifier = Modifier
                            .weight(if (isExpandedWidth) 1.15f else 1f)
                            .fillMaxHeight(),
                    ) {
                        val tabs = IpoTab.entries
                        val pagerScope = rememberCoroutineScope()
                        val pagerState = rememberPagerState(
                            initialPage = tabs.indexOf(uiState.selectedTab).coerceAtLeast(0),
                            pageCount = { tabs.size },
                        )

                        LaunchedEffect(pagerState.settledPage) {
                            val settledTab = tabs[pagerState.settledPage]
                            if (settledTab != uiState.selectedTab) {
                                onSelectTab(settledTab)
                            }
                        }

                        LaunchedEffect(uiState.selectedTab) {
                            val targetPage = tabs.indexOf(uiState.selectedTab).coerceAtLeast(0)
                            if (pagerState.currentPage != targetPage && !pagerState.isScrollInProgress) {
                                pagerState.animateScrollToPage(targetPage)
                            }
                        }

                        PrimaryTabRow(
                            selectedTabIndex = pagerState.currentPage,
                            containerColor = MaterialTheme.colorScheme.background,
                        ) {
                            tabs.forEachIndexed { index, tab ->
                                val count = uiState.tabCounts[tab] ?: 0
                                val isTabSelected = pagerState.currentPage == index
                                Tab(
                                    selected = isTabSelected,
                                    onClick = {
                                        onSelectTab(tab)
                                        pagerScope.launch {
                                            pagerState.animateScrollToPage(index)
                                        }
                                    },
                                    text = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Text(tab.title, maxLines = 1)
                                            if (count > 0) {
                                                Surface(
                                                    color = if (isTabSelected) {
                                                        MaterialTheme.colorScheme.primaryContainer
                                                    } else {
                                                        MaterialTheme.colorScheme.surfaceContainerHigh
                                                    },
                                                    shape = MaterialTheme.shapes.small,
                                                ) {
                                                    Text(
                                                        text = "$count",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                                    )
                                                }
                                            }
                                        }
                                    },
                                )
                            }
                        }

                        MinimalCategoryStrip(
                            uiState = uiState,
                            onToggleCategory = onToggleCategory,
                            onToggleClosingToday = onToggleClosingToday,
                            onClearFilters = onClearFilters,
                        )

                        AnimatedVisibility(
                            visible = uiState.errorMessage != null && uiState.allItems.isNotEmpty(),
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut(),
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.errorContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                shape = MaterialTheme.shapes.small,
                            ) {
                                Text(
                                    text = "Showing cached data · ${uiState.errorMessage.orEmpty()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                )
                            }
                        }

                        HorizontalPager(
                            state = pagerState,
                            beyondViewportPageCount = 1,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                        ) { page ->
                            val pageTab = tabs[page]
                            val pageItems = uiState.visibleItemsByTab[pageTab]
                                ?: if (pageTab == uiState.selectedTab) uiState.visibleItems else emptyList()
                            IpoListContent(
                                items = pageItems,
                                uiState = uiState,
                                onSelectIpo = onSelectIpo,
                                onRequestTrend = onRequestTrend,
                                onAlertClick = { alertDialogIpoId = it.id },
                                onRefresh = onRefresh,
                                onClearFilters = onClearFilters,
                            )
                        }
                    }

                    if (isExpandedWidth) {
                        VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        AnimatedContent(
                            targetState = selectedIpo,
                            transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(150)) },
                            modifier = Modifier
                                .weight(0.85f)
                                .fillMaxHeight(),
                            label = "expandedDetailCrossfade",
                        ) { detailItem ->
                            IpoDetailPane(
                                item = detailItem,
                                isClosingToday = detailItem?.let {
                                    IpoDateUtils.isClosingToday(it, uiState.todayIstIso)
                                } == true,
                                showBackButton = false,
                                customAlertThreshold = detailItem?.let { uiState.alertConfig.perIpoThresholds[it.id] },
                                globalAlertThreshold = uiState.alertConfig.globalThresholdPercent,
                                globalAlertEnabled = uiState.alertConfig.globalEnabled,
                                gmpTrend = uiState.selectedIpoTrend,
                                isTrendLoading = uiState.isTrendLoading,
                                logoBitmap = uiState.selectedIpoLogoBitmap,
                                onBack = { onSelectIpo(null) },
                                onEditAlert = { alertDialogIpoId = it.id },
                            )
                        }
                    }
                }
            }

    if (showFilterSheet) {
        FilterBottomSheet(
            tab = uiState.selectedTab,
            filter = uiState.filter,
            sortOption = uiState.sortOption,
            sortAscending = uiState.sortAscending,
            matchingCount = uiState.visibleItems.size,
            globalThresholdPercent = uiState.alertConfig.globalThresholdPercent,
            onSelectSort = onSelectSort,
            onToggleSortDirection = onToggleSortDirection,
            onToggleClosedStatus = onToggleClosedStatus,
            onToggleAboveThreshold = onToggleAboveThreshold,
            onOnlyPositiveGmpChange = onOnlyPositiveGmpChange,
            onMinGmpChange = onMinGmpChange,
            onMinFireRatingChange = onMinFireRatingChange,
            onOnlyWithAlertChange = onOnlyWithAlertChange,
            onClearAll = onClearFilters,
            onDismiss = { showFilterSheet = false },
        )
    }

    val dialogIpo = alertDialogIpoId?.let { id -> uiState.allItems.firstOrNull { it.id == id } }
    if (dialogIpo != null) {
        PerIpoAlertDialog(
            item = dialogIpo,
            currentThreshold = uiState.alertConfig.perIpoThresholds[dialogIpo.id],
            defaultThreshold = uiState.alertConfig.globalThresholdPercent,
            onSave = { threshold ->
                onSetPerIpoAlert(dialogIpo.id, threshold)
                alertDialogIpoId = null
            },
            onDismiss = { alertDialogIpoId = null },
        )
    }
}

@Composable
private fun MinimalCategoryStrip(
    uiState: IpoUiState,
    onToggleCategory: (IpoCategory) -> Unit,
    onToggleClosingToday: (Boolean) -> Unit,
    onClearFilters: () -> Unit,
) {
    val chipScrollState = rememberScrollState()
    val filter = uiState.filter

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(chipScrollState)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (uiState.selectedTab == IpoTab.CURRENT && uiState.closingTodayCount > 0) {
            FilterChip(
                selected = filter.onlyClosingToday,
                onClick = { onToggleClosingToday(!filter.onlyClosingToday) },
                label = { Text("Closing Today (${uiState.closingTodayCount})") },
                leadingIcon = {
                    Icon(
                        imageVector = if (filter.onlyClosingToday) Icons.Filled.Check else Icons.Filled.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                },
            )
        }

        IpoCategory.entries.forEach { category ->
            val selected = category in filter.selectedCategories
            val count = uiState.categoryCounts[category] ?: 0
            FilterChip(
                selected = selected,
                onClick = { onToggleCategory(category) },
                label = { Text("${category.label} ($count)") },
                leadingIcon = if (selected) {
                    { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                } else null,
            )
        }

        if (filter.activeFilterCount > 0) {
            AssistChip(
                onClick = onClearFilters,
                label = { Text("Reset") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Clear all filters",
                        modifier = Modifier.size(16.dp),
                    )
                },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun IpoListContent(
    items: List<IpoItem>,
    uiState: IpoUiState,
    onSelectIpo: (Int?) -> Unit,
    onRequestTrend: (Int) -> Unit,
    onAlertClick: (IpoItem) -> Unit,
    onRefresh: () -> Unit,
    onClearFilters: () -> Unit,
) {
    val gridState = rememberLazyGridState()
    var stayAtTop by rememberSaveable { mutableStateOf(true) }

    // Track user-initiated scrolls only; key-anchoring shifts on data update don't set isScrollInProgress
    LaunchedEffect(gridState) {
        var wasScrolling = false
        snapshotFlow {
            Triple(
                gridState.isScrollInProgress,
                gridState.firstVisibleItemIndex,
                gridState.firstVisibleItemScrollOffset,
            )
        }.collect { (scrolling, index, offset) ->
            if (scrolling || wasScrolling) {
                stayAtTop = index == 0 && offset == 0
            }
            wasScrolling = scrolling
        }
    }

    LaunchedEffect(gridState) {
        snapshotFlow {
            gridState.layoutInfo.visibleItemsInfo.mapNotNull { it.key as? Int }
        }.distinctUntilChanged().collect { visibleIds ->
            visibleIds.forEach(onRequestTrend)
        }
    }

    val firstItemId = items.firstOrNull()?.id
    LaunchedEffect(firstItemId) {
        if (firstItemId != null && stayAtTop) {
            gridState.scrollToItem(0)
        }
    }

    PullToRefreshBox(
        isRefreshing = uiState.isRefreshing,
        onRefresh = onRefresh,
        modifier = Modifier.fillMaxSize(),
    ) {
        when {
            uiState.isLoading && uiState.allItems.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "Fetching live IPO GMP...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            uiState.errorMessage != null && uiState.allItems.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp),
                    ) {
                        Text("Could not load IPO GMP data", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = uiState.errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(14.dp))
                        OutlinedButton(onClick = onRefresh) {
                            Text("Try Again")
                        }
                    }
                }
            }

            items.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp),
                    ) {
                        Text("No matching IPOs", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Try switching tabs or resetting your active filters.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (uiState.filter.activeFilterCount > 0) {
                            Spacer(Modifier.height(12.dp))
                            OutlinedButton(onClick = onClearFilters) {
                                Text("Clear Filters")
                            }
                        }
                    }
                }
            }

            else -> {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 310.dp),
                    state = gridState,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize(),
                ) {
                    items(
                        items = items,
                        key = { it.id },
                        contentType = { "ipo_card" },
                    ) { item ->
                        IpoCard(
                            item = item,
                            isSelected = uiState.selectedIpoId == item.id,
                            isClosingToday = IpoDateUtils.isClosingToday(item, uiState.todayIstIso),
                            customAlertThreshold = uiState.alertConfig.perIpoThresholds[item.id],
                            trendPoints = uiState.trendByIpoId[item.id].orEmpty(),
                            logoBitmap = uiState.logoBitmapByIpoId[item.id],
                            onClick = { onSelectIpo(item.id) },
                            onAlertClick = { onAlertClick(item) },
                            modifier = Modifier.animateItem(),
                        )
                    }
                }
            }
        }
    }
}
