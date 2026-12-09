package com.nizam.app.data.system

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Build
import android.os.Process
import com.nizam.app.core.util.DateTimeUtils
import java.time.LocalDate
import java.time.ZoneId
import java.util.Calendar

data class SocialUsageMeasurement(
    val hasPermission: Boolean,
    val totalMinutesToday: Int,
    val lateNightMinutesToday: Int,
    val perPackageMinutes: Map<String, Int>
)

class UsageStatsDataSource(private val context: Context) {

    fun hasUsagePermission(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as? AppOpsManager ?: return false
        val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            appOps.unsafeCheckOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        } else {
            @Suppress("DEPRECATION")
            appOps.checkOpNoThrow(
                AppOpsManager.OPSTR_GET_USAGE_STATS,
                Process.myUid(),
                context.packageName
            )
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun measureTodaySocialUsage(
        monitoredPackages: Set<String>,
        lateNightStartMinute: Int,
        sleepEndMinute: Int,
        nowMillis: Long = System.currentTimeMillis()
    ): SocialUsageMeasurement {
        if (!hasUsagePermission()) {
            return SocialUsageMeasurement(
                hasPermission = false,
                totalMinutesToday = 0,
                lateNightMinutesToday = 0,
                perPackageMinutes = emptyMap()
            )
        }

        val usageStatsManager =
            context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
                ?: return SocialUsageMeasurement(true, 0, 0, emptyMap())

        val zone = ZoneId.systemDefault()
        val startOfDayMillis = LocalDate.now(zone).atStartOfDay(zone).toInstant().toEpochMilli()
        val events = usageStatsManager.queryEvents(startOfDayMillis, nowMillis)

        val activeStarts = mutableMapOf<String, Long>()
        val perPkgMillis = mutableMapOf<String, Long>()
        var lateNightMillis = 0L

        val event = UsageEvents.Event()
        val cal = Calendar.getInstance()

        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            val pkg = event.packageName ?: continue
            if (pkg !in monitoredPackages) continue

            when (event.eventType) {
                UsageEvents.Event.ACTIVITY_RESUMED -> {
                    activeStarts[pkg] = event.timeStamp
                }
                UsageEvents.Event.ACTIVITY_PAUSED,
                UsageEvents.Event.ACTIVITY_STOPPED -> {
                    val start = activeStarts.remove(pkg) ?: continue
                    val delta = (event.timeStamp - start).coerceAtLeast(0L)
                    perPkgMillis[pkg] = (perPkgMillis[pkg] ?: 0L) + delta
                    if (isTimestampInLateNight(event.timeStamp, cal, lateNightStartMinute, sleepEndMinute)) {
                        lateNightMillis += delta
                    }
                }
            }
        }

        // Include currently active foreground session up to nowMillis
        activeStarts.forEach { (pkg, start) ->
            val delta = (nowMillis - start).coerceAtLeast(0L)
            perPkgMillis[pkg] = (perPkgMillis[pkg] ?: 0L) + delta
            if (isTimestampInLateNight(nowMillis, cal, lateNightStartMinute, sleepEndMinute)) {
                lateNightMillis += delta
            }
        }

        val perPackageMinutes = perPkgMillis.mapValues { (_, ms) -> (ms / 60_000L).toInt() }
        val totalMinutes = (perPkgMillis.values.sum() / 60_000L).toInt()
        val lateNightMinutes = (lateNightMillis / 60_000L).toInt()

        return SocialUsageMeasurement(
            hasPermission = true,
            totalMinutesToday = totalMinutes,
            lateNightMinutesToday = lateNightMinutes,
            perPackageMinutes = perPackageMinutes
        )
    }

    private fun isTimestampInLateNight(
        timestampMillis: Long,
        calendar: Calendar,
        lateNightStartMinute: Int,
        sleepEndMinute: Int
    ): Boolean {
        calendar.timeInMillis = timestampMillis
        val minuteOfDay = calendar.get(Calendar.HOUR_OF_DAY) * 60 + calendar.get(Calendar.MINUTE)
        return DateTimeUtils.isMinuteInWindow(minuteOfDay, lateNightStartMinute, sleepEndMinute)
    }
}
