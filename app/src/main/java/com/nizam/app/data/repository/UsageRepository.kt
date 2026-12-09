package com.nizam.app.data.repository

import com.nizam.app.core.util.DateTimeUtils
import com.nizam.app.data.local.dao.SocialUsageDao
import com.nizam.app.data.local.entity.SocialUsageEntity
import com.nizam.app.data.system.SocialUsageMeasurement
import com.nizam.app.data.system.UsageStatsDataSource
import com.nizam.app.domain.engine.SocialUsageAnalyzer
import com.nizam.app.domain.engine.UsageThresholdReport
import kotlinx.coroutines.flow.Flow

class UsageRepository(
    private val usageDao: SocialUsageDao,
    private val usageDataSource: UsageStatsDataSource,
    private val contextRepository: ContextRepository
) {
    fun hasUsagePermission(): Boolean = usageDataSource.hasUsagePermission()

    fun observeTodayUsage(): Flow<SocialUsageEntity?> =
        usageDao.observeDayUsage(DateTimeUtils.currentEpochDay())

    suspend fun refreshAndAnalyzeUsage(
        nowMillis: Long = System.currentTimeMillis()
    ): Pair<SocialUsageMeasurement, UsageThresholdReport?> {
        val profile = contextRepository.getProfile()
        val measurement = usageDataSource.measureTodaySocialUsage(
            monitoredPackages = profile.monitoredPackages.toSet(),
            lateNightStartMinute = profile.lateNightStartMinute,
            sleepEndMinute = profile.sleepEndMinute,
            nowMillis = nowMillis
        )
        if (!measurement.hasPermission) {
            return measurement to null
        }

        val today = DateTimeUtils.currentEpochDay()
        val existing = usageDao.getDayUsage(today)
        val updated = SocialUsageEntity(
            dateEpochDay = today,
            totalSocialMinutes = measurement.totalMinutesToday,
            lateNightSocialMinutes = measurement.lateNightMinutesToday,
            lastAlertAt = existing?.lastAlertAt ?: 0L
        )
        usageDao.upsert(updated)

        val report = SocialUsageAnalyzer.analyze(
            profile = profile,
            totalMinutesToday = measurement.totalMinutesToday,
            lateNightMinutesToday = measurement.lateNightMinutesToday,
            currentMinuteOfDay = DateTimeUtils.currentMinuteOfDay(),
            lastAlertAtMillis = updated.lastAlertAt,
            nowMillis = nowMillis
        )
        return measurement to report
    }

    suspend fun markAlertSent(nowMillis: Long = System.currentTimeMillis()) {
        val today = DateTimeUtils.currentEpochDay()
        val existing = usageDao.getDayUsage(today) ?: SocialUsageEntity(dateEpochDay = today)
        usageDao.upsert(existing.copy(lastAlertAt = nowMillis))
    }
}
