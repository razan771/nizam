package com.nizam.app

import android.app.Application
import com.nizam.app.di.AppContainer
import com.nizam.app.notification.NotificationScheduler

class NizamApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.notificationManager.ensureChannels()
        NotificationScheduler.schedulePeriodicWorkers(this)
    }
}
