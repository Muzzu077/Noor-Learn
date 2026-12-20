package com.noorlearn.notifications

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import com.noorlearn.data.local.preferences.UserPreferencesDataStore
import com.noorlearn.domain.model.AppLanguage
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.first
import kotlinx.serialization.Serializable

@Serializable
private data class DeviceTokenUpsertDto(
    val user_id: String,
    val fcm_token: String,
    val language_code: String,
    val platform: String = "android"
)

/**
 * Manages optional Firebase Cloud Messaging (FCM) topic subscriptions and Supabase token sync.
 * Always checks [isFcmConfigured] first so builds without `google-services.json` run safely with zero crashes.
 */
object CloudPushManager {

    private const val TAG = "CloudPushManager"
    const val TOPIC_ALL = "noor_all"

    fun topicForLanguage(language: AppLanguage): String = "noor_${language.code}"

    fun isFcmConfigured(context: Context): Boolean =
        runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)

    suspend fun syncTopics(
        context: Context,
        language: AppLanguage,
        prefs: UserPreferencesDataStore = UserPreferencesDataStore(context.applicationContext)
    ) {
        if (!isFcmConfigured(context)) return
        runCatching {
            val messaging = FirebaseMessaging.getInstance()
            messaging.subscribeToTopic(TOPIC_ALL)
            val prevLangCode = prefs.lastFcmTopicLanguage.first()
            val newTopic = topicForLanguage(language)
            if (!prevLangCode.isNullOrBlank() && prevLangCode != language.code) {
                messaging.unsubscribeFromTopic("noor_$prevLangCode")
            }
            messaging.subscribeToTopic(newTopic)
            prefs.saveLastFcmTopicLanguage(language.code)
        }.onFailure {
            Log.w(TAG, "FCM topic sync skipped: ${it.message}")
        }
    }

    suspend fun syncTokenToSupabase(
        context: Context,
        supabaseClient: SupabaseClient,
        prefs: UserPreferencesDataStore = UserPreferencesDataStore(context.applicationContext),
        explicitToken: String? = null
    ) {
        if (!isFcmConfigured(context) && explicitToken.isNullOrBlank()) return
        val userId = supabaseClient.auth.currentUserOrNull()?.id ?: return
        val token = explicitToken ?: prefs.fcmToken.first() ?: return
        val lang = prefs.appLanguage.first()
        runCatching {
            supabaseClient.postgrest["device_tokens"].upsert(
                DeviceTokenUpsertDto(
                    user_id = userId,
                    fcm_token = token,
                    language_code = lang.code
                )
            )
        }.onFailure {
            Log.w(TAG, "device_tokens sync skipped: ${it.message}")
        }
    }
}
