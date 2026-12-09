package com.nizam.app.domain.engine

import com.nizam.app.data.local.entity.UserProfileEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SocialUsageAnalyzerTest {

    private val profile = UserProfileEntity(
        name = "رزان",
        salutation = "رزان",
        socialDailyLimitMinutes = 60,
        lateNightStartMinute = 22 * 60 + 30,
        sleepEndMinute = 6 * 60 + 30
    )

    @Test
    fun `triggers daily limit alert pointing to psychological habits`() {
        val report = SocialUsageAnalyzer.analyze(
            profile = profile,
            totalMinutesToday = 72,
            lateNightMinutesToday = 0,
            currentMinuteOfDay = 17 * 60,
            lastAlertAtMillis = 0L,
            nowMillis = 1_000_000L
        )
        assertEquals(UsageAlertType.DAILY_LIMIT_EXCEEDED, report.alertType)
        assertTrue(report.targetDeepLink.contains("psychological/habits"))
    }

    @Test
    fun `triggers late night screen alert pointing to sleep adhkar`() {
        val report = SocialUsageAnalyzer.analyze(
            profile = profile,
            totalMinutesToday = 35,
            lateNightMinutesToday = 22,
            currentMinuteOfDay = 23 * 60 + 15,
            lastAlertAtMillis = 0L,
            nowMillis = 1_000_000L
        )
        assertEquals(UsageAlertType.LATE_NIGHT_SCREEN_USE, report.alertType)
        assertTrue(report.targetDeepLink.contains("religious/adhkar?category=sleep"))
    }

    @Test
    fun `respects cooldown to avoid spamming alerts`() {
        val now = 10_000_000L
        val thirtyMinutesAgo = now - (30L * 60L * 1000L)
        val report = SocialUsageAnalyzer.analyze(
            profile = profile,
            totalMinutesToday = 95,
            lateNightMinutesToday = 25,
            currentMinuteOfDay = 23 * 60,
            lastAlertAtMillis = thirtyMinutesAgo,
            nowMillis = now
        )
        assertEquals(UsageAlertType.NONE, report.alertType)
    }
}
