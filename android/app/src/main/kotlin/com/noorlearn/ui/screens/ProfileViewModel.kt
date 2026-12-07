package com.noorlearn.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noorlearn.data.local.dao.ReflectionDao
import com.noorlearn.data.local.preferences.UserPreferencesDataStore
import com.noorlearn.data.update.AppUpdateManager
import com.noorlearn.data.update.AppUpdateUiState
import com.noorlearn.domain.model.AppLanguage
import com.noorlearn.domain.repository.AuthRepository
import com.noorlearn.domain.repository.QuranRepository
import dagger.hilt.android.lifecycle.HiltViewModel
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
    private val userPreferences: UserPreferencesDataStore,
    private val authRepository: AuthRepository,
    private val quranRepository: QuranRepository,
    private val reflectionDao: ReflectionDao,
    private val appUpdateManager: AppUpdateManager,
    private val supabaseClient: SupabaseClient
) : ViewModel() {

    val appLanguage: StateFlow<AppLanguage> = userPreferences.appLanguage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppLanguage.ENGLISH)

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
            userPreferences.clearAll()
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
                }
                userPreferences.clearAll()
                _isSignedOut.value = true
            } else {
                _accountError.value = result.exceptionOrNull()?.message
                    ?: "Could not delete your account right now. Please check your internet connection and try again."
            }
        }
    }
}
