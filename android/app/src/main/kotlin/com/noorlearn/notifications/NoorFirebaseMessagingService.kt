package com.noorlearn.notifications

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.noorlearn.data.local.preferences.UserPreferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Receives instant Firebase Cloud Messaging (FCM) pushes — including when Noor Learn is closed —
 * and renders them with the full-color Noor Learn logo and deep-link navigation.
 */
class NoorFirebaseMessagingService : FirebaseMessagingService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        Log.d("NoorFCM", "Refreshed FCM token received")
        val appContext = applicationContext
        scope.launch {
            runCatching {
                val prefs = UserPreferencesDataStore(appContext)
                prefs.saveFcmToken(token)
                val lang = prefs.appLanguage.first()
                CloudPushManager.syncTopics(appContext, lang, prefs)
            }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val data = message.data
        val title = message.notification?.title ?: data["title"] ?: return
        val body = message.notification?.body ?: data["body"] ?: ""
        val targetRoute = data["target_route"] ?: "dashboard"
        val announcementId = data["id"] ?: message.messageId

        val appContext = applicationContext
        scope.launch {
            val prefs = UserPreferencesDataStore(appContext)
            if (!prefs.remindersEnabled.first()) return@launch
            val lang = prefs.appLanguage.first()
            ReminderNotifications.showAnnouncementNotification(
                context = appContext,
                title = title,
                body = body,
                language = lang,
                targetRoute = targetRoute,
                announcementId = announcementId
            )
            if (!announcementId.isNullOrBlank()) {
                prefs.saveLastSeenAnnouncementId(announcementId)
            }
        }
    }
}
