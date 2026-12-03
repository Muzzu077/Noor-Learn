package com.noorlearn.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noorlearn.data.local.dao.ReflectionDao
import com.noorlearn.data.local.preferences.UserPreferencesDataStore
import com.noorlearn.data.update.AppUpdateManager
import com.noorlearn.data.update.AppUpdateUiState
import com.noorlearn.domain.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userPreferences: UserPreferencesDataStore,
    private val authRepository: AuthRepository,
    private val reflectionDao: ReflectionDao,
    private val appUpdateManager: AppUpdateManager
) : ViewModel() {

    val updateState: StateFlow<AppUpdateUiState> = appUpdateManager.state

    val userName: StateFlow<String> = userPreferences.userName
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Learner")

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
