package com.cynide.ipogmp.platform

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.UiModeManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.graphics.Color as AndroidColor
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.text.SpannableString
import android.text.Spanned
import android.text.style.StyleSpan
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.cynide.ipogmp.app.shared.R
import com.cynide.ipogmp.data.AppUpdateChecker
import com.cynide.ipogmp.model.AlertConfig
import com.cynide.ipogmp.model.GmpTrendPoint
import com.cynide.ipogmp.model.IpoCategory
import com.cynide.ipogmp.model.IpoItem
import com.cynide.ipogmp.model.IpoStatus
import com.cynide.ipogmp.model.ThemeConfig
import com.cynide.ipogmp.model.ThemeMode
import com.cynide.ipogmp.model.TriggeredAlert
import com.cynide.ipogmp.sync.DailySyncReceiver
import com.cynide.ipogmp.sync.IpoSyncWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.File
import kotlin.math.roundToInt

object AndroidPlatformHolder {
    @Volatile
    private var appContext: Context? = null

    fun init(context: Context) {
        if (appContext == null) {
            appContext = context.applicationContext
        }
    }

    fun requireContext(): Context =
        appContext ?: error("AndroidPlatformHolder.init(context) must be called before using platform services")
}

fun applyAndroidNightMode(context: Context, mode: ThemeMode) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val uiModeManager = context.getSystemService(UiModeManager::class.java) ?: return
        val nightMode = when (mode) {
            ThemeMode.SYSTEM -> UiModeManager.MODE_NIGHT_AUTO
            ThemeMode.LIGHT -> UiModeManager.MODE_NIGHT_NO
            ThemeMode.DARK -> UiModeManager.MODE_NIGHT_YES
        }
        uiModeManager.setApplicationNightMode(nightMode)
    }
}

private val androidStorageJson = Json { ignoreUnknownKeys = true }

actual object PlatformStorage {
    private const val PREFS_NAME = "ipo_gmp_prefs"
    private const val KEY_THEME = "ipo_theme_config"
    private const val KEY_ALERTS = "ipo_alert_config"
    private const val KEY_CACHE = "ipo_cached_items"
    private const val KEY_SYNC_TS = "ipo_last_sync_ts"
    private const val KEY_TRENDS = "ipo_cached_trends"

    private fun prefs() = AndroidPlatformHolder.requireContext()
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun logoDir(): File = File(AndroidPlatformHolder.requireContext().cacheDir, "ipo_logos")

    actual fun loadThemeConfig(): ThemeConfig =
        prefs().getString(KEY_THEME, null)?.let {
            runCatching { androidStorageJson.decodeFromString<ThemeConfig>(it) }.getOrNull()
        } ?: ThemeConfig()

    actual fun saveThemeConfig(config: ThemeConfig) {
        prefs().edit().putString(KEY_THEME, androidStorageJson.encodeToString(config)).apply()
        applyAndroidNightMode(AndroidPlatformHolder.requireContext(), config.mode)
    }

    actual fun loadAlertConfig(): AlertConfig =
        prefs().getString(KEY_ALERTS, null)?.let {
            runCatching { androidStorageJson.decodeFromString<AlertConfig>(it) }.getOrNull()
        } ?: AlertConfig()

    actual fun saveAlertConfig(config: AlertConfig) {
        prefs().edit().putString(KEY_ALERTS, androidStorageJson.encodeToString(config)).apply()
    }

    actual fun loadCachedIpos(): List<IpoItem> =
        prefs().getString(KEY_CACHE, null)?.let {
            runCatching { androidStorageJson.decodeFromString<List<IpoItem>>(it) }.getOrNull()
        } ?: emptyList()

    actual fun saveCachedIpos(items: List<IpoItem>, syncedAtEpochMs: Long) {
        prefs().edit()
            .putString(KEY_CACHE, androidStorageJson.encodeToString(items))
            .putLong(KEY_SYNC_TS, syncedAtEpochMs)
            .apply()
    }

    actual fun loadLastSyncEpochMs(): Long? {
        val value = prefs().getLong(KEY_SYNC_TS, -1L)
        return if (value > 0L) value else null
    }

    actual fun loadCachedTrends(): Map<Int, List<GmpTrendPoint>> =
        prefs().getString(KEY_TRENDS, null)?.let {
            runCatching { androidStorageJson.decodeFromString<Map<Int, List<GmpTrendPoint>>>(it) }.getOrNull()
        } ?: emptyMap()

    actual fun saveCachedTrends(trends: Map<Int, List<GmpTrendPoint>>) {
        prefs().edit().putString(KEY_TRENDS, androidStorageJson.encodeToString(trends)).apply()
    }

    actual fun loadCachedLogo(ipoId: Int): ByteArray? {
        val file = File(logoDir(), "$ipoId.bin")
        if (!file.exists()) return null
        return runCatching { file.readBytes() }.getOrNull()
    }

    actual fun saveCachedLogo(ipoId: Int, bytes: ByteArray?) {
        runCatching {
            val dir = logoDir()
            if (!dir.exists()) dir.mkdirs()
            File(dir, "$ipoId.bin").writeBytes(bytes ?: ByteArray(0))
        }
    }

    actual fun clearDetailCaches() {
        prefs().edit().remove(KEY_TRENDS).apply()
        runCatching { logoDir().deleteRecursively() }
    }
}

actual object PlatformServices {
    private const val LEGACY_CHANNEL_ID = "ipo_gmp_alerts"
    private const val LEGACY_SILENT_CHANNEL_ID = "ipo_gmp_alerts_silent"
    private const val CHANNEL_ID = "ipo_gmp_alerts_v2"
    internal const val ALERT_NOTIFICATION_ID = 3310
    private const val ACKNOWLEDGE_REQUEST_CODE = 3312

    actual fun supportsDynamicColor(): Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    actual fun scheduleDailySync(enabled: Boolean) {
        IpoSyncWorker.schedule(AndroidPlatformHolder.requireContext(), enabled)
    }

    @SuppressLint("MissingPermission")
    actual fun notifyAlerts(alerts: List<TriggeredAlert>) {
        val currentAlerts = alerts.filter { it.status == IpoStatus.OPEN }
        if (currentAlerts.isEmpty() || !hasNotificationPermission()) return
        val context = AndroidPlatformHolder.requireContext()
        ensureChannel(context)

        val launchIntent = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val pendingIntent = launchIntent?.let {
            PendingIntent.getActivity(
                context,
                0,
                it,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        }

        val ackIntent = Intent(context, DailySyncReceiver::class.java).apply {
            action = IpoSyncWorker.ACTION_ACKNOWLEDGE_ALERTS
            putExtra(IpoSyncWorker.EXTRA_IPO_IDS, currentAlerts.map { it.ipoId }.toIntArray())
        }
        val ackPendingIntent = PendingIntent.getBroadcast(
            context,
            ACKNOWLEDGE_REQUEST_CODE,
            ackIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_gmp)
            .setColor(0xFF0A5C30.toInt())
            .setSubText("GMP Alert")
            .setCategory(NotificationCompat.CATEGORY_RECOMMENDATION)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .addAction(0, "Got it", ackPendingIntent)
            .apply { if (pendingIntent != null) setContentIntent(pendingIntent) }

        val sortedAlerts = currentAlerts.sortedByDescending { it.gmpPercent }

        if (sortedAlerts.size == 1) {
            val alert = sortedAlerts.first()
            builder
                .setContentTitle("+${formatPct(alert.gmpPercent)}% GMP")
                .setContentText("${alert.ipoName} · ${shortCategory(alert.category)}")
        } else {
            val top = sortedAlerts.first()
            val title = "${sortedAlerts.size} IPOs hit GMP target"
            val collapsed = "+${formatPct(top.gmpPercent)}% · ${top.ipoName} & ${sortedAlerts.size - 1} more"
            val inboxStyle = NotificationCompat.InboxStyle().setBigContentTitle(title)
            sortedAlerts.take(5).forEach { alert ->
                val pct = "+${formatPct(alert.gmpPercent)}%"
                val line = SpannableString("$pct · ${alert.ipoName} · ${shortCategory(alert.category)}").apply {
                    setSpan(StyleSpan(Typeface.BOLD), 0, pct.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                }
                inboxStyle.addLine(line)
            }
            if (sortedAlerts.size > 5) {
                inboxStyle.setSummaryText("+${sortedAlerts.size - 5} more")
            }
            builder
                .setContentTitle(title)
                .setContentText(collapsed)
                .setStyle(inboxStyle)
        }

        NotificationManagerCompat.from(context).notify(ALERT_NOTIFICATION_ID, builder.build())
    }

    actual fun openExternalUrl(url: String) {
        val context = AndroidPlatformHolder.requireContext()
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    actual fun hasNotificationPermission(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        val context = AndroidPlatformHolder.requireContext()
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
    }

    actual fun appVersionName(): String {
        val context = AndroidPlatformHolder.requireContext()
        return runCatching {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull()?.takeIf { it.isNotBlank() } ?: "1.0"
    }

    actual fun supportsInAppApkUpdate(): Boolean = true

    private val updateDownloader by lazy { AppUpdateChecker() }

    actual suspend fun downloadUpdateApk(
        url: String,
        expectedSizeBytes: Long?,
        onProgress: (Float?) -> Unit,
    ): String? = withContext(Dispatchers.IO) {
        val context = AndroidPlatformHolder.requireContext()
        val updatesDir = File(context.cacheDir, "updates").apply { if (!exists()) mkdirs() }
        val tempFile = File(updatesDir, "ipo-gmp-update.apk.part")
        val targetFile = File(updatesDir, "ipo-gmp-update.apk")

        try {
            val ok = tempFile.outputStream().buffered().use { output ->
                val downloaded = updateDownloader.downloadFile(
                    url = url,
                    expectedSizeBytes = expectedSizeBytes,
                    onProgress = onProgress,
                ) { bytes, length ->
                    output.write(bytes, 0, length)
                }
                output.flush()
                downloaded
            }
            if (!ok) {
                tempFile.delete()
                return@withContext null
            }
            if (targetFile.exists()) targetFile.delete()
            if (!tempFile.renameTo(targetFile)) {
                tempFile.copyTo(targetFile, overwrite = true)
                tempFile.delete()
            }
            targetFile.absolutePath
        } catch (t: Throwable) {
            tempFile.delete()
            throw t
        }
    }

    actual fun installDownloadedApk(filePath: String): Boolean {
        val context = AndroidPlatformHolder.requireContext()
        val file = File(filePath)
        if (!file.exists()) return false
        return runCatching {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file,
            )
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/vnd.android.package-archive")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    private fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.deleteNotificationChannel(LEGACY_CHANNEL_ID)
        manager.deleteNotificationChannel(LEGACY_SILENT_CHANNEL_ID)
        val channel = NotificationChannel(
            CHANNEL_ID,
            "IPO GMP Alerts",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "Daily alerts when an open (Current) IPO crosses your target GMP percentage."
            enableVibration(true)
        }
        manager.createNotificationChannel(channel)
    }

    private fun shortCategory(category: IpoCategory): String =
        if (category == IpoCategory.MAINBOARD) "Main" else "SME"

    private fun formatPct(value: Double): String {
        val rounded = (value * 10.0).roundToInt() / 10.0
        return if (rounded % 1.0 == 0.0) rounded.toInt().toString() else rounded.toString()
    }
}

@Composable
actual fun platformDynamicColorScheme(darkTheme: Boolean): ColorScheme? {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return null
    val context = LocalContext.current
    return if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
}

@Composable
actual fun rememberNotificationPermissionLauncher(onResult: (Boolean) -> Unit): () -> Unit {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = onResult,
    )
    return {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            onResult(true)
        }
    }
}

@Composable
actual fun PlatformSystemBarsEffect(darkTheme: Boolean) {
    val context = LocalContext.current
    DisposableEffect(context, darkTheme) {
        val activity = context as? ComponentActivity
        activity?.enableEdgeToEdge(
            statusBarStyle = if (darkTheme) {
                SystemBarStyle.dark(AndroidColor.TRANSPARENT)
            } else {
                SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
            },
            navigationBarStyle = if (darkTheme) {
                SystemBarStyle.dark(AndroidColor.TRANSPARENT)
            } else {
                SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
            },
        )
        onDispose {}
    }
}

@Composable
actual fun PlatformBackHandler(enabled: Boolean, onBack: () -> Unit) {
    BackHandler(enabled = enabled, onBack = onBack)
}

actual fun decodeImageBitmap(bytes: ByteArray): ImageBitmap? =
    runCatching { BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap() }.getOrNull()
