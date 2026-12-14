package com.cynide.ipogmp.ui

import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cynide.ipogmp.data.AppUpdateChecker
import com.cynide.ipogmp.data.AppUpdateInfo
import com.cynide.ipogmp.data.IpoRepository
import com.cynide.ipogmp.domain.AlertEvaluator
import com.cynide.ipogmp.domain.IpoDateUtils
import com.cynide.ipogmp.domain.IpoQueryEngine
import com.cynide.ipogmp.model.AlertConfig
import com.cynide.ipogmp.model.ClosedStatusFilter
import com.cynide.ipogmp.model.GmpTrendPoint
import com.cynide.ipogmp.model.IpoCategory
import com.cynide.ipogmp.model.IpoFilterState
import com.cynide.ipogmp.model.IpoItem
import com.cynide.ipogmp.model.IpoSortOption
import com.cynide.ipogmp.model.IpoTab
import com.cynide.ipogmp.model.FontScaleOption
import com.cynide.ipogmp.model.ThemeConfig
import com.cynide.ipogmp.model.ThemeMode
import com.cynide.ipogmp.model.ThemePalette
import com.cynide.ipogmp.model.TriggeredAlert
import com.cynide.ipogmp.platform.PlatformServices
import com.cynide.ipogmp.platform.decodeImageBitmap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import kotlinx.datetime.TimeZone
import kotlinx.datetime.number
import kotlinx.datetime.toLocalDateTime
import kotlin.time.ExperimentalTime
import kotlin.time.Instant

sealed interface UpdateDownloadState {
    data object Idle : UpdateDownloadState
    data class Downloading(val version: String, val progress: Float?) : UpdateDownloadState
    data class ReadyToInstall(val version: String, val filePath: String) : UpdateDownloadState
    data class Failed(val update: AppUpdateInfo, val message: String) : UpdateDownloadState
}

data class IpoUiState(
    val allItems: List<IpoItem> = emptyList(),
    val visibleItems: List<IpoItem> = emptyList(),
    val visibleItemsByTab: Map<IpoTab, List<IpoItem>> = emptyMap(),
    val tabCounts: Map<IpoTab, Int> = emptyMap(),
    val categoryCounts: Map<IpoCategory, Int> = emptyMap(),
    val closingTodayCount: Int = 0,
    val todayIstIso: String = IpoDateUtils.todayIstIsoDate(),
    val selectedTab: IpoTab = IpoTab.CURRENT,
    val sortOption: IpoSortOption = IpoSortOption.GMP_PERCENT,
    val sortAscending: Boolean = false,
    val filter: IpoFilterState = IpoFilterState(),
    val selectedIpoId: Int? = null,
    val trendByIpoId: Map<Int, List<GmpTrendPoint>> = emptyMap(),
    val logoBitmapByIpoId: Map<Int, ImageBitmap?> = emptyMap(),
    val isTrendLoading: Boolean = false,
    val alertConfig: AlertConfig = AlertConfig(),
    val themeConfig: ThemeConfig = ThemeConfig(),
    val matchingAlerts: List<TriggeredAlert> = emptyList(),
    val unreadAlertsCount: Int = 0,
    val unreadAlertKeys: Set<String> = emptySet(),
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val errorMessage: String? = null,
    val lastSyncLabel: String? = null,
    val hasNotificationPermission: Boolean = true,
    val availableUpdate: AppUpdateInfo? = null,
    val updateDownloadState: UpdateDownloadState = UpdateDownloadState.Idle,
) {
    val selectedIpo: IpoItem?
        get() = allItems.firstOrNull { it.id == selectedIpoId }

    val selectedIpoTrend: List<GmpTrendPoint>
        get() = selectedIpoId?.let { trendByIpoId[it] }.orEmpty()

    val selectedIpoLogoBitmap: ImageBitmap?
        get() = selectedIpoId?.let { logoBitmapByIpoId[it] }
}

class IpoViewModel(
    private val repository: IpoRepository = IpoRepository(),
    private val updateChecker: AppUpdateChecker = AppUpdateChecker(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(loadInitialState())
    val uiState: StateFlow<IpoUiState> = _uiState.asStateFlow()
    private var trendFetchJob: Job? = null
    private var updateDownloadJob: Job? = null
    private var detailFlushJob: Job? = null
    private val pendingTrends = mutableMapOf<Int, List<GmpTrendPoint>>()
    private val pendingLogos = mutableMapOf<Int, ImageBitmap?>()
    private val trendSemaphore = Semaphore(4)
    private val inFlightTrends = mutableSetOf<Int>()
    private val freshTrendIds = mutableSetOf<Int>()
    private val logoSemaphore = Semaphore(4)
    private val inFlightLogos = mutableSetOf<Int>()
    private val freshLogoIds = mutableSetOf<Int>()

    init {
        freshTrendIds.addAll(_uiState.value.trendByIpoId.keys)
        PlatformServices.scheduleDailySync(_uiState.value.alertConfig.dailySyncEnabled)
        refresh(isInitial = true)
        checkForUpdates()
    }

    fun checkForUpdates() {
        viewModelScope.launch {
            val update = runCatching {
                updateChecker.checkForUpdate(PlatformServices.appVersionName())
            }.getOrNull()
            if (update != null) {
                _uiState.update { it.copy(availableUpdate = update) }
            }
        }
    }

    fun dismissUpdate() {
        _uiState.update { it.copy(availableUpdate = null) }
    }

    fun startUpdateDownload(overrideUpdate: AppUpdateInfo? = null) {
        val update = overrideUpdate ?: _uiState.value.availableUpdate ?: return
        _uiState.update { it.copy(availableUpdate = null) }

        val isDirectApk = update.downloadUrl.substringBefore('?').endsWith(".apk", ignoreCase = true)
        if (!PlatformServices.supportsInAppApkUpdate() || !isDirectApk) {
            PlatformServices.openExternalUrl(update.downloadUrl)
            return
        }

        updateDownloadJob?.cancel()
        updateDownloadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(updateDownloadState = UpdateDownloadState.Downloading(update.latestVersion, null))
            }
            try {
                val apkPath = PlatformServices.downloadUpdateApk(
                    url = update.downloadUrl,
                    expectedSizeBytes = update.fileSizeBytes,
                ) { progress ->
                    _uiState.update { state ->
                        if (state.updateDownloadState is UpdateDownloadState.Downloading) {
                            state.copy(
                                updateDownloadState = UpdateDownloadState.Downloading(
                                    version = update.latestVersion,
                                    progress = progress,
                                ),
                            )
                        } else {
                            state
                        }
                    }
                }
                if (apkPath != null) {
                    _uiState.update {
                        it.copy(
                            updateDownloadState = UpdateDownloadState.ReadyToInstall(
                                version = update.latestVersion,
                                filePath = apkPath,
                            ),
                        )
                    }
                    PlatformServices.installDownloadedApk(apkPath)
                } else {
                    _uiState.update {
                        it.copy(
                            updateDownloadState = UpdateDownloadState.Failed(
                                update = update,
                                message = "Update download failed.",
                            ),
                        )
                    }
                }
            } catch (ce: CancellationException) {
                throw ce
            } catch (t: Throwable) {
                _uiState.update {
                    it.copy(
                        updateDownloadState = UpdateDownloadState.Failed(
                            update = update,
                            message = friendlyApiError(
                                error = t,
                                fallback = "Update download failed.",
                            ),
                        ),
                    )
                }
            }
        }
    }

    fun installReadyUpdate() {
        val ready = _uiState.value.updateDownloadState as? UpdateDownloadState.ReadyToInstall ?: return
        PlatformServices.installDownloadedApk(ready.filePath)
    }

    fun retryUpdateDownload() {
        val failed = _uiState.value.updateDownloadState as? UpdateDownloadState.Failed ?: return
        startUpdateDownload(failed.update)
    }

    fun cancelOrDismissUpdateStatus() {
        updateDownloadJob?.cancel()
        updateDownloadJob = null
        _uiState.update { it.copy(updateDownloadState = UpdateDownloadState.Idle) }
    }

    private fun loadInitialState(): IpoUiState {
        val cached = repository.loadCachedIpos()
        val cachedTrends = repository.loadCachedTrends()
        val theme = repository.loadThemeConfig()
        val alerts = repository.loadAlertConfig()
        val lastSync = repository.loadLastSyncEpochMs()?.let(::formatEpochMs)
        val initial = IpoUiState(
            allItems = cached,
            trendByIpoId = cachedTrends,
            todayIstIso = IpoDateUtils.todayIstIsoDate(),
            alertConfig = alerts,
            themeConfig = theme,
            lastSyncLabel = lastSync,
            isLoading = cached.isEmpty(),
            hasNotificationPermission = PlatformServices.hasNotificationPermission(),
        )
        return recomputeDerived(initial)
    }

    fun refresh(isInitial: Boolean = false, triggerNotifications: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    isLoading = isInitial && state.allItems.isEmpty(),
                    isRefreshing = !isInitial || state.allItems.isNotEmpty(),
                    errorMessage = null,
                )
            }
            runCatching {
                repository.syncLatest(
                    currentAlertConfig = _uiState.value.alertConfig,
                    dispatchNotifications = triggerNotifications,
                )
            }
                .onSuccess { snapshot ->
                    val updatedState = recomputeDerived(
                        _uiState.value.copy(
                            allItems = snapshot.items,
                            todayIstIso = IpoDateUtils.todayIstIsoDate(),
                            alertConfig = snapshot.alertConfig,
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = null,
                            lastSyncLabel = formatEpochMs(snapshot.syncedAtEpochMs),
                        )
                    )
                    _uiState.value = updatedState
                    // Only refetch per-card detail APIs on explicit pull-to-refresh.
                    if (!isInitial) {
                        repository.clearDetailCaches()
                        freshTrendIds.clear()
                        freshLogoIds.clear()
                        val idsToRefetch = buildSet {
                            updatedState.visibleItems.forEach { add(it.id) }
                            updatedState.selectedIpoId?.let { add(it) }
                        }
                        idsToRefetch.forEach { ensureTrendLoaded(it, forceRefresh = true) }
                    }
                }
                .onFailure { error ->
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            isRefreshing = false,
                            errorMessage = friendlyApiError(
                                error = error,
                                fallback = "Couldn't refresh IPO data right now. Please try again.",
                            ),
                        )
                    }
                }
        }
    }

    fun selectTab(tab: IpoTab) {
        _uiState.update { state ->
            recomputeDerived(state.copy(selectedTab = tab))
        }
    }

    fun selectSort(option: IpoSortOption) {
        _uiState.update { state ->
            val ascending = if (state.sortOption == option) {
                !state.sortAscending
            } else {
                when (option) {
                    IpoSortOption.GMP_PERCENT -> false
                    IpoSortOption.SUBSCRIPTION -> false
                    IpoSortOption.TRENDING -> false
                    IpoSortOption.DATE -> false
                    IpoSortOption.NAME -> true
                }
            }
            recomputeDerived(state.copy(sortOption = option, sortAscending = ascending))
        }
    }

    fun toggleSortDirection() {
        _uiState.update { state ->
            recomputeDerived(state.copy(sortAscending = !state.sortAscending))
        }
    }

    fun toggleCategory(category: IpoCategory) {
        _uiState.update { state ->
            val next = state.filter.selectedCategories.toMutableSet().apply {
                if (!add(category)) remove(category)
            }
            recomputeDerived(state.copy(filter = state.filter.copy(selectedCategories = next)))
        }
    }

    fun clearCategories() {
        _uiState.update { state ->
            recomputeDerived(state.copy(filter = state.filter.copy(selectedCategories = emptySet())))
        }
    }

    fun toggleClosedStatus(status: ClosedStatusFilter) {
        _uiState.update { state ->
            val next = state.filter.selectedClosedStatuses.toMutableSet().apply {
                if (!add(status)) remove(status)
            }
            recomputeDerived(state.copy(filter = state.filter.copy(selectedClosedStatuses = next)))
        }
    }

    fun toggleClosingToday(enabled: Boolean) {
        _uiState.update { state ->
            recomputeDerived(state.copy(filter = state.filter.copy(onlyClosingToday = enabled)))
        }
    }

    fun toggleAboveThreshold(enabled: Boolean) {
        _uiState.update { state ->
            recomputeDerived(state.copy(filter = state.filter.copy(onlyAboveThreshold = enabled)))
        }
    }

    fun updateOnlyPositiveGmp(enabled: Boolean) {
        _uiState.update { state ->
            recomputeDerived(state.copy(filter = state.filter.copy(onlyPositiveGmp = enabled)))
        }
    }

    fun updateMinGmpPercent(minPercent: Double?) {
        _uiState.update { state ->
            recomputeDerived(state.copy(filter = state.filter.copy(minGmpPercent = minPercent)))
        }
    }

    fun updateMinFireRating(rating: Int) {
        _uiState.update { state ->
            recomputeDerived(state.copy(filter = state.filter.copy(minFireRating = rating)))
        }
    }

    fun updateOnlyWithAlert(enabled: Boolean) {
        _uiState.update { state ->
            recomputeDerived(state.copy(filter = state.filter.copy(onlyWithAlert = enabled)))
        }
    }

    fun clearFilters() {
        _uiState.update { state ->
            recomputeDerived(state.copy(filter = IpoFilterState()))
        }
    }

    private fun scheduleDetailBatchFlush() {
        if (detailFlushJob?.isActive == true) return
        detailFlushJob = viewModelScope.launch {
            delay(120)
            val trendsToApply = pendingTrends.toMap()
            val logosToApply = pendingLogos.toMap()
            pendingTrends.clear()
            pendingLogos.clear()
            if (trendsToApply.isEmpty() && logosToApply.isEmpty()) return@launch
            _uiState.update { state ->
                state.copy(
                    trendByIpoId = if (trendsToApply.isEmpty()) state.trendByIpoId else state.trendByIpoId + trendsToApply,
                    logoBitmapByIpoId = if (logosToApply.isEmpty()) state.logoBitmapByIpoId else state.logoBitmapByIpoId + logosToApply,
                )
            }
        }
    }

    fun ensureTrendLoaded(ipoId: Int, forceRefresh: Boolean = false) {
        if ((forceRefresh || !freshTrendIds.contains(ipoId)) && inFlightTrends.add(ipoId)) {
            viewModelScope.launch {
                try {
                    val result = trendSemaphore.withPermit {
                        runCatching { repository.getGmpTrend(ipoId, forceRefresh) }
                    }
                    result.onSuccess { points ->
                        freshTrendIds.add(ipoId)
                        pendingTrends[ipoId] = points
                        scheduleDetailBatchFlush()
                    }
                } finally {
                    inFlightTrends.remove(ipoId)
                }
            }
        }
        if ((forceRefresh || !freshLogoIds.contains(ipoId)) && inFlightLogos.add(ipoId)) {
            viewModelScope.launch {
                try {
                    val bitmap = logoSemaphore.withPermit {
                        val bytes = repository.getIpoLogoBytes(ipoId, forceRefresh)
                        withContext(Dispatchers.Default) { bytes?.let(::decodeImageBitmap) }
                    }
                    freshLogoIds.add(ipoId)
                    pendingLogos[ipoId] = bitmap
                    scheduleDetailBatchFlush()
                } finally {
                    inFlightLogos.remove(ipoId)
                }
            }
        }
    }

    fun selectIpo(ipoId: Int?) {
        trendFetchJob?.cancel()
        if (ipoId == null) {
            _uiState.update { it.copy(selectedIpoId = null, isTrendLoading = false) }
            return
        }
        val hasFreshTrend = freshTrendIds.contains(ipoId)
        val hasFreshLogo = freshLogoIds.contains(ipoId)
        _uiState.update { it.copy(selectedIpoId = ipoId, isTrendLoading = !hasFreshTrend) }

        if (!hasFreshLogo) {
            viewModelScope.launch {
                val bytes = repository.getIpoLogoBytes(ipoId)
                val bitmap = withContext(Dispatchers.Default) { bytes?.let(::decodeImageBitmap) }
                freshLogoIds.add(ipoId)
                _uiState.update { state ->
                    state.copy(logoBitmapByIpoId = state.logoBitmapByIpoId + (ipoId to bitmap))
                }
            }
        }

        if (hasFreshTrend) return

        trendFetchJob = viewModelScope.launch {
            val points = runCatching { repository.getGmpTrend(ipoId) }.getOrDefault(emptyList())
            freshTrendIds.add(ipoId)
            _uiState.update { state ->
                val updatedMap = state.trendByIpoId + (ipoId to points)
                if (state.selectedIpoId == ipoId) {
                    state.copy(trendByIpoId = updatedMap, isTrendLoading = false)
                } else {
                    state.copy(trendByIpoId = updatedMap)
                }
            }
        }
    }

    fun markAlertsSeen() {
        val current = _uiState.value
        if (current.unreadAlertsCount == 0) return
        val seenKeys = current.matchingAlerts.mapTo(mutableSetOf()) { it.alertKey }
        val updatedConfig = current.alertConfig.copy(
            seenAlertKeys = current.alertConfig.seenAlertKeys + seenKeys,
        )
        persistAlertConfig(updatedConfig)
    }

    fun updateGlobalAlert(enabled: Boolean, thresholdPercent: Double) {
        val current = _uiState.value.alertConfig
        val clamped = thresholdPercent.coerceIn(0.0, 200.0)
        val updated = current.copy(
            globalEnabled = enabled,
            globalThresholdPercent = clamped,
            notifiedThresholds = emptyMap(),
            acknowledgedIpoIds = if (clamped != current.globalThresholdPercent) emptySet() else current.acknowledgedIpoIds,
        )
        persistAlertConfig(updated)
    }

    fun updateDailySync(enabled: Boolean) {
        val updated = _uiState.value.alertConfig.copy(dailySyncEnabled = enabled)
        PlatformServices.scheduleDailySync(enabled)
        persistAlertConfig(updated)
    }

    fun updateNotifyOnce(enabled: Boolean) {
        val updated = _uiState.value.alertConfig.copy(notifyOnce = enabled)
        persistAlertConfig(updated)
    }

    fun setPerIpoAlert(ipoId: Int, thresholdPercent: Double?) {
        val current = _uiState.value.alertConfig
        val updatedMap = current.perIpoThresholds.toMutableMap()
        val updatedNotified = current.notifiedThresholds.toMutableMap()
        if (thresholdPercent == null) {
            updatedMap.remove(ipoId)
            updatedNotified.remove(ipoId)
        } else {
            updatedMap[ipoId] = thresholdPercent.coerceIn(0.0, 200.0)
            updatedNotified.remove(ipoId)
        }
        persistAlertConfig(
            current.copy(
                perIpoThresholds = updatedMap,
                notifiedThresholds = updatedNotified,
                acknowledgedIpoIds = current.acknowledgedIpoIds - ipoId,
            )
        )
    }

    fun updateNotificationPermission(granted: Boolean) {
        _uiState.update { it.copy(hasNotificationPermission = granted) }
    }

    fun updateThemeMode(mode: ThemeMode) {
        val updated = _uiState.value.themeConfig.copy(mode = mode)
        repository.saveThemeConfig(updated)
        _uiState.update { it.copy(themeConfig = updated) }
    }

    fun updateThemePalette(palette: ThemePalette) {
        val updated = _uiState.value.themeConfig.copy(palette = palette)
        repository.saveThemeConfig(updated)
        _uiState.update { it.copy(themeConfig = updated) }
    }

    fun updateFontScale(fontScale: FontScaleOption) {
        val updated = _uiState.value.themeConfig.copy(fontScale = fontScale)
        repository.saveThemeConfig(updated)
        _uiState.update { it.copy(themeConfig = updated) }
    }

    private fun persistAlertConfig(config: AlertConfig) {
        repository.saveAlertConfig(config)
        _uiState.update { state ->
            recomputeDerived(state.copy(alertConfig = config))
        }
    }

    private fun recomputeDerived(state: IpoUiState): IpoUiState {
        val visibleByTab = IpoTab.entries.associateWith { tab ->
            IpoQueryEngine.filterAndSort(
                items = state.allItems,
                tab = tab,
                filter = state.filter,
                sortOption = state.sortOption,
                ascending = state.sortAscending,
                alertConfig = state.alertConfig,
                todayIso = state.todayIstIso,
            )
        }
        val visible = visibleByTab[state.selectedTab].orEmpty()
        val counts = IpoQueryEngine.countByTab(state.allItems)
        val categoryCounts = IpoQueryEngine.countByCategoryForTab(state.allItems, state.selectedTab)
        val closingTodayCount = IpoQueryEngine.countClosingToday(state.allItems, state.todayIstIso)
        val eval = AlertEvaluator.evaluate(state.allItems, state.alertConfig)
        return state.copy(
            visibleItems = visible,
            visibleItemsByTab = visibleByTab,
            tabCounts = counts,
            categoryCounts = categoryCounts,
            closingTodayCount = closingTodayCount,
            matchingAlerts = eval.allMatching,
            unreadAlertsCount = eval.unreadMatching.size,
            unreadAlertKeys = eval.unreadMatching.mapTo(mutableSetOf()) { it.alertKey },
        )
    }

    private fun friendlyApiError(error: Throwable, fallback: String): String {
        val signature = buildString {
            var current: Throwable? = error
            var depth = 0
            while (current != null && depth < 4) {
                append(current::class.simpleName.orEmpty())
                append(' ')
                append(current.message.orEmpty())
                append(' ')
                current = current.cause
                depth++
            }
        }.lowercase()

        return when {
            listOf(
                "unknownhost",
                "unresolvedaddress",
                "noroutetohost",
                "connectexception",
                "unable to resolve host",
                "network is unreachable",
                "not connected to the internet",
                "failed to connect",
                "connection refused",
                "offline",
            ).any { it in signature } -> "No internet connection."

            listOf("timeout", "timed out").any { it in signature } ->
                "Connection timed out."

            listOf("ssl", "cert", "handshake", "trustanchor").any { it in signature } ->
                "Secure connection failed."

            listOf("serverresponse", "toomanyrequests", " 500", " 502", " 503", " 504", " 429").any { it in signature } ->
                "Service temporarily unavailable."

            listOf("serialization", "json", "parse", "numberformat", "eof").any { it in signature } ->
                "Couldn't read latest data."

            else -> fallback
        }
    }

    @OptIn(ExperimentalTime::class)
    private fun formatEpochMs(epochMs: Long): String {
        val dt = Instant.fromEpochMilliseconds(epochMs).toLocalDateTime(TimeZone.currentSystemDefault())
        val monthNames = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
        val month = monthNames[(dt.month.number - 1).coerceIn(0, 11)]
        val hour = dt.hour.toString().padStart(2, '0')
        val minute = dt.minute.toString().padStart(2, '0')
        return "${dt.day} $month, $hour:$minute"
    }
}
