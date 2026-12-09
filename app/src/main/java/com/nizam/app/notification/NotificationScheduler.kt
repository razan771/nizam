package com.nizam.app.notification

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.nizam.app.NizamApplication
import com.nizam.app.core.util.DateTimeUtils
import com.nizam.app.domain.engine.ContextualNotificationEngine
import com.nizam.app.domain.engine.UsageAlertType
import java.util.concurrent.TimeUnit

object NotificationScheduler {
    private const val DAILY_CONTEXT_WORK = "nizam_daily_context_work"
    private const val USAGE_MONITOR_WORK = "nizam_usage_monitor_work"

    fun schedulePeriodicWorkers(context: Context) {
        val workManager = WorkManager.getInstance(context)

        val contextRequest = PeriodicWorkRequestBuilder<DailyContextWorker>(2, TimeUnit.HOURS)
            .build()
        workManager.enqueueUniquePeriodicWork(
            DAILY_CONTEXT_WORK,
            ExistingPeriodicWorkPolicy.KEEP,
            contextRequest
        )

        val usageRequest = PeriodicWorkRequestBuilder<UsageMonitorWorker>(20, TimeUnit.MINUTES)
            .build()
        workManager.enqueueUniquePeriodicWork(
            USAGE_MONITOR_WORK,
            ExistingPeriodicWorkPolicy.KEEP,
            usageRequest
        )
    }
}

class DailyContextWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? NizamApplication ?: return Result.success()
        val container = app.container
        val profile = container.contextRepository.getProfile()
        if (!profile.onboardingCompleted) return Result.success()

        val summary = container.aspectsRepository.getBalanceSummary()
        val aspectScores = summary.sectors.associate { it.aspect to it.score }
        val busyCalendar = container.contextRepository.getCalendarBusyWindowsIfEnabled()

        val decision = ContextualNotificationEngine.decideNextNotification(
            profile = profile,
            currentMinuteOfDay = DateTimeUtils.currentMinuteOfDay(),
            aspectScores = aspectScores,
            calendarBusyWindows = busyCalendar
        )

        if (decision.shouldSendNow) {
            container.notificationManager.showDeepLinkNotification(
                notificationId = 2000 + decision.selectedAspect.ordinal,
                channelId = NizamNotificationManager.CHANNEL_CONTEXTUAL,
                title = decision.title,
                message = decision.message,
                deepLinkUri = decision.deepLink
            )
        }
        return Result.success()
    }
}

class UsageMonitorWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? NizamApplication ?: return Result.success()
        val container = app.container
        val (_, report) = container.usageRepository.refreshAndAnalyzeUsage()

        if (report != null && report.alertType != UsageAlertType.NONE) {
            if (report.alertType == UsageAlertType.LATE_NIGHT_SCREEN_USE) {
                container.aspectsRepository.updateHealthLog(
                    lateNightWarningDelta = 1,
                    screenMinutesBeforeSleep = report.lateNightMinutesToday
                )
            }
            container.notificationManager.showDeepLinkNotification(
                notificationId = 3001,
                channelId = NizamNotificationManager.CHANNEL_USAGE_ALERTS,
                title = report.title,
                message = report.message,
                deepLinkUri = report.targetDeepLink
            )
            container.usageRepository.markAlertSent()
        }
        return Result.success()
    }
}
