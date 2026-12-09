package com.nizam.app.di

import android.content.Context
import com.nizam.app.data.local.NizamDatabase
import com.nizam.app.data.repository.AlarmRepository
import com.nizam.app.data.repository.AspectsRepository
import com.nizam.app.data.repository.ContextRepository
import com.nizam.app.data.repository.IntroPreferences
import com.nizam.app.data.repository.UsageRepository
import com.nizam.app.data.system.CalendarContractDataSource
import com.nizam.app.data.system.UsageStatsDataSource
import com.nizam.app.notification.NizamNotificationManager
import com.nizam.app.notification.VoiceAlarmScheduler
import com.nizam.app.notification.SmartVoiceGenerator
import com.nizam.app.widget.NizamWidgetUpdater

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: NizamDatabase = NizamDatabase.getInstance(appContext)
    val introPreferences = IntroPreferences(appContext)
    val usageStatsDataSource = UsageStatsDataSource(appContext)
    val calendarDataSource = CalendarContractDataSource(appContext)
    val notificationManager = NizamNotificationManager(appContext)
    val voiceAlarmScheduler = VoiceAlarmScheduler(appContext)
    val voiceGenerator = SmartVoiceGenerator(appContext)

    val contextRepository = ContextRepository(
        userProfileDao = database.userProfileDao(),
        calendarDataSource = calendarDataSource
    )

    val aspectsRepository = AspectsRepository(
        db = database,
        calendarDataSource = calendarDataSource,
        onWidgetStateChanged = { NizamWidgetUpdater.updateAll(appContext) }
    )

    val alarmRepository = AlarmRepository(
        personalDao = database.personalDao(),
        contextRepository = contextRepository,
        aspectsRepository = aspectsRepository,
        alarmScheduler = voiceAlarmScheduler,
        voiceGenerator = voiceGenerator
    )

    val usageRepository = UsageRepository(
        usageDao = database.socialUsageDao(),
        usageDataSource = usageStatsDataSource,
        contextRepository = contextRepository
    )
}
