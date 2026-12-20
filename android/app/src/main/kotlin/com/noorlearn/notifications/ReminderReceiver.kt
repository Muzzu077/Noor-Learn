package com.noorlearn.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.noorlearn.data.local.preferences.UserPreferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Receives offline AlarmManager reminder broadcasts, posts a localized notification,
 * and schedules the next occurrence cleanly.
 */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val kindId = intent.getStringExtra(ReminderNotifications.EXTRA_REMINDER_KIND)
        val prayerName = intent.getStringExtra(ReminderNotifications.EXTRA_PRAYER_NAME)
        val prayerTimeLabel = intent.getStringExtra(ReminderNotifications.EXTRA_PRAYER_TIME_LABEL)
        val leadMinutes = intent.getIntExtra(ReminderNotifications.EXTRA_LEAD_MINUTES, 0)
        val kind = ReminderKind.fromId(kindId) ?: run {
            pendingResult.finish()
            return
        }

        val appContext = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = UserPreferencesDataStore(appContext)
                if (prefs.remindersEnabled.first()) {
                    val language = prefs.appLanguage.first()
                    ReminderNotifications.showNotification(
                        context = appContext,
                        kind = kind,
                        language = language,
                        prayerName = prayerName,
                        prayerTimeLabel = prayerTimeLabel,
                        leadMinutes = leadMinutes
                    )
                }
                ReminderScheduler.rescheduleFromPreferences(appContext, prefs)
                // Also run online-only check opportunistically if connected (rate-limited to 12h)
                runCatching { CloudNotificationChecker.checkWhenOnline(appContext, prefs) }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
