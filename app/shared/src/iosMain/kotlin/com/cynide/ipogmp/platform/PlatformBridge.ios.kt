package com.cynide.ipogmp.platform

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import org.jetbrains.skia.Image
import com.cynide.ipogmp.model.AlertConfig
import com.cynide.ipogmp.model.GmpTrendPoint
import com.cynide.ipogmp.model.IpoItem
import com.cynide.ipogmp.model.ThemeConfig
import com.cynide.ipogmp.model.TriggeredAlert
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import platform.Foundation.NSBundle
import platform.Foundation.NSNumber
import platform.Foundation.NSURL
import platform.Foundation.NSUserDefaults
import platform.UIKit.UIApplication
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

private val storageJson = Json { ignoreUnknownKeys = true }

@OptIn(ExperimentalEncodingApi::class)
actual object PlatformStorage {
    private val defaults = NSUserDefaults.standardUserDefaults
    private const val KEY_THEME = "ipo_theme_config"
    private const val KEY_ALERTS = "ipo_alert_config"
    private const val KEY_CACHE = "ipo_cached_items"
    private const val KEY_SYNC_TS = "ipo_last_sync_ts"
    private const val KEY_TRENDS = "ipo_cached_trends"
    private const val KEY_LOGO_MAP = "ipo_cached_logos"

    actual fun loadThemeConfig(): ThemeConfig =
        defaults.stringForKey(KEY_THEME)?.let {
            runCatching { storageJson.decodeFromString<ThemeConfig>(it) }.getOrNull()
        } ?: ThemeConfig()

    actual fun saveThemeConfig(config: ThemeConfig) {
        defaults.setObject(storageJson.encodeToString(config), KEY_THEME)
    }

    actual fun loadAlertConfig(): AlertConfig =
        defaults.stringForKey(KEY_ALERTS)?.let {
            runCatching { storageJson.decodeFromString<AlertConfig>(it) }.getOrNull()
        } ?: AlertConfig()

    actual fun saveAlertConfig(config: AlertConfig) {
        defaults.setObject(storageJson.encodeToString(config), KEY_ALERTS)
    }

    actual fun loadCachedIpos(): List<IpoItem> =
        defaults.stringForKey(KEY_CACHE)?.let {
            runCatching { storageJson.decodeFromString<List<IpoItem>>(it) }.getOrNull()
        } ?: emptyList()

    actual fun saveCachedIpos(items: List<IpoItem>, syncedAtEpochMs: Long) {
        defaults.setObject(storageJson.encodeToString(items), KEY_CACHE)
        defaults.setObject(NSNumber(longLong = syncedAtEpochMs), KEY_SYNC_TS)
    }

    actual fun loadLastSyncEpochMs(): Long? {
        val value = defaults.objectForKey(KEY_SYNC_TS) as? NSNumber ?: return null
        return value.longLongValue
    }

    actual fun loadCachedTrends(): Map<Int, List<GmpTrendPoint>> =
        defaults.stringForKey(KEY_TRENDS)?.let {
            runCatching { storageJson.decodeFromString<Map<Int, List<GmpTrendPoint>>>(it) }.getOrNull()
        } ?: emptyMap()

    actual fun saveCachedTrends(trends: Map<Int, List<GmpTrendPoint>>) {
        defaults.setObject(storageJson.encodeToString(trends), KEY_TRENDS)
    }

    private fun loadLogoMap(): MutableMap<Int, String> =
        defaults.stringForKey(KEY_LOGO_MAP)?.let {
            runCatching { storageJson.decodeFromString<Map<Int, String>>(it).toMutableMap() }.getOrNull()
        } ?: mutableMapOf()

    actual fun loadCachedLogo(ipoId: Int): ByteArray? {
        val encoded = loadLogoMap()[ipoId] ?: return null
        if (encoded.isEmpty()) return ByteArray(0)
        return runCatching { Base64.decode(encoded) }.getOrNull()
    }

    actual fun saveCachedLogo(ipoId: Int, bytes: ByteArray?) {
        val map = loadLogoMap()
        map[ipoId] = if (bytes == null || bytes.isEmpty()) "" else Base64.encode(bytes)
        defaults.setObject(storageJson.encodeToString(map), KEY_LOGO_MAP)
    }

    actual fun clearDetailCaches() {
        defaults.removeObjectForKey(KEY_TRENDS)
        defaults.removeObjectForKey(KEY_LOGO_MAP)
    }
}

actual object PlatformServices {
    actual fun supportsDynamicColor(): Boolean = false

    // shortcut: iOS background fetch requires BGTaskScheduler wiring in iosApp, add when shipping iOS target
    actual fun scheduleDailySync(enabled: Boolean) = Unit

    actual fun notifyAlerts(alerts: List<TriggeredAlert>) = Unit

    actual fun openExternalUrl(url: String) {
        val nsUrl = NSURL.URLWithString(url) ?: return
        UIApplication.sharedApplication.openURL(nsUrl)
    }

    actual fun hasNotificationPermission(): Boolean = true

    actual fun appVersionName(): String =
        (NSBundle.mainBundle.objectForInfoDictionaryKey("CFBundleShortVersionString") as? String)
            ?.takeIf { it.isNotBlank() } ?: "1.0"

    actual fun supportsInAppApkUpdate(): Boolean = false

    actual suspend fun downloadUpdateApk(
        url: String,
        expectedSizeBytes: Long?,
        onProgress: (Float?) -> Unit,
    ): String? = null

    actual fun installDownloadedApk(filePath: String): Boolean = false
}

@Composable
actual fun platformDynamicColorScheme(darkTheme: Boolean): ColorScheme? = null

@Composable
actual fun rememberNotificationPermissionLauncher(onResult: (Boolean) -> Unit): () -> Unit = {
    onResult(true)
}

@Composable
actual fun PlatformSystemBarsEffect(darkTheme: Boolean) = Unit

@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) = Unit

actual fun decodeImageBitmap(bytes: ByteArray): ImageBitmap? =
    runCatching { Image.makeFromEncoded(bytes).toComposeImageBitmap() }.getOrNull()
