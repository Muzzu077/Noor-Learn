package com.noorlearn.ui.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noorlearn.data.local.dao.ChatDao
import com.noorlearn.data.local.dao.RecitationLogDao
import com.noorlearn.data.local.dao.ReflectionDao
import com.noorlearn.data.local.preferences.UserPreferencesDataStore
import com.noorlearn.data.update.AppUpdateManager
import com.noorlearn.data.update.AppUpdateUiState
import com.noorlearn.domain.model.AppLanguage
import com.noorlearn.domain.repository.AuthRepository
import com.noorlearn.domain.repository.QuranRepository
import com.noorlearn.notifications.ReminderNotifications
import com.noorlearn.notifications.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val userPreferences: UserPreferencesDataStore,
    private val authRepository: AuthRepository,
    private val quranRepository: QuranRepository,
    private val reflectionDao: ReflectionDao,
    private val recitationLogDao: RecitationLogDao,
    private val chatDao: ChatDao,
    private val appUpdateManager: AppUpdateManager,
    private val supabaseClient: SupabaseClient
) : ViewModel() {

    val appLanguage: StateFlow<AppLanguage> = userPreferences.appLanguage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppLanguage.ENGLISH)

    val darkThemeEnabled: StateFlow<Boolean> = userPreferences.darkThemeEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val remindersEnabled: StateFlow<Boolean> = userPreferences.remindersEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val quranReminderEnabled: StateFlow<Boolean> = userPreferences.quranReminderEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val heartCheckinReminderEnabled: StateFlow<Boolean> = userPreferences.heartCheckinReminderEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val eveningReflectionReminderEnabled: StateFlow<Boolean> = userPreferences.eveningReflectionReminderEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val prayerRemindersEnabled: StateFlow<Boolean> = userPreferences.prayerRemindersEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val quranReminderHour: StateFlow<Int> = userPreferences.quranReminderHour
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 8)

    val quranReminderMinute: StateFlow<Int> = userPreferences.quranReminderMinute
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val savedLocation: StateFlow<Triple<Double, Double, String>?> = userPreferences.savedLocation
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val prayerMethod: StateFlow<String> = userPreferences.prayerMethod
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "MWL")

    val prayerAsrHanafi: StateFlow<Boolean> = userPreferences.prayerAsrHanafi
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val prayerOffsetsRaw: StateFlow<String> = userPreferences.prayerOffsetsRaw
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val prayerOverridesRaw: StateFlow<String> = userPreferences.prayerOverridesRaw
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val prayerReminderLeadMinutes: StateFlow<Int> = userPreferences.prayerReminderLeadMinutes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun savePrayerCustomization(
        method: String,
        isHanafiAsr: Boolean,
        offsetsRaw: String,
        overridesRaw: String,
        leadMinutes: Int
    ) {
        viewModelScope.launch {
            userPreferences.savePrayerSettings(method, isHanafiAsr)
            userPreferences.savePrayerCustomizations(offsetsRaw, overridesRaw, leadMinutes)
            ReminderScheduler.rescheduleFromPreferences(context, userPreferences)
            _reminderStatusMessage.value = "Masjid timings saved & prayer alarms updated."
        }
    }

    private val _reminderStatusMessage = MutableStateFlow<String?>(null)
    val reminderStatusMessage: StateFlow<String?> = _reminderStatusMessage.asStateFlow()

    fun setDarkTheme(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.setDarkThemeEnabled(enabled)
        }
    }

    private fun rescheduleReminders() {
        viewModelScope.launch {
            runCatching {
                ReminderScheduler.rescheduleFromPreferences(context, userPreferences)
            }
        }
    }

    fun setRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.setRemindersEnabled(enabled)
            ReminderScheduler.rescheduleFromPreferences(context, userPreferences)
            _reminderStatusMessage.value = if (enabled) {
                "Offline reminders active on this device."
            } else {
                "All reminders paused."
            }
        }
    }

    fun setQuranReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.setQuranReminderEnabled(enabled)
            ReminderScheduler.rescheduleFromPreferences(context, userPreferences)
        }
    }

    fun setHeartCheckinReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.setHeartCheckinReminderEnabled(enabled)
            ReminderScheduler.rescheduleFromPreferences(context, userPreferences)
        }
    }

    fun setEveningReflectionReminderEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.setEveningReflectionReminderEnabled(enabled)
            ReminderScheduler.rescheduleFromPreferences(context, userPreferences)
        }
    }

    fun setPrayerRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.setPrayerRemindersEnabled(enabled)
            ReminderScheduler.rescheduleFromPreferences(context, userPreferences)
        }
    }

    fun setQuranReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            userPreferences.setQuranReminderTime(hour, minute)
            ReminderScheduler.rescheduleFromPreferences(context, userPreferences)
            val label = String.format(java.util.Locale.US, "%02d:%02d", hour, minute)
            _reminderStatusMessage.value = "Daily Qur'an reminder set for $label."
        }
    }

    fun sendTestNotification() {
        val sent = ReminderNotifications.sendTestNotification(context, appLanguage.value)
        if (sent) {
            rescheduleReminders()
            _reminderStatusMessage.value = "Test notification sent! Check your notification shade."
        } else {
            _reminderStatusMessage.value = "Notifications are blocked in Android Settings. Please allow them."
        }
    }

    fun clearReminderStatus() {
        _reminderStatusMessage.value = null
    }

    private val _isDownloadingPack = MutableStateFlow(false)
    val isDownloadingPack: StateFlow<Boolean> = _isDownloadingPack.asStateFlow()

    private val _isLanguagePackDownloaded = MutableStateFlow(true)
    val isLanguagePackDownloaded: StateFlow<Boolean> = _isLanguagePackDownloaded.asStateFlow()

    private val _packStatusMessage = MutableStateFlow<String?>(null)
    val packStatusMessage: StateFlow<String?> = _packStatusMessage.asStateFlow()

    init {
        viewModelScope.launch {
            userPreferences.appLanguage.collectLatest { lang ->
                _packStatusMessage.value = null
                _isLanguagePackDownloaded.value = quranRepository.isLanguagePackDownloaded(lang)
            }
        }
    }

    fun downloadActiveLanguagePack() {
        val lang = appLanguage.value
        if (lang == AppLanguage.ENGLISH || _isDownloadingPack.value) return
        viewModelScope.launch {
            _isDownloadingPack.value = true
            _packStatusMessage.value = null
            val res = quranRepository.downloadLanguagePack(lang)
            _isDownloadingPack.value = false
            if (res.isSuccess) {
                _isLanguagePackDownloaded.value = true
                _packStatusMessage.value = "${lang.nativeName} (${res.getOrDefault(6236)} ayahs) saved offline."
            } else {
                _packStatusMessage.value = "Download failed. Check internet and try again."
            }
        }
    }

    val updateState: StateFlow<AppUpdateUiState> = appUpdateManager.state

    val userName: StateFlow<String> = userPreferences.userName
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Learner")

    val isSignedIn: StateFlow<Boolean> = combine(
        userPreferences.userId,
        supabaseClient.auth.sessionStatus
    ) { savedId, session ->
        session is SessionStatus.Authenticated || !savedId.isNullOrBlank()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val learningGoalSummary: StateFlow<String> = combine(
        userPreferences.learningLevel,
        userPreferences.primaryGoal
    ) { level, goal ->
        val safeLevel = level?.takeIf { it.isNotBlank() } ?: "Beginner"
        val safeGoal = goal?.takeIf { it.isNotBlank() } ?: "Learning Arabic Alphabet"
        "$safeLevel \u2022 $safeGoal"
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Beginner \u2022 Learning Arabic Alphabet")

    val surahsRead: StateFlow<Int> = userPreferences.surahsRead
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val bookmarksCount: StateFlow<Int> = userPreferences.bookmarksCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val studyMinutes: StateFlow<Int> = userPreferences.studyMinutes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val streakCount: StateFlow<Int> = userPreferences.streakCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _isSignedOut = MutableStateFlow(false)
    val isSignedOut: StateFlow<Boolean> = _isSignedOut.asStateFlow()

    private val _isDeletingAccount = MutableStateFlow(false)
    val isDeletingAccount: StateFlow<Boolean> = _isDeletingAccount.asStateFlow()

    private val _accountError = MutableStateFlow<String?>(null)
    val accountError: StateFlow<String?> = _accountError.asStateFlow()

    fun clearAccountError() {
        _accountError.value = null
    }

    fun requestAppTourReplay(onReady: () -> Unit) {
        viewModelScope.launch {
            userPreferences.setAppTourCompleted(false)
            onReady()
        }
    }

    fun checkForUpdates() {
        viewModelScope.launch {
            appUpdateManager.checkForUpdates(userInitiated = true)
        }
    }

    fun signOut() {
        viewModelScope.launch {
            runCatching { authRepository.signOut() }
            // Preserve offline learning progress, language, theme & habit goals on sign-out!
            userPreferences.clearSessionOnly()
            _isSignedOut.value = true
        }
    }

    fun deleteAccount() {
        if (_isDeletingAccount.value) return
        viewModelScope.launch {
            _isDeletingAccount.value = true
            _accountError.value = null
            val currentUserId = userPreferences.userId.firstOrNull()
            val result = authRepository.deleteAccount()
            _isDeletingAccount.value = false

            if (result.isSuccess) {
                if (!currentUserId.isNullOrBlank()) {
                    runCatching { reflectionDao.deleteReflectionsForUser(currentUserId) }
                    runCatching { recitationLogDao.deleteLogsForUser(currentUserId) }
                }
                runCatching { recitationLogDao.deleteLogsForUser("guest") }
                runCatching { chatDao.clearAllMessages() }
                userPreferences.clearAll()
                _isSignedOut.value = true
            } else {
                _accountError.value = result.exceptionOrNull()?.message
                    ?: "Could not delete your account right now. Please check your internet connection and try again."
            }
        }
    }
}
