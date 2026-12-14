package com.cynide.ipogmp.sync

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.cynide.ipogmp.platform.AndroidPlatformHolder
import com.cynide.ipogmp.platform.PlatformServices
import com.cynide.ipogmp.platform.PlatformStorage

class DailySyncReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val appContext = context.applicationContext
        AndroidPlatformHolder.init(appContext)

        if (intent?.action == IpoSyncWorker.ACTION_ACKNOWLEDGE_ALERTS) {
            val ipoIds = intent.getIntArrayExtra(IpoSyncWorker.EXTRA_IPO_IDS)?.toSet().orEmpty()
            if (ipoIds.isNotEmpty()) {
                val current = PlatformStorage.loadAlertConfig()
                PlatformStorage.saveAlertConfig(
                    current.copy(acknowledgedIpoIds = current.acknowledgedIpoIds + ipoIds),
                )
            }
            NotificationManagerCompat.from(appContext).cancel(PlatformServices.ALERT_NOTIFICATION_ID)
            return
        }

        val enabled = PlatformStorage.loadAlertConfig().dailySyncEnabled
        if (!enabled) {
            IpoSyncWorker.schedule(appContext, false)
            return
        }

        when (intent?.action) {
            IpoSyncWorker.ACTION_DAILY_SYNC -> {
                IpoSyncWorker.scheduleAlarm(appContext)
                IpoSyncWorker.enqueueNow(appContext)
            }

            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            -> {
                IpoSyncWorker.schedule(appContext, true)
            }
        }
    }
}
