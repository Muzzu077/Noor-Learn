package com.noorlearn.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.noorlearn.data.local.PrayerCalculationMethod
import com.noorlearn.data.local.PrayerCustomizations
import com.noorlearn.data.local.PrayerTime
import com.noorlearn.data.local.PrayerTimesHelper
import com.noorlearn.data.local.preferences.UserPreferencesDataStore
import kotlinx.coroutines.flow.first
import java.util.Calendar
import java.util.TimeZone

data class ReminderScheduleConfig(
    val masterEnabled: Boolean,
    val quranEnabled: Boolean,
    val quranHour: Int,
    val quranMinute: Int,
    val heartCheckinEnabled: Boolean,
    val eveningReflectionEnabled: Boolean,
    val prayerRemindersEnabled: Boolean,
    val latitude: Double,
    val longitude: Double,
    val prayerMethodId: String,
    val isHanafiAsr: Boolean,
    val customizations: PrayerCustomizations = PrayerCustomizations()
)

data class ScheduledPrayerAlarm(
    val prayerName: String,
    val prayerTimeLabel: String,
    val leadMinutes: Int,
    val triggerAtMillis: Long,
    val requestCode: Int
)

/**
 * 100% offline AlarmManager scheduler for Noor Learn reminders.
 * Uses `setAndAllowWhileIdle` so it works cleanly in Doze mode across Android 8–15
 * without requiring Google Play Services, Firebase, or Android 14 exact-alarm approval.
 */
object ReminderScheduler {

    const val REQ_QURAN = 1001
    const val REQ_HEART = 1002
    const val REQ_REFLECTION = 1003
    const val REQ_PRAYER_BASE = 2000

    const val HEART_CHECKIN_HOUR = 14
    const val HEART_CHECKIN_MINUTE = 0
    const val EVENING_REFLECTION_HOUR = 20
    const val EVENING_REFLECTION_MINUTE = 30

    private val PRAYER_ORDER = listOf("Fajr", "Dhuhr", "Asr", "Maghrib", "Isha")

    /**
     * Computes the next future wall-clock trigger epoch milliseconds for [hour]:[minute]
     * in [timeZone]. If today's slot is already at or before [nowMillis], moves to tomorrow.
     */
    fun computeNextDailyTriggerMillis(
        nowMillis: Long,
        hour: Int,
        minute: Int,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        val safeHour = hour.coerceIn(0, 23)
        val safeMinute = minute.coerceIn(0, 59)
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, safeHour)
            set(Calendar.MINUTE, safeMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= nowMillis + 5_000L) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        return cal.timeInMillis
    }

    /**
     * Computes the next single upcoming prayer alarm across today/tomorrow so we always
     * have the exact next prayer scheduled and reschedule the following one after it fires.
     */
    fun computeNextPrayerAlarm(
        nowMillis: Long,
        latitude: Double,
        longitude: Double,
        methodId: String,
        isHanafiAsr: Boolean,
        timeZone: TimeZone = TimeZone.getDefault(),
        customizations: PrayerCustomizations = PrayerCustomizations()
    ): ScheduledPrayerAlarm? {
        val method = PrayerCalculationMethod.fromId(methodId)
        val todayCal = Calendar.getInstance(timeZone).apply { timeInMillis = nowMillis }
        val todayTimes = PrayerTimesHelper.getPrayerTimes(
            calendar = todayCal,
            latitude = latitude,
            longitude = longitude,
            method = method,
            isHanafiAsr = isHanafiAsr,
            customizations = customizations
        )
        findFuturePrayerInDay(nowMillis, todayTimes, todayCal, timeZone, customizations.reminderLeadMinutes)?.let { return it }

        val tomorrowCal = (todayCal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }
        val tomorrowTimes = PrayerTimesHelper.getPrayerTimes(
            calendar = tomorrowCal,
            latitude = latitude,
            longitude = longitude,
            method = method,
            isHanafiAsr = isHanafiAsr,
            customizations = customizations
        )
        return findFuturePrayerInDay(nowMillis, tomorrowTimes, tomorrowCal, timeZone, customizations.reminderLeadMinutes)
    }

    private fun findFuturePrayerInDay(
        nowMillis: Long,
        times: List<PrayerTime>,
        dayCal: Calendar,
        timeZone: TimeZone,
        leadMinutes: Int
    ): ScheduledPrayerAlarm? {
        val safeLead = leadMinutes.coerceIn(0, 30)
        // Sort chronologically because a user override could shift a prayer's order slightly
        val ordered = times.sortedBy { it.hour * 60 + it.minute }
        for (prayer in ordered) {
            val cal = Calendar.getInstance(timeZone).apply {
                set(Calendar.YEAR, dayCal.get(Calendar.YEAR))
                set(Calendar.MONTH, dayCal.get(Calendar.MONTH))
                set(Calendar.DAY_OF_MONTH, dayCal.get(Calendar.DAY_OF_MONTH))
                set(Calendar.HOUR_OF_DAY, prayer.hour)
                set(Calendar.MINUTE, prayer.minute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val triggerMillis = cal.timeInMillis - (safeLead * 60_000L)
            if (triggerMillis > nowMillis + 15_000L) {
                val idx = PRAYER_ORDER.indexOf(prayer.name).coerceAtLeast(0) + 1
                return ScheduledPrayerAlarm(
                    prayerName = prayer.name,
                    prayerTimeLabel = prayer.time,
                    leadMinutes = safeLead,
                    triggerAtMillis = triggerMillis,
                    requestCode = REQ_PRAYER_BASE + idx
                )
            }
        }
        return null
    }

    fun rescheduleAll(
        context: Context,
        config: ReminderScheduleConfig,
        nowMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        ReminderNotifications.ensureChannels(context)

        cancelAlarm(context, alarmManager, REQ_QURAN, ReminderKind.QURAN)
        cancelAlarm(context, alarmManager, REQ_HEART, ReminderKind.HEART_CHECKIN)
        cancelAlarm(context, alarmManager, REQ_REFLECTION, ReminderKind.EVENING_REFLECTION)
        PRAYER_ORDER.forEachIndexed { idx, name ->
            cancelAlarm(context, alarmManager, REQ_PRAYER_BASE + idx + 1, ReminderKind.PRAYER, name)
        }

        if (!config.masterEnabled) return

        if (config.quranEnabled) {
            val trigger = computeNextDailyTriggerMillis(
                nowMillis,
                config.quranHour,
                config.quranMinute,
                timeZone
            )
            scheduleAlarm(context, alarmManager, REQ_QURAN, ReminderKind.QURAN, trigger)
        }

        if (config.heartCheckinEnabled) {
            val trigger = computeNextDailyTriggerMillis(
                nowMillis,
                HEART_CHECKIN_HOUR,
                HEART_CHECKIN_MINUTE,
                timeZone
            )
            scheduleAlarm(context, alarmManager, REQ_HEART, ReminderKind.HEART_CHECKIN, trigger)
        }

        if (config.eveningReflectionEnabled) {
            val trigger = computeNextDailyTriggerMillis(
                nowMillis,
                EVENING_REFLECTION_HOUR,
                EVENING_REFLECTION_MINUTE,
                timeZone
            )
            scheduleAlarm(context, alarmManager, REQ_REFLECTION, ReminderKind.EVENING_REFLECTION, trigger)
        }

        if (config.prayerRemindersEnabled) {
            computeNextPrayerAlarm(
                nowMillis = nowMillis,
                latitude = config.latitude,
                longitude = config.longitude,
                methodId = config.prayerMethodId,
                isHanafiAsr = config.isHanafiAsr,
                timeZone = timeZone,
                customizations = config.customizations
            )?.let { next ->
                scheduleAlarm(
                    context = context,
                    alarmManager = alarmManager,
                    requestCode = next.requestCode,
                    kind = ReminderKind.PRAYER,
                    triggerAtMillis = next.triggerAtMillis,
                    prayerName = next.prayerName,
                    prayerTimeLabel = next.prayerTimeLabel,
                    leadMinutes = next.leadMinutes
                )
            }
        }
    }

    fun canScheduleExact(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return false
        return am.canScheduleExactAlarms()
    }

    suspend fun rescheduleFromPreferences(
        context: Context,
        prefs: UserPreferencesDataStore = UserPreferencesDataStore(context.applicationContext)
    ) {
        val location = prefs.savedLocation.first()
        val hasSavedLocation = location != null
        val tz = if (hasSavedLocation) {
            TimeZone.getDefault()
        } else {
            TimeZone.getTimeZone(PrayerTimesHelper.DEFAULT_TIMEZONE_ID)
        }
        val customizations = PrayerCustomizations(
            offsetsMinutes = PrayerCustomizations.parseOffsets(prefs.prayerOffsetsRaw.first()),
            overridesHHMM = PrayerCustomizations.parseOverrides(prefs.prayerOverridesRaw.first()),
            reminderLeadMinutes = prefs.prayerReminderLeadMinutes.first()
        )
        val config = ReminderScheduleConfig(
            masterEnabled = prefs.remindersEnabled.first(),
            quranEnabled = prefs.quranReminderEnabled.first(),
            quranHour = prefs.quranReminderHour.first(),
            quranMinute = prefs.quranReminderMinute.first(),
            heartCheckinEnabled = prefs.heartCheckinReminderEnabled.first(),
            eveningReflectionEnabled = prefs.eveningReflectionReminderEnabled.first(),
            prayerRemindersEnabled = prefs.prayerRemindersEnabled.first(),
            latitude = location?.first ?: PrayerTimesHelper.DEFAULT_LATITUDE,
            longitude = location?.second ?: PrayerTimesHelper.DEFAULT_LONGITUDE,
            prayerMethodId = prefs.prayerMethod.first(),
            isHanafiAsr = prefs.prayerAsrHanafi.first(),
            customizations = customizations
        )
        rescheduleAll(context.applicationContext, config, timeZone = tz)
    }

    private fun buildPendingIntent(
        context: Context,
        requestCode: Int,
        kind: ReminderKind,
        prayerName: String? = null,
        prayerTimeLabel: String? = null,
        leadMinutes: Int = 0
    ): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = "com.noorlearn.ACTION_REMINDER_${kind.id.uppercase()}"
            putExtra(ReminderNotifications.EXTRA_REMINDER_KIND, kind.id)
            if (prayerName != null) {
                putExtra(ReminderNotifications.EXTRA_PRAYER_NAME, prayerName)
            }
            if (prayerTimeLabel != null) {
                putExtra(ReminderNotifications.EXTRA_PRAYER_TIME_LABEL, prayerTimeLabel)
            }
            if (leadMinutes > 0) {
                putExtra(ReminderNotifications.EXTRA_LEAD_MINUTES, leadMinutes)
            }
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun scheduleAlarm(
        context: Context,
        alarmManager: AlarmManager,
        requestCode: Int,
        kind: ReminderKind,
        triggerAtMillis: Long,
        prayerName: String? = null,
        prayerTimeLabel: String? = null,
        leadMinutes: Int = 0
    ) {
        val pi = buildPendingIntent(context, requestCode, kind, prayerName, prayerTimeLabel, leadMinutes)
        runCatching {
            val useExact = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()
            if (useExact) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pi)
            }
        }
    }

    private fun cancelAlarm(
        context: Context,
        alarmManager: AlarmManager,
        requestCode: Int,
        kind: ReminderKind,
        prayerName: String? = null
    ) {
        val pi = buildPendingIntent(context, requestCode, kind, prayerName)
        alarmManager.cancel(pi)
    }
}
