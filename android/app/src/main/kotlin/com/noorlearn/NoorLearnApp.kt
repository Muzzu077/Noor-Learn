package com.noorlearn

import android.app.Application
import com.noorlearn.notifications.CloudNotificationChecker
import com.noorlearn.notifications.ReminderNotifications
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class NoorLearnApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ReminderNotifications.ensureChannels(this)
        CloudNotificationChecker.registerConnectivityWatcher(this)
    }
}
