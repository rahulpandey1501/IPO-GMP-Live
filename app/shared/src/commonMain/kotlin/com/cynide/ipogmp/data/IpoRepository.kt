package com.cynide.ipogmp.data

import com.cynide.ipogmp.domain.AlertEvaluationResult
import com.cynide.ipogmp.domain.AlertEvaluator
import com.cynide.ipogmp.domain.IpoDateUtils
import com.cynide.ipogmp.model.AlertConfig
import com.cynide.ipogmp.model.GmpTrendPoint
import com.cynide.ipogmp.model.IpoItem
import com.cynide.ipogmp.model.ThemeConfig
import com.cynide.ipogmp.platform.PlatformServices
import com.cynide.ipogmp.platform.PlatformStorage
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

data class SyncSnapshot(
    val items: List<IpoItem>,
    val syncedAtEpochMs: Long,
    val alertConfig: AlertConfig,
    val evaluation: AlertEvaluationResult,
)

class IpoRepository(
    private val api: InvestorGainApi = InvestorGainApi(),
) {
    private val trendCache = PlatformStorage.loadCachedTrends().toMutableMap()
    private val logoCache = mutableMapOf<Int, ByteArray?>()

    fun loadCachedIpos(): List<IpoItem> = PlatformStorage.loadCachedIpos()
    fun loadCachedTrends(): Map<Int, List<GmpTrendPoint>> = trendCache.toMap()
    fun loadLastSyncEpochMs(): Long? = PlatformStorage.loadLastSyncEpochMs()
    fun loadThemeConfig(): ThemeConfig = PlatformStorage.loadThemeConfig()
    fun saveThemeConfig(config: ThemeConfig) = PlatformStorage.saveThemeConfig(config)
    fun loadAlertConfig(): AlertConfig = PlatformStorage.loadAlertConfig()
    fun saveAlertConfig(config: AlertConfig) = PlatformStorage.saveAlertConfig(config)

    fun clearDetailCaches() {
        trendCache.clear()
        logoCache.clear()
        PlatformStorage.clearDetailCaches()
    }

    suspend fun getGmpTrend(ipoId: Int, forceRefresh: Boolean = false): List<GmpTrendPoint> {
        if (!forceRefresh) {
            trendCache[ipoId]?.let { return it }
        }
        val points = api.fetchGmpTrend(ipoId)
        trendCache[ipoId] = points
        PlatformStorage.saveCachedTrends(trendCache)
        return points
    }

    suspend fun getIpoLogoBytes(ipoId: Int, forceRefresh: Boolean = false): ByteArray? {
        if (!forceRefresh) {
            if (logoCache.containsKey(ipoId)) return logoCache[ipoId]
            PlatformStorage.loadCachedLogo(ipoId)?.let { raw ->
                val decoded = raw.takeIf { it.isNotEmpty() }
                logoCache[ipoId] = decoded
                return decoded
            }
        }
        val bytes = runCatching { api.fetchLogoBytes(ipoId) }.getOrNull()
        logoCache[ipoId] = bytes
        PlatformStorage.saveCachedLogo(ipoId, bytes)
        return bytes
    }

    @OptIn(ExperimentalTime::class)
    suspend fun syncLatest(
        currentAlertConfig: AlertConfig = loadAlertConfig(),
        dispatchNotifications: Boolean = false,
    ): SyncSnapshot {
        val fetched = api.fetchAllIpos()
        val nowMs = Clock.System.now().toEpochMilliseconds()
        PlatformStorage.saveCachedIpos(fetched, nowMs)

        val todayIso = IpoDateUtils.todayIstIsoDate()
        val eval = AlertEvaluator.evaluate(fetched, currentAlertConfig, todayIso)
        val shouldNotify = dispatchNotifications &&
            eval.newlyTriggered.isNotEmpty() &&
            PlatformServices.hasNotificationPermission()
        val updatedNotified = if (shouldNotify) {
            PlatformServices.notifyAlerts(eval.newlyTriggered)
            eval.updatedNotifiedThresholds
        } else if (!currentAlertConfig.notifyOnce && currentAlertConfig.lastNotifiedDateIso != todayIso) {
            emptyMap()
        } else {
            currentAlertConfig.notifiedThresholds
        }

        val updatedConfig = currentAlertConfig.copy(
            notifiedThresholds = updatedNotified,
            acknowledgedIpoIds = eval.prunedAcknowledgedIpoIds,
            lastNotifiedDateIso = if (shouldNotify) todayIso else currentAlertConfig.lastNotifiedDateIso,
            seenAlertKeys = eval.prunedSeenAlertKeys,
        )
        if (updatedConfig != currentAlertConfig) {
            PlatformStorage.saveAlertConfig(updatedConfig)
        }

        return SyncSnapshot(
            items = fetched,
            syncedAtEpochMs = nowMs,
            alertConfig = updatedConfig,
            evaluation = eval,
        )
    }
}
