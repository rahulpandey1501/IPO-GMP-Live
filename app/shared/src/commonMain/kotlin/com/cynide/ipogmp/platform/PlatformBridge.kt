package com.cynide.ipogmp.platform

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap
import com.cynide.ipogmp.model.AlertConfig
import com.cynide.ipogmp.model.GmpTrendPoint
import com.cynide.ipogmp.model.IpoItem
import com.cynide.ipogmp.model.ThemeConfig
import com.cynide.ipogmp.model.TriggeredAlert

expect object PlatformStorage {
    fun loadThemeConfig(): ThemeConfig
    fun saveThemeConfig(config: ThemeConfig)
    fun loadAlertConfig(): AlertConfig
    fun saveAlertConfig(config: AlertConfig)
    fun loadCachedIpos(): List<IpoItem>
    fun saveCachedIpos(items: List<IpoItem>, syncedAtEpochMs: Long)
    fun loadLastSyncEpochMs(): Long?
    fun loadCachedTrends(): Map<Int, List<GmpTrendPoint>>
    fun saveCachedTrends(trends: Map<Int, List<GmpTrendPoint>>)
    /** Returns cached bytes (empty array = cached "no logo"), or null on cache miss. */
    fun loadCachedLogo(ipoId: Int): ByteArray?
    fun saveCachedLogo(ipoId: Int, bytes: ByteArray?)
    fun clearDetailCaches()
}

expect object PlatformServices {
    fun supportsDynamicColor(): Boolean
    fun scheduleDailySync(enabled: Boolean)
    fun notifyAlerts(alerts: List<TriggeredAlert>)
    fun openExternalUrl(url: String)
    fun hasNotificationPermission(): Boolean
    fun appVersionName(): String
    fun supportsInAppApkUpdate(): Boolean
    suspend fun downloadUpdateApk(
        url: String,
        expectedSizeBytes: Long? = null,
        onProgress: (Float?) -> Unit,
    ): String?
    fun installDownloadedApk(filePath: String): Boolean
}

@Composable
expect fun platformDynamicColorScheme(darkTheme: Boolean): ColorScheme?

@Composable
expect fun rememberNotificationPermissionLauncher(onResult: (Boolean) -> Unit): () -> Unit

@Composable
expect fun PlatformSystemBarsEffect(darkTheme: Boolean)

@Composable
expect fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit)

expect fun decodeImageBitmap(bytes: ByteArray): ImageBitmap?
