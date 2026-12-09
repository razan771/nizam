package com.nizam.app.domain.engine

import com.nizam.app.core.util.DateTimeUtils
import com.nizam.app.data.local.entity.UserProfileEntity

enum class UsageAlertType {
    NONE,
    DAILY_LIMIT_EXCEEDED,
    LATE_NIGHT_SCREEN_USE
}

data class UsageThresholdReport(
    val alertType: UsageAlertType,
    val totalMinutesToday: Int,
    val lateNightMinutesToday: Int,
    val title: String,
    val message: String,
    val targetDeepLink: String
)

object SocialUsageAnalyzer {

    private const val ALERT_COOLDOWN_MILLIS = 90L * 60L * 1000L

    fun analyze(
        profile: UserProfileEntity,
        totalMinutesToday: Int,
        lateNightMinutesToday: Int,
        currentMinuteOfDay: Int,
        lastAlertAtMillis: Long,
        nowMillis: Long
    ): UsageThresholdReport {
        val inCooldown = lastAlertAtMillis > 0L && (nowMillis - lastAlertAtMillis) < ALERT_COOLDOWN_MILLIS
        val isLateNightNow = DateTimeUtils.isMinuteInWindow(
            minuteOfDay = currentMinuteOfDay,
            startMinute = profile.lateNightStartMinute,
            endMinute = profile.sleepEndMinute
        )

        if (inCooldown) {
            return UsageThresholdReport(
                alertType = UsageAlertType.NONE,
                totalMinutesToday = totalMinutesToday,
                lateNightMinutesToday = lateNightMinutesToday,
                title = "",
                message = "",
                targetDeepLink = ""
            )
        }

        val callName = profile.salutation.ifBlank { profile.name }.trim()
        val vocative = if (callName.isNotEmpty()) " يا $callName" else ""

        return when {
            isLateNightNow && lateNightMinutesToday >= 15 -> UsageThresholdReport(
                alertType = UsageAlertType.LATE_NIGHT_SCREEN_USE,
                totalMinutesToday = totalMinutesToday,
                lateNightMinutesToday = lateNightMinutesToday,
                title = "رفقاً بعينيك ونومك$vocative",
                message = "لاحظت استخداماً لتطبيقات التواصل في ساعة متأخرة ($lateNightMinutesToday د). ما رأيك في أذكار النوم والراحة الآن؟",
                targetDeepLink = "nizam://aspect/religious/adhkar?category=sleep"
            )

            totalMinutesToday >= profile.socialDailyLimitMinutes -> UsageThresholdReport(
                alertType = UsageAlertType.DAILY_LIMIT_EXCEEDED,
                totalMinutesToday = totalMinutesToday,
                lateNightMinutesToday = lateNightMinutesToday,
                title = "تنبيه لطيف للاتزان الرقمي",
                message = "بلغ استخدام التواصل الاجتماعي اليوم $totalMinutesToday دقيقة$vocative. يمكنك التوقف الآن وحماية سلسلة عادتك النفسية.",
                targetDeepLink = "nizam://aspect/psychological/habits?source=social_limit"
            )

            else -> UsageThresholdReport(
                alertType = UsageAlertType.NONE,
                totalMinutesToday = totalMinutesToday,
                lateNightMinutesToday = lateNightMinutesToday,
                title = "",
                message = "",
                targetDeepLink = ""
            )
        }
    }
}
