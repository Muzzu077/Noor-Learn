package com.noorlearn.notifications

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import com.noorlearn.BuildConfig
import com.noorlearn.data.local.preferences.UserPreferencesDataStore
import com.noorlearn.data.update.AppUpdateManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Hybrid online notification helper:
 * Offline reminders (Qur'an, Heart, Evening Reflection, Customized Masjid Prayer Times) run via AlarmManager.
 * Internet-dependent notifications (e.g., new GitHub APK release ready) wait until connectivity is available
 * and fire automatically — rate-limited to once every 12 hours with zero Firebase dependency.
 */
object CloudNotificationChecker {

    internal const val CHECK_INTERVAL_MS = 12L * 60L * 60L * 1000L // 12 hours

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var callbackRegistered = false

    fun shouldRunOnlineCheck(lastCheckMs: Long, nowMs: Long): Boolean =
        lastCheckMs <= 0L || (nowMs - lastCheckMs) >= CHECK_INTERVAL_MS

    fun isOnline(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    fun registerConnectivityWatcher(context: Context) {
        if (callbackRegistered) return
        val appContext = context.applicationContext
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
        runCatching {
            cm.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    scope.launch {
                        runCatching { checkWhenOnline(appContext) }
                    }
                }
            })
            callbackRegistered = true
        }
    }

    suspend fun checkWhenOnline(
        context: Context,
        prefs: UserPreferencesDataStore = UserPreferencesDataStore(context.applicationContext),
        nowMs: Long = System.currentTimeMillis()
    ) {
        if (!prefs.remindersEnabled.first()) return
        val lastCheck = prefs.lastCloudNotifyCheckMs.first()
        if (!shouldRunOnlineCheck(lastCheck, nowMs)) return
        if (!isOnline(context)) return

        prefs.recordCloudNotifyCheck(nowMs)
        val updateManager = AppUpdateManager(context.applicationContext)
        val release = updateManager.fetchLatestReleaseMetadata().getOrNull() ?: return
        val lastNotified = prefs.lastNotifiedUpdateVersion.first()
        if (release.versionCode > BuildConfig.VERSION_CODE && release.versionCode > lastNotified) {
            val lang = prefs.appLanguage.first()
            val posted = ReminderNotifications.showUpdateNotification(
                context = context.applicationContext,
                versionName = release.versionName,
                language = lang
            )
            if (posted) {
                prefs.recordNotifiedUpdateVersion(release.versionCode)
            }
        }
    }
}
