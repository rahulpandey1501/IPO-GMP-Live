package com.cynide.ipogmp.sync

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.cynide.ipogmp.data.IpoRepository
import com.cynide.ipogmp.platform.AndroidPlatformHolder
import com.cynide.ipogmp.platform.PlatformStorage
import java.util.Calendar
import java.util.concurrent.TimeUnit

class IpoSyncWorker(
    appContext: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        AndroidPlatformHolder.init(applicationContext)
        if (!PlatformStorage.loadAlertConfig().dailySyncEnabled) {
            return Result.success()
        }
        val repository = IpoRepository()
        return runCatching {
            repository.syncLatest(dispatchNotifications = true)
            Result.success()
        }.getOrElse {
            if (runAttemptCount >= MAX_RETRY_ATTEMPTS) Result.failure() else Result.retry()
        }
    }

    companion object {
        const val ACTION_DAILY_SYNC = "com.cynide.ipogmp.ACTION_DAILY_SYNC"
        const val ACTION_ACKNOWLEDGE_ALERTS = "com.cynide.ipogmp.ACTION_ACKNOWLEDGE_ALERTS"
        const val EXTRA_IPO_IDS = "extra_ipo_ids"
        private const val UNIQUE_PERIODIC_WORK = "ipo_gmp_daily_sync"
        private const val UNIQUE_IMMEDIATE_WORK = "ipo_gmp_daily_sync_now"
        private const val ALARM_REQUEST_CODE = 3311
        private const val TARGET_HOUR_OF_DAY = 9
        private const val TARGET_MINUTE = 30
        private const val MAX_RETRY_ATTEMPTS = 3

        fun schedule(context: Context, enabled: Boolean) {
            val appContext = context.applicationContext
            val workManager = WorkManager.getInstance(appContext)
            if (!enabled) {
                cancelAlarm(appContext)
                workManager.cancelUniqueWork(UNIQUE_PERIODIC_WORK)
                workManager.cancelUniqueWork(UNIQUE_IMMEDIATE_WORK)
                return
            }

            val nextTriggerMs = nextDailyTriggerAtMillis()
            scheduleAlarm(appContext, nextTriggerMs)

            val initialDelayMs = (nextTriggerMs - System.currentTimeMillis())
                .coerceAtLeast(TimeUnit.MINUTES.toMillis(15))
            val request = PeriodicWorkRequestBuilder<IpoSyncWorker>(
                24, TimeUnit.HOURS,
                2, TimeUnit.HOURS,
            )
                .setInitialDelay(initialDelayMs, TimeUnit.MILLISECONDS)
                .setConstraints(connectedConstraints())
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.MINUTES)
                .build()

            workManager.enqueueUniquePeriodicWork(
                UNIQUE_PERIODIC_WORK,
                ExistingPeriodicWorkPolicy.UPDATE,
                request,
            )
        }

        fun scheduleAlarm(
            context: Context,
            triggerAtMillis: Long = nextDailyTriggerAtMillis(),
        ) {
            val appContext = context.applicationContext
            val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                alarmPendingIntent(appContext),
            )
        }

        fun enqueueNow(context: Context) {
            val appContext = context.applicationContext
            val builder = OneTimeWorkRequestBuilder<IpoSyncWorker>()
                .setConstraints(connectedConstraints())
                .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.MINUTES)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                builder.setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
            }
            WorkManager.getInstance(appContext).enqueueUniqueWork(
                UNIQUE_IMMEDIATE_WORK,
                ExistingWorkPolicy.REPLACE,
                builder.build(),
            )
        }

        private fun cancelAlarm(context: Context) {
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            alarmManager.cancel(alarmPendingIntent(context))
        }

        private fun alarmPendingIntent(context: Context): PendingIntent {
            val intent = Intent(context, DailySyncReceiver::class.java).apply {
                action = ACTION_DAILY_SYNC
            }
            return PendingIntent.getBroadcast(
                context,
                ALARM_REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        }

        private fun connectedConstraints(): Constraints =
            Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()

        internal fun nextDailyTriggerAtMillis(nowMillis: Long = System.currentTimeMillis()): Long {
            val minFutureMillis = nowMillis + TimeUnit.MINUTES.toMillis(5)
            val cal = Calendar.getInstance().apply {
                timeInMillis = nowMillis
                set(Calendar.HOUR_OF_DAY, TARGET_HOUR_OF_DAY)
                set(Calendar.MINUTE, TARGET_MINUTE)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            if (cal.timeInMillis <= minFutureMillis) {
                cal.add(Calendar.DAY_OF_YEAR, 1)
            }
            return cal.timeInMillis
        }
    }
}
