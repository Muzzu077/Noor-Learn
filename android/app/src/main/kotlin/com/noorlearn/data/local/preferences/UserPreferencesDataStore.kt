package com.noorlearn.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.noorlearn.domain.model.AppLanguage
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

@Singleton
class UserPreferencesDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        val ROLE_MODE = stringPreferencesKey("role_mode")
        val LANGUAGE = stringPreferencesKey("language")
        val STREAK_COUNT = intPreferencesKey("streak_count")
        val LAST_ACTIVE_DATE = longPreferencesKey("last_active_date")
        val USER_NAME = stringPreferencesKey("user_name")
        val SURAHS_READ = intPreferencesKey("surahs_read")
        val BOOKMARKS_COUNT = intPreferencesKey("bookmarks_count")
        val STUDY_MINUTES = intPreferencesKey("study_minutes")

        // Onboarding Preferences
        val LEARNING_LEVEL = stringPreferencesKey("learning_level")
        val PRIMARY_GOAL = stringPreferencesKey("primary_goal")
        val DAILY_COMMITMENT = stringPreferencesKey("daily_commitment")

        // Phase 1: Empathy-first Heart State & Spiritual Baseline
        val USER_HEART_STATE = stringPreferencesKey("user_heart_state")
        val USER_STRUGGLE_TAGS = stringPreferencesKey("user_struggle_tags")
        val FAITH_BASELINE = stringPreferencesKey("faith_baseline")
        val LAST_MOOD_CHECKIN_DAY = stringPreferencesKey("last_mood_checkin_day")

        // Phase 2: Salah Check-In, Gentle Pause, Habit Shield & Cumulative Noor XP
        val DAILY_PRAYERS_COMPLETED = stringPreferencesKey("daily_prayers_completed")
        val GENTLE_PAUSE_ENABLED = booleanPreferencesKey("gentle_pause_enabled")
        val ACTIVE_HABIT_IDS = stringPreferencesKey("active_habit_ids")
        val HABIT_CLEAN_START_MS = longPreferencesKey("habit_clean_start_ms")
        val TOTAL_NOOR_XP = intPreferencesKey("total_noor_xp")
        val DARK_THEME_ENABLED = booleanPreferencesKey("dark_theme_enabled")

        // Offline Local Reminders & Notifications (works without Firebase / Play Services)
        val REMINDERS_ENABLED = booleanPreferencesKey("reminders_enabled")
        val QURAN_REMINDER_ENABLED = booleanPreferencesKey("quran_reminder_enabled")
        val HEART_CHECKIN_REMINDER_ENABLED = booleanPreferencesKey("heart_checkin_reminder_enabled")
        val EVENING_REFLECTION_REMINDER_ENABLED = booleanPreferencesKey("evening_reflection_reminder_enabled")
        val PRAYER_REMINDERS_ENABLED = booleanPreferencesKey("prayer_reminders_enabled")
        val QURAN_REMINDER_HOUR = intPreferencesKey("quran_reminder_hour")
        val QURAN_REMINDER_MINUTE = intPreferencesKey("quran_reminder_minute")
        val NOTIFICATION_PROMPT_SHOWN = booleanPreferencesKey("notification_prompt_shown")

        // Streak Tracking
        val LONGEST_STREAK = intPreferencesKey("longest_streak")

        // Auth
        val USER_ID = stringPreferencesKey("user_id")

        // Local bookmarks (comma-separated ayah IDs)
        val BOOKMARKED_AYAH_IDS = stringPreferencesKey("bookmarked_ayah_ids")

        // Daily Journey Progress
        val DAILY_JOURNEY_DAY = intPreferencesKey("daily_journey_day")
        val DAILY_JOURNEY_TASKS_COMPLETED = stringPreferencesKey("daily_journey_tasks_completed")

        // Vocabulary Builder & Spaced Repetition (SRS)
        val MASTERED_VOCAB_IDS = stringPreferencesKey("mastered_vocab_ids")
        val VOCAB_REVIEW_STATES = stringPreferencesKey("vocab_review_states") // wordId:nextDueEpochDay:intervalDays

        internal fun currentEpochDayUtc(): Long = System.currentTimeMillis() / 86_400_000L

        internal fun computeNextSrsState(
            currentIntervalDays: Int,
            todayEpochDay: Long,
            remembered: Boolean
        ): Pair<Long, Int> {
            val nextInterval = if (!remembered) {
                1
            } else {
                when {
                    currentIntervalDays <= 0 -> 1
                    currentIntervalDays == 1 -> 3
                    currentIntervalDays < 7 -> 7
                    currentIntervalDays < 14 -> 14
                    else -> 30
                }
            }
            return (todayEpochDay + nextInterval) to nextInterval
        }

        internal fun parseVocabReviewMap(raw: String): Map<Int, Pair<Long, Int>> {
            if (raw.isBlank()) return emptyMap()
            return raw.split(",").mapNotNull { entry ->
                val parts = entry.split(":")
                if (parts.size != 3) return@mapNotNull null
                val id = parts[0].toIntOrNull() ?: return@mapNotNull null
                val dueDay = parts[1].toLongOrNull() ?: return@mapNotNull null
                val interval = parts[2].toIntOrNull() ?: return@mapNotNull null
                id to (dueDay to interval)
            }.toMap()
        }

        // Daily reset tracking — stores the date string of last journey reset (e.g. "2026-06-26")
        val LAST_JOURNEY_DATE = stringPreferencesKey("last_journey_date")

        // Last Read Quran tracking
        val LAST_READ_SURAH_ID = intPreferencesKey("last_read_surah_id")
        val LAST_READ_SURAH_NAME = stringPreferencesKey("last_read_surah_name")
        val LAST_READ_AYAH_NUMBER = intPreferencesKey("last_read_ayah_number")

        // Tools & Prayer Calculation Preferences
        val TASBEEH_COUNT = intPreferencesKey("tasbeeh_count")
        val USER_LATITUDE = doublePreferencesKey("user_latitude")
        val USER_LONGITUDE = doublePreferencesKey("user_longitude")
        val USER_CITY = stringPreferencesKey("user_city")
        val PRAYER_METHOD = stringPreferencesKey("prayer_method")
        val PRAYER_ASR_HANAFI = booleanPreferencesKey("prayer_asr_hanafi")
        val PRAYER_OFFSETS = stringPreferencesKey("prayer_offsets")
        val PRAYER_OVERRIDES = stringPreferencesKey("prayer_overrides")
        val PRAYER_REMINDER_LEAD_MINUTES = intPreferencesKey("prayer_reminder_lead_minutes")
        val LAST_CLOUD_NOTIFY_CHECK_MS = longPreferencesKey("last_cloud_notify_check_ms")
        val LAST_NOTIFIED_UPDATE_VERSION = intPreferencesKey("last_notified_update_version")
        val FCM_TOKEN = stringPreferencesKey("fcm_token")
        val LAST_FCM_TOPIC_LANGUAGE = stringPreferencesKey("last_fcm_topic_language")
        val LAST_SEEN_ANNOUNCEMENT_ID = stringPreferencesKey("last_seen_announcement_id")

        // Calendar-day streak & unique visited Surahs tracking
        val LAST_ACTIVE_DAY = stringPreferencesKey("last_active_day")
        val VISITED_SURAH_IDS = stringPreferencesKey("visited_surah_ids")

        // Noorani Qaida progress tracking
        val COMPLETED_QAIDA_CHAPTERS = stringPreferencesKey("completed_qaida_chapters")
        val LAST_QAIDA_CHAPTER = intPreferencesKey("last_qaida_chapter")

        // New-user interactive walkthrough tour & onboarding gate
        val HAS_COMPLETED_APP_TOUR = booleanPreferencesKey("has_completed_app_tour")
        val HAS_COMPLETED_ONBOARDING = booleanPreferencesKey("has_completed_onboarding")
        val APP_LANGUAGE = stringPreferencesKey("app_language")

        internal fun computeNextStreakState(
            lastActiveDay: String?,
            todayDay: String,
            yesterdayDay: String,
            currentStreak: Int,
            longestStreak: Int
        ): Triple<Int, Int, String> {
            return when {
                lastActiveDay.isNullOrBlank() -> {
                    val newCurrent = maxOf(currentStreak, 1)
                    Triple(newCurrent, maxOf(longestStreak, newCurrent), todayDay)
                }
                lastActiveDay == todayDay -> {
                    val safeCurrent = maxOf(currentStreak, 1)
                    Triple(safeCurrent, maxOf(longestStreak, safeCurrent), todayDay)
                }
                lastActiveDay == yesterdayDay -> {
                    val newStreak = currentStreak + 1
                    Triple(newStreak, maxOf(longestStreak, newStreak), todayDay)
                }
                else -> {
                    Triple(1, maxOf(longestStreak, 1), todayDay)
                }
            }
        }
    }

    val roleMode: Flow<String> = context.dataStore.data.map { it[ROLE_MODE] ?: "adult" }
    val language: Flow<String> = context.dataStore.data.map { it[LANGUAGE] ?: "en" }
    val streakCount: Flow<Int> = context.dataStore.data.map { it[STREAK_COUNT] ?: 0 }
    val lastActiveDate: Flow<Long> = context.dataStore.data.map { it[LAST_ACTIVE_DATE] ?: 0L }
    val userName: Flow<String> = context.dataStore.data.map { it[USER_NAME] ?: "Learner" }
    val surahsRead: Flow<Int> = context.dataStore.data.map { it[SURAHS_READ] ?: 0 }
    val bookmarksCount: Flow<Int> = context.dataStore.data.map { it[BOOKMARKS_COUNT] ?: 0 }
    val studyMinutes: Flow<Int> = context.dataStore.data.map { it[STUDY_MINUTES] ?: 0 }

    val userId: Flow<String?> = context.dataStore.data.map { it[USER_ID] }
    val learningLevel: Flow<String?> = context.dataStore.data.map { it[LEARNING_LEVEL] }
    val primaryGoal: Flow<String?> = context.dataStore.data.map { it[PRIMARY_GOAL] }
    val dailyCommitment: Flow<String?> = context.dataStore.data.map { it[DAILY_COMMITMENT] }
    val longestStreak: Flow<Int> = context.dataStore.data.map { it[LONGEST_STREAK] ?: 0 }

    val userHeartState: Flow<String?> = context.dataStore.data.map { it[USER_HEART_STATE] }
    val userStruggleTags: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        val raw = prefs[USER_STRUGGLE_TAGS] ?: ""
        if (raw.isBlank()) emptySet()
        else raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
    }
    val faithBaseline: Flow<String?> = context.dataStore.data.map { it[FAITH_BASELINE] }
    val lastMoodCheckinDay: Flow<String?> = context.dataStore.data.map { it[LAST_MOOD_CHECKIN_DAY] }

    val dailyPrayersCompleted: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        val raw = prefs[DAILY_PRAYERS_COMPLETED] ?: ""
        if (raw.isBlank()) emptySet()
        else raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
    }
    val gentlePauseEnabled: Flow<Boolean> = context.dataStore.data.map { it[GENTLE_PAUSE_ENABLED] ?: false }
    val activeHabitIds: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        val raw = prefs[ACTIVE_HABIT_IDS] ?: ""
        if (raw.isBlank()) setOf("protect_eyes")
        else raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toSet()
    }
    val habitCleanStartMs: Flow<Long> = context.dataStore.data.map { it[HABIT_CLEAN_START_MS] ?: 0L }
    val totalNoorXp: Flow<Int> = context.dataStore.data.map { it[TOTAL_NOOR_XP] ?: 200 }
    val darkThemeEnabled: Flow<Boolean> = context.dataStore.data.map { it[DARK_THEME_ENABLED] ?: false }

    val remindersEnabled: Flow<Boolean> = context.dataStore.data.map { it[REMINDERS_ENABLED] ?: true }
    val quranReminderEnabled: Flow<Boolean> = context.dataStore.data.map { it[QURAN_REMINDER_ENABLED] ?: true }
    val heartCheckinReminderEnabled: Flow<Boolean> = context.dataStore.data.map { it[HEART_CHECKIN_REMINDER_ENABLED] ?: true }
    val eveningReflectionReminderEnabled: Flow<Boolean> = context.dataStore.data.map { it[EVENING_REFLECTION_REMINDER_ENABLED] ?: true }
    val prayerRemindersEnabled: Flow<Boolean> = context.dataStore.data.map { it[PRAYER_REMINDERS_ENABLED] ?: true }
    val quranReminderHour: Flow<Int> = context.dataStore.data.map { (it[QURAN_REMINDER_HOUR] ?: 8).coerceIn(0, 23) }
    val quranReminderMinute: Flow<Int> = context.dataStore.data.map { (it[QURAN_REMINDER_MINUTE] ?: 0).coerceIn(0, 59) }
    val notificationPromptShown: Flow<Boolean> = context.dataStore.data.map { it[NOTIFICATION_PROMPT_SHOWN] ?: false }

    val dailyJourneyDay: Flow<Int> = context.dataStore.data.map { it[DAILY_JOURNEY_DAY] ?: 1 }
    val dailyJourneyTasksCompleted: Flow<Set<String>> = context.dataStore.data.map { prefs ->
        val raw = prefs[DAILY_JOURNEY_TASKS_COMPLETED] ?: ""
        if (raw.isBlank()) emptySet()
        else raw.split(",").toSet()
    }

    val masteredVocabIds: Flow<Set<Int>> = context.dataStore.data.map { prefs ->
        val raw = prefs[MASTERED_VOCAB_IDS] ?: ""
        if (raw.isBlank()) emptySet()
        else raw.split(",").mapNotNull { it.toIntOrNull() }.toSet()
    }

    val vocabReviewStates: Flow<Map<Int, Pair<Long, Int>>> = context.dataStore.data.map { prefs ->
        parseVocabReviewMap(prefs[VOCAB_REVIEW_STATES] ?: "")
    }

    val lastReadSurahId: Flow<Int?> = context.dataStore.data.map { it[LAST_READ_SURAH_ID] }
    val lastReadSurahName: Flow<String?> = context.dataStore.data.map { it[LAST_READ_SURAH_NAME] }
    val lastReadAyahNumber: Flow<Int?> = context.dataStore.data.map { it[LAST_READ_AYAH_NUMBER] }

    val completedQaidaChapters: Flow<Set<Int>> = context.dataStore.data.map { prefs ->
        val raw = prefs[COMPLETED_QAIDA_CHAPTERS] ?: ""
        if (raw.isBlank()) emptySet()
        else raw.split(",").mapNotNull { it.toIntOrNull() }.toSet()
    }
    val lastQaidaChapter: Flow<Int> = context.dataStore.data.map { it[LAST_QAIDA_CHAPTER] ?: 1 }

    val hasCompletedAppTour: Flow<Boolean> = context.dataStore.data.map { it[HAS_COMPLETED_APP_TOUR] ?: false }
    val hasCompletedOnboarding: Flow<Boolean> = context.dataStore.data.map { it[HAS_COMPLETED_ONBOARDING] ?: false }
    val appLanguage: Flow<AppLanguage> = context.dataStore.data.map { AppLanguage.fromCode(it[APP_LANGUAGE]) }

    suspend fun setAppTourCompleted(completed: Boolean) {
        context.dataStore.edit { it[HAS_COMPLETED_APP_TOUR] = completed }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[HAS_COMPLETED_ONBOARDING] = completed }
    }

    suspend fun saveAppLanguage(language: AppLanguage) {
        context.dataStore.edit { it[APP_LANGUAGE] = language.code }
    }

    val tasbeehCount: Flow<Int> = context.dataStore.data.map { it[TASBEEH_COUNT] ?: 0 }
    val savedLocation: Flow<Triple<Double, Double, String>?> = context.dataStore.data.map { prefs ->
        val lat = prefs[USER_LATITUDE]
        val lon = prefs[USER_LONGITUDE]
        if (lat != null && lon != null) {
            Triple(lat, lon, prefs[USER_CITY] ?: "Live GPS")
        } else {
            null
        }
    }
    val prayerMethod: Flow<String> = context.dataStore.data.map { it[PRAYER_METHOD] ?: "MWL" }
    val prayerAsrHanafi: Flow<Boolean> = context.dataStore.data.map { it[PRAYER_ASR_HANAFI] ?: false }
    val prayerOffsetsRaw: Flow<String> = context.dataStore.data.map { it[PRAYER_OFFSETS] ?: "" }
    val prayerOverridesRaw: Flow<String> = context.dataStore.data.map { it[PRAYER_OVERRIDES] ?: "" }
    val prayerReminderLeadMinutes: Flow<Int> = context.dataStore.data.map { (it[PRAYER_REMINDER_LEAD_MINUTES] ?: 0).coerceIn(0, 30) }
    val lastCloudNotifyCheckMs: Flow<Long> = context.dataStore.data.map { it[LAST_CLOUD_NOTIFY_CHECK_MS] ?: 0L }
    val lastNotifiedUpdateVersion: Flow<Int> = context.dataStore.data.map { it[LAST_NOTIFIED_UPDATE_VERSION] ?: 0 }
    val fcmToken: Flow<String?> = context.dataStore.data.map { it[FCM_TOKEN] }
    val lastFcmTopicLanguage: Flow<String?> = context.dataStore.data.map { it[LAST_FCM_TOPIC_LANGUAGE] }
    val lastSeenAnnouncementId: Flow<String?> = context.dataStore.data.map { it[LAST_SEEN_ANNOUNCEMENT_ID] }

    suspend fun saveTasbeehCount(count: Int) {
        context.dataStore.edit { it[TASBEEH_COUNT] = count.coerceAtLeast(0) }
    }

    suspend fun saveLocation(latitude: Double, longitude: Double, cityLabel: String) {
        context.dataStore.edit {
            it[USER_LATITUDE] = latitude
            it[USER_LONGITUDE] = longitude
            it[USER_CITY] = cityLabel
        }
    }

    suspend fun savePrayerSettings(method: String, isHanafiAsr: Boolean) {
        context.dataStore.edit {
            it[PRAYER_METHOD] = method
            it[PRAYER_ASR_HANAFI] = isHanafiAsr
        }
    }

    suspend fun savePrayerCustomizations(
        offsetsRaw: String,
        overridesRaw: String,
        leadMinutes: Int
    ) {
        context.dataStore.edit {
            it[PRAYER_OFFSETS] = offsetsRaw
            it[PRAYER_OVERRIDES] = overridesRaw
            it[PRAYER_REMINDER_LEAD_MINUTES] = leadMinutes.coerceIn(0, 30)
        }
    }

    suspend fun recordCloudNotifyCheck(timestampMs: Long) {
        context.dataStore.edit { it[LAST_CLOUD_NOTIFY_CHECK_MS] = timestampMs }
    }

    suspend fun recordNotifiedUpdateVersion(versionCode: Int) {
        context.dataStore.edit { it[LAST_NOTIFIED_UPDATE_VERSION] = versionCode }
    }

    suspend fun saveFcmToken(token: String) {
        context.dataStore.edit { it[FCM_TOKEN] = token }
    }

    suspend fun saveLastFcmTopicLanguage(code: String) {
        context.dataStore.edit { it[LAST_FCM_TOPIC_LANGUAGE] = code }
    }

    suspend fun saveLastSeenAnnouncementId(id: String) {
        context.dataStore.edit { it[LAST_SEEN_ANNOUNCEMENT_ID] = id }
    }

    suspend fun recordSurahVisited(surahId: Int) {
        if (surahId <= 0) return
        context.dataStore.edit { prefs ->
            val raw = prefs[VISITED_SURAH_IDS] ?: ""
            val current = if (raw.isBlank()) mutableSetOf()
            else raw.split(",").mapNotNull { it.toIntOrNull() }.toMutableSet()
            if (current.add(surahId)) {
                prefs[VISITED_SURAH_IDS] = current.joinToString(",")
                prefs[SURAHS_READ] = current.size
            }
        }
    }

    suspend fun saveLastRead(surahId: Int, surahName: String, ayahNumber: Int) {
        context.dataStore.edit { prefs ->
            prefs[LAST_READ_SURAH_ID] = surahId
            prefs[LAST_READ_SURAH_NAME] = surahName
            prefs[LAST_READ_AYAH_NUMBER] = ayahNumber
        }
    }

    suspend fun toggleVocabMastery(vocabId: Int): Boolean {
        var isMastered = false
        context.dataStore.edit { prefs ->
            val raw = prefs[MASTERED_VOCAB_IDS] ?: ""
            val current = if (raw.isBlank()) mutableSetOf()
            else raw.split(",").mapNotNull { it.toIntOrNull() }.toMutableSet()

            if (current.contains(vocabId)) {
                current.remove(vocabId)
                isMastered = false
            } else {
                current.add(vocabId)
                isMastered = true
            }
            prefs[MASTERED_VOCAB_IDS] = current.joinToString(",")
        }
        return isMastered
    }

    suspend fun recordVocabReview(
        vocabId: Int,
        remembered: Boolean,
        todayEpochDay: Long = currentEpochDayUtc()
    ) {
        context.dataStore.edit { prefs ->
            val currentMap = parseVocabReviewMap(prefs[VOCAB_REVIEW_STATES] ?: "").toMutableMap()
            val prevInterval = currentMap[vocabId]?.second ?: 0
            currentMap[vocabId] = computeNextSrsState(prevInterval, todayEpochDay, remembered)
            prefs[VOCAB_REVIEW_STATES] = currentMap.entries.joinToString(",") { (id, state) ->
                "$id:${state.first}:${state.second}"
            }

            val rawMastered = prefs[MASTERED_VOCAB_IDS] ?: ""
            val masteredSet = if (rawMastered.isBlank()) mutableSetOf()
            else rawMastered.split(",").mapNotNull { it.toIntOrNull() }.toMutableSet()
            if (remembered) {
                masteredSet.add(vocabId)
            } else {
                masteredSet.remove(vocabId)
            }
            prefs[MASTERED_VOCAB_IDS] = masteredSet.sorted().joinToString(",")
        }
    }

    suspend fun saveLastQaidaChapter(chapterNumber: Int) {
        if (chapterNumber <= 0) return
        context.dataStore.edit { it[LAST_QAIDA_CHAPTER] = chapterNumber }
    }

    suspend fun markQaidaChapterCompleted(chapterNumber: Int) {
        if (chapterNumber <= 0) return
        context.dataStore.edit { prefs ->
            val raw = prefs[COMPLETED_QAIDA_CHAPTERS] ?: ""
            val current = if (raw.isBlank()) mutableSetOf()
            else raw.split(",").mapNotNull { it.toIntOrNull() }.toMutableSet()
            current.add(chapterNumber)
            prefs[COMPLETED_QAIDA_CHAPTERS] = current.sorted().joinToString(",")
        }
    }

    suspend fun toggleQaidaChapterCompleted(chapterNumber: Int): Boolean {
        if (chapterNumber <= 0) return false
        var isCompleted = false
        context.dataStore.edit { prefs ->
            val raw = prefs[COMPLETED_QAIDA_CHAPTERS] ?: ""
            val current = if (raw.isBlank()) mutableSetOf()
            else raw.split(",").mapNotNull { it.toIntOrNull() }.toMutableSet()
            if (current.contains(chapterNumber)) {
                current.remove(chapterNumber)
                isCompleted = false
            } else {
                current.add(chapterNumber)
                isCompleted = true
            }
            prefs[COMPLETED_QAIDA_CHAPTERS] = current.sorted().joinToString(",")
        }
        return isCompleted
    }

    suspend fun saveDailyJourneyDay(day: Int) {
        context.dataStore.edit {
            it[DAILY_JOURNEY_DAY] = day
            it[DAILY_JOURNEY_TASKS_COMPLETED] = "" // Reset task checklist on new day
        }
    }

    suspend fun toggleDailyJourneyTask(taskId: String): Boolean {
        var isCompleted = false
        context.dataStore.edit { prefs ->
            val raw = prefs[DAILY_JOURNEY_TASKS_COMPLETED] ?: ""
            val current = if (raw.isBlank()) mutableSetOf()
            else raw.split(",").toMutableSet()

            if (current.contains(taskId)) {
                current.remove(taskId)
                isCompleted = false
            } else {
                current.add(taskId)
                isCompleted = true
            }
            prefs[DAILY_JOURNEY_TASKS_COMPLETED] = current.joinToString(",")
        }
        return isCompleted
    }

    suspend fun completeDailyJourneyTask(taskId: String) {
        context.dataStore.edit { prefs ->
            val raw = prefs[DAILY_JOURNEY_TASKS_COMPLETED] ?: ""
            val current = if (raw.isBlank()) mutableSetOf()
            else raw.split(",").toMutableSet()

            if (!current.contains(taskId)) {
                current.add(taskId)
                prefs[DAILY_JOURNEY_TASKS_COMPLETED] = current.joinToString(",")
                prefs[TOTAL_NOOR_XP] = (prefs[TOTAL_NOOR_XP] ?: 200) + 10
            }
        }
    }

    suspend fun toggleDailyPrayer(prayerName: String): Boolean {
        var isCompleted = false
        context.dataStore.edit { prefs ->
            val raw = prefs[DAILY_PRAYERS_COMPLETED] ?: ""
            val current = if (raw.isBlank()) mutableSetOf()
            else raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toMutableSet()

            if (current.contains(prayerName)) {
                current.remove(prayerName)
                isCompleted = false
            } else {
                current.add(prayerName)
                isCompleted = true
                prefs[TOTAL_NOOR_XP] = (prefs[TOTAL_NOOR_XP] ?: 200) + 5
            }
            prefs[DAILY_PRAYERS_COMPLETED] = current.sorted().joinToString(",")
        }
        return isCompleted
    }

    suspend fun setGentlePauseEnabled(enabled: Boolean) {
        context.dataStore.edit { it[GENTLE_PAUSE_ENABLED] = enabled }
    }

    suspend fun toggleActiveHabit(habitId: String) {
        context.dataStore.edit { prefs ->
            val raw = prefs[ACTIVE_HABIT_IDS] ?: "protect_eyes"
            val current = if (raw.isBlank()) mutableSetOf()
            else raw.split(",").map { it.trim() }.filter { it.isNotEmpty() }.toMutableSet()
            if (current.contains(habitId)) {
                current.remove(habitId)
            } else if (current.size < 3) {
                current.add(habitId)
            }
            prefs[ACTIVE_HABIT_IDS] = current.joinToString(",")
            if ((prefs[HABIT_CLEAN_START_MS] ?: 0L) <= 0L) {
                prefs[HABIT_CLEAN_START_MS] = System.currentTimeMillis()
            }
        }
    }

    suspend fun resetHabitCleanTimer(nowMs: Long = System.currentTimeMillis()) {
        context.dataStore.edit { prefs ->
            prefs[HABIT_CLEAN_START_MS] = nowMs
        }
    }

    suspend fun ensureHabitTimerStarted(nowMs: Long = System.currentTimeMillis()) {
        context.dataStore.edit { prefs ->
            if ((prefs[HABIT_CLEAN_START_MS] ?: 0L) <= 0L) {
                prefs[HABIT_CLEAN_START_MS] = nowMs
            }
        }
    }

    suspend fun addNoorXp(points: Int) {
        if (points <= 0) return
        context.dataStore.edit { prefs ->
            prefs[TOTAL_NOOR_XP] = (prefs[TOTAL_NOOR_XP] ?: 200) + points
        }
    }

    suspend fun setDarkThemeEnabled(enabled: Boolean) {
        context.dataStore.edit { it[DARK_THEME_ENABLED] = enabled }
    }

    suspend fun setRemindersEnabled(enabled: Boolean) {
        context.dataStore.edit { it[REMINDERS_ENABLED] = enabled }
    }

    suspend fun setQuranReminderEnabled(enabled: Boolean) {
        context.dataStore.edit { it[QURAN_REMINDER_ENABLED] = enabled }
    }

    suspend fun setHeartCheckinReminderEnabled(enabled: Boolean) {
        context.dataStore.edit { it[HEART_CHECKIN_REMINDER_ENABLED] = enabled }
    }

    suspend fun setEveningReflectionReminderEnabled(enabled: Boolean) {
        context.dataStore.edit { it[EVENING_REFLECTION_REMINDER_ENABLED] = enabled }
    }

    suspend fun setPrayerRemindersEnabled(enabled: Boolean) {
        context.dataStore.edit { it[PRAYER_REMINDERS_ENABLED] = enabled }
    }

    suspend fun setQuranReminderTime(hour: Int, minute: Int) {
        context.dataStore.edit {
            it[QURAN_REMINDER_HOUR] = hour.coerceIn(0, 23)
            it[QURAN_REMINDER_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setNotificationPromptShown(shown: Boolean) {
        context.dataStore.edit { it[NOTIFICATION_PROMPT_SHOWN] = shown }
    }

    /** Clears only active account session identifiers on sign-out while preserving offline study data & language. */
    suspend fun clearSessionOnly() {
        context.dataStore.edit { prefs ->
            prefs.remove(USER_ID)
            prefs.remove(USER_NAME)
        }
    }

    /**
     * Checks if today is a new day compared to when tasks were last reset.
     * If so, clears the completed tasks list for a fresh daily journey.
     * Should be called on every app launch / ViewModel init.
     */
    suspend fun checkAndResetDailyTasks(todayDate: String) {
        context.dataStore.edit { prefs ->
            val lastDate = prefs[LAST_JOURNEY_DATE] ?: ""
            if (lastDate != todayDate) {
                // New day — reset daily journey tasks and daily prayer checkboxes (never XP or clean timer!)
                prefs[DAILY_JOURNEY_TASKS_COMPLETED] = ""
                prefs[DAILY_PRAYERS_COMPLETED] = ""
                prefs[LAST_JOURNEY_DATE] = todayDate
            }
        }
    }

    suspend fun saveOnboardingPreferences(level: String, goal: String, commitment: String) {
        context.dataStore.edit {
            it[LEARNING_LEVEL] = level
            it[PRIMARY_GOAL] = goal
            it[DAILY_COMMITMENT] = commitment
            it[HAS_COMPLETED_ONBOARDING] = true
        }
    }

    suspend fun saveEmpathyOnboarding(
        heartState: String,
        struggleTags: Set<String>,
        faithBaseline: String,
        level: String,
        goal: String,
        commitment: String
    ) {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().time)
        context.dataStore.edit {
            it[USER_HEART_STATE] = heartState
            it[USER_STRUGGLE_TAGS] = struggleTags.filter { tag -> tag.isNotBlank() }.sorted().joinToString(",")
            it[FAITH_BASELINE] = faithBaseline
            it[LAST_MOOD_CHECKIN_DAY] = today
            it[LEARNING_LEVEL] = level
            it[PRIMARY_GOAL] = goal
            it[DAILY_COMMITMENT] = commitment
            it[HAS_COMPLETED_ONBOARDING] = true
        }
    }

    suspend fun saveHeartState(heartState: String) {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().time)
        context.dataStore.edit {
            it[USER_HEART_STATE] = heartState
            it[LAST_MOOD_CHECKIN_DAY] = today
        }
    }

    suspend fun saveRoleMode(mode: String) {
        context.dataStore.edit { it[ROLE_MODE] = mode }
    }

    suspend fun saveUserName(name: String) {
        context.dataStore.edit { it[USER_NAME] = name }
    }

    suspend fun saveUserId(id: String) {
        context.dataStore.edit { it[USER_ID] = id }
    }

    suspend fun updateStreak() {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val cal = Calendar.getInstance()
        val todayDay = formatter.format(cal.time)
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val yesterdayDay = formatter.format(cal.time)

        context.dataStore.edit { preferences ->
            val (newStreak, newLongest, recordedDay) = computeNextStreakState(
                lastActiveDay = preferences[LAST_ACTIVE_DAY],
                todayDay = todayDay,
                yesterdayDay = yesterdayDay,
                currentStreak = preferences[STREAK_COUNT] ?: 0,
                longestStreak = preferences[LONGEST_STREAK] ?: 0
            )
            preferences[STREAK_COUNT] = newStreak
            preferences[LONGEST_STREAK] = newLongest
            preferences[LAST_ACTIVE_DAY] = recordedDay
            preferences[LAST_ACTIVE_DATE] = System.currentTimeMillis()
        }
    }

    suspend fun incrementSurahsRead() {
        context.dataStore.edit {
            val current = it[SURAHS_READ] ?: 0
            it[SURAHS_READ] = current + 1
        }
    }

    suspend fun addStudyMinutes(minutes: Int) {
        context.dataStore.edit {
            val current = it[STUDY_MINUTES] ?: 0
            it[STUDY_MINUTES] = current + minutes
        }
    }

    // Local bookmark helpers
    val bookmarkedAyahIds: Flow<Set<Int>> = context.dataStore.data.map { prefs ->
        val raw = prefs[BOOKMARKED_AYAH_IDS] ?: ""
        if (raw.isBlank()) emptySet()
        else raw.split(",").mapNotNull { it.toIntOrNull() }.toSet()
    }

    suspend fun toggleLocalBookmark(ayahId: Int): Boolean {
        var isNowBookmarked = false
        context.dataStore.edit { prefs ->
            val raw = prefs[BOOKMARKED_AYAH_IDS] ?: ""
            val current = if (raw.isBlank()) mutableSetOf()
            else raw.split(",").mapNotNull { it.toIntOrNull() }.toMutableSet()

            if (current.contains(ayahId)) {
                current.remove(ayahId)
                isNowBookmarked = false
            } else {
                current.add(ayahId)
                isNowBookmarked = true
            }
            prefs[BOOKMARKED_AYAH_IDS] = current.joinToString(",")
            prefs[BOOKMARKS_COUNT] = current.size
        }
        return isNowBookmarked
    }

    suspend fun mergeRemoteBookmarks(remoteIds: Set<Int>) {
        if (remoteIds.isEmpty()) return
        context.dataStore.edit { prefs ->
            val raw = prefs[BOOKMARKED_AYAH_IDS] ?: ""
            val current = if (raw.isBlank()) mutableSetOf()
            else raw.split(",").mapNotNull { it.toIntOrNull() }.toMutableSet()
            current.addAll(remoteIds)
            prefs[BOOKMARKED_AYAH_IDS] = current.joinToString(",")
            prefs[BOOKMARKS_COUNT] = current.size
        }
    }

    suspend fun restoreCloudProfile(
        name: String?,
        level: String?,
        goal: String?,
        commitment: String?,
        streakDays: Int?,
        surahsReadCount: Int?,
        studyMinutesCount: Int?
    ) {
        context.dataStore.edit { prefs ->
            if (!name.isNullOrBlank()) prefs[USER_NAME] = name
            if (!level.isNullOrBlank()) prefs[LEARNING_LEVEL] = level
            if (!goal.isNullOrBlank()) prefs[PRIMARY_GOAL] = goal
            if (!commitment.isNullOrBlank()) prefs[DAILY_COMMITMENT] = commitment
            if (!level.isNullOrBlank() || !goal.isNullOrBlank()) {
                prefs[HAS_COMPLETED_ONBOARDING] = true
            }
            if (streakDays != null && streakDays > (prefs[STREAK_COUNT] ?: 0)) {
                prefs[STREAK_COUNT] = streakDays
            }
            if (surahsReadCount != null && surahsReadCount > (prefs[SURAHS_READ] ?: 0)) {
                prefs[SURAHS_READ] = surahsReadCount
            }
            if (studyMinutesCount != null && studyMinutesCount > (prefs[STUDY_MINUTES] ?: 0)) {
                prefs[STUDY_MINUTES] = studyMinutesCount
            }
        }
    }

    /** Clears all preferences — called on sign-out to prevent stale user data. */
    suspend fun clearAll() {
        context.dataStore.edit { it.clear() }
    }
}
