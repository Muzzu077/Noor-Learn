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
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.net.HttpURLConnection
import java.net.URL

@Serializable
internal data class CloudAnnouncementDto(
    val id: String = "",
    val title: String = "",
    val body: String = "",
    val target_route: String = "dashboard",
    val language_code: String? = null
)

private val announcementJson = Json { ignoreUnknownKeys = true; isLenient = true }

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
        val lang = prefs.appLanguage.first()

        // 1. Check GitHub Releases for a newer APK version
        val updateManager = AppUpdateManager(context.applicationContext)
        val release = updateManager.fetchLatestReleaseMetadata().getOrNull()
        val lastNotified = prefs.lastNotifiedUpdateVersion.first()
        if (release != null && release.versionCode > BuildConfig.VERSION_CODE && release.versionCode > lastNotified) {
            val posted = ReminderNotifications.showUpdateNotification(
                context = context.applicationContext,
                versionName = release.versionName,
                language = lang
            )
            if (posted) {
                prefs.recordNotifiedUpdateVersion(release.versionCode)
            }
        }

        // 2. Check Supabase public cloud_announcements (reaches GitHub APKs even before FCM is enabled)
        val latestAnnouncement = fetchLatestSupabaseAnnouncement(lang.code) ?: return
        val lastSeenId = prefs.lastSeenAnnouncementId.first()
        if (latestAnnouncement.id.isNotBlank() && latestAnnouncement.id != lastSeenId) {
            val posted = ReminderNotifications.showAnnouncementNotification(
                context = context.applicationContext,
                title = latestAnnouncement.title,
                body = latestAnnouncement.body,
                language = lang,
                targetRoute = latestAnnouncement.target_route,
                announcementId = latestAnnouncement.id
            )
            if (posted) {
                prefs.saveLastSeenAnnouncementId(latestAnnouncement.id)
            }
        }
    }

    internal fun pickAnnouncementForLanguage(
        announcements: List<CloudAnnouncementDto>,
        languageCode: String
    ): CloudAnnouncementDto? =
        announcements.firstOrNull { it.language_code.equals(languageCode, ignoreCase = true) }
            ?: announcements.firstOrNull { it.language_code.isNullOrBlank() || it.language_code.equals("all", ignoreCase = true) }
            ?: announcements.firstOrNull()

    private fun fetchLatestSupabaseAnnouncement(languageCode: String): CloudAnnouncementDto? {
        val baseUrl = BuildConfig.SUPABASE_URL.trimEnd('/')
        val apiKey = BuildConfig.SUPABASE_KEY
        if (baseUrl.isBlank() || apiKey.isBlank()) return null
        return runCatching {
            val url = URL("$baseUrl/rest/v1/cloud_announcements?published=eq.true&select=id,title,body,target_route,language_code&order=created_at.desc&limit=5")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 8_000
                readTimeout = 10_000
                setRequestProperty("apikey", apiKey)
                setRequestProperty("Authorization", "Bearer $apiKey")
                setRequestProperty("Accept", "application/json")
            }
            try {
                if (conn.responseCode !in 200..299) return@runCatching null
                val raw = conn.inputStream.bufferedReader().use { it.readText() }
                val items = announcementJson.decodeFromString<List<CloudAnnouncementDto>>(raw)
                pickAnnouncementForLanguage(items, languageCode)
            } finally {
                conn.disconnect()
            }
        }.getOrNull()
    }
}
