package com.noorlearn.ui.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noorlearn.BuildConfig
import com.noorlearn.domain.model.AppLanguage
import com.noorlearn.domain.model.User
import com.noorlearn.domain.repository.AuthRepository
import com.noorlearn.data.local.preferences.UserPreferencesDataStore
import com.noorlearn.notifications.CloudPushManager
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import javax.inject.Inject

@Serializable
private data class RemoteUserProfileRow(
    val id: String = "",
    val name: String? = null,
    val learning_level: String? = null,
    val primary_goal: String? = null,
    val daily_commitment: String? = null,
    val current_streak: Int? = null,
    val streak_days: Int? = null,
    val surahs_read: Int? = null,
    val study_minutes: Int? = null
)

@HiltViewModel
class AuthViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val authRepository: AuthRepository,
    private val userPreferences: UserPreferencesDataStore,
    private val supabaseClient: SupabaseClient
) : ViewModel() {

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    val hasCompletedOnboarding: StateFlow<Boolean?> = userPreferences.hasCompletedOnboarding
        .map<Boolean, Boolean?> { it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val appLanguage: StateFlow<AppLanguage> = userPreferences.appLanguage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppLanguage.ENGLISH)

    fun setAppLanguage(language: AppLanguage) {
        viewModelScope.launch {
            userPreferences.saveAppLanguage(language)
            runCatching { CloudPushManager.syncTopics(context, language, userPreferences) }
        }
    }
    
    init {
        observeSessionStatus()
        checkSession()
    }

    private fun observeSessionStatus() {
        viewModelScope.launch {
            supabaseClient.auth.sessionStatus.collect { status ->
                android.util.Log.w("AuthViewModel", "Supabase sessionStatus=$status")
                when (status) {
                    is SessionStatus.Authenticated -> {
                        if (BuildConfig.DEBUG && _user.value?.id?.startsWith("demo") == true) {
                            return@collect
                        }
                        val authenticated = authRepository.getCurrentUser() ?: return@collect
                        if (_user.value?.id == authenticated.id) {
                            return@collect
                        }
                        userPreferences.saveUserId(authenticated.id)
                        if (authenticated.name.isNotBlank()) {
                            userPreferences.saveUserName(authenticated.name)
                        }
                        syncRemoteProfile(authenticated.id)
                        _user.value = authenticated
                        _error.value = null
                        _isLoading.value = false
                    }
                    is SessionStatus.NotAuthenticated -> {
                        if (!BuildConfig.DEBUG || _user.value?.id?.startsWith("demo") != true) {
                            _user.value = null
                        }
                    }
                    is SessionStatus.RefreshFailure -> {
                        _error.value = "Session verification failed. Please try signing in again."
                        _isLoading.value = false
                    }
                    else -> Unit
                }
            }
        }
    }

    fun markAppTourCompleted() {
        viewModelScope.launch {
            userPreferences.setAppTourCompleted(true)
        }
    }

    fun continueAsGuest(onReady: () -> Unit) {
        viewModelScope.launch {
            userPreferences.setOnboardingCompleted(true)
            onReady()
        }
    }
    
    private fun checkSession() {
        viewModelScope.launch {
            _isLoading.value = true
            val savedUserId = userPreferences.userId.first()
            if (BuildConfig.DEBUG && savedUserId?.startsWith("demo") == true) {
                val savedName = userPreferences.userName.first()
                _user.value = com.noorlearn.domain.model.User(
                    id = savedUserId,
                    name = savedName,
                    email = "demo@noorlearn.app",
                    roleMode = "student",
                    streakDays = 0,
                    isPremium = true,
                    createdAt = "2026-03-25"
                )
            } else {
                val current = authRepository.getCurrentUser()
                _user.value = current
                current?.let { syncRemoteProfile(it.id) }
            }
            _isLoading.value = false
        }
    }

    private suspend fun syncRemoteProfile(userId: String) {
        if (userId.startsWith("demo") || userId.isBlank()) return
        runCatching {
            val row = supabaseClient.postgrest["user_profiles"]
                .select { filter { eq("id", userId) } }
                .decodeList<RemoteUserProfileRow>()
                .firstOrNull() ?: return
            userPreferences.restoreCloudProfile(
                name = row.name,
                level = row.learning_level,
                goal = row.primary_goal,
                commitment = row.daily_commitment,
                streakDays = row.current_streak ?: row.streak_days,
                surahsReadCount = row.surahs_read,
                studyMinutesCount = row.study_minutes
            )
        }
    }

    fun signIn(email: String, pass: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            var result = authRepository.signIn(email, pass)
            
            // Demo bypass: ONLY in debug builds. Never ships to production.
            if (BuildConfig.DEBUG && result.isFailure && email == "demo@noorlearn.app") {
                android.util.Log.d("AuthViewModel", "[DEBUG] Demo bypass active — injecting mock user.")
                val demoUser = com.noorlearn.domain.model.User(
                    id = "demo-user-id-555",
                    name = "Demo User",
                    email = "demo@noorlearn.app",
                    roleMode = "student",
                    streakDays = 0,
                    isPremium = true,
                    createdAt = "2026-03-25"
                )
                _user.value = demoUser
                userPreferences.saveUserId(demoUser.id)
                userPreferences.saveUserName(demoUser.name)
                onSuccess()
                _isLoading.value = false
                return@launch
            }
            
            if (result.isSuccess) {
                val user = result.getOrNull()
                user?.let {
                    userPreferences.saveUserId(it.id)
                    if (it.name.isNotBlank()) userPreferences.saveUserName(it.name)
                    syncRemoteProfile(it.id)
                }
                _user.value = user
                onSuccess()
            } else {
                _error.value = result.exceptionOrNull()?.message ?: "Login failed. Please check your credentials."
            }
            _isLoading.value = false
        }
    }

    fun signUp(email: String, pass: String, name: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            val result = authRepository.signUp(email, pass, name)

            if (result.isSuccess) {
                val user = result.getOrNull()
                user?.let {
                    userPreferences.saveUserId(it.id)
                    if (it.name.isNotBlank()) userPreferences.saveUserName(it.name)
                    syncRemoteProfile(it.id)
                }
                _user.value = user
                onSuccess()
            } else {
                _error.value = result.exceptionOrNull()?.message ?: "Signup failed"
            }
            _isLoading.value = false
        }
    }

    fun sendPasswordResetEmail(email: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            val result = authRepository.sendPasswordResetEmail(email)
            if (result.isSuccess) {
                onSuccess()
            } else {
                _error.value = result.exceptionOrNull()?.message ?: "Failed to send password reset email."
            }
            _isLoading.value = false
        }
    }

    fun signInWithGoogle(
        idToken: String,
        rawNonce: String? = null,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null

            // Google Sign-In Demo Bypass for Local Debug builds
            if (BuildConfig.DEBUG && idToken == "mock-google-id-token-555") {
                val demoUser = com.noorlearn.domain.model.User(
                    id = "demo-user-id-555",
                    name = "Demo User",
                    email = "demo@noorlearn.app",
                    roleMode = "student",
                    streakDays = 0,
                    isPremium = true,
                    createdAt = "2026-03-25"
                )
                _user.value = demoUser
                userPreferences.saveUserId(demoUser.id)
                userPreferences.saveUserName(demoUser.name)
                onSuccess()
                _isLoading.value = false
                return@launch
            }

            val result = authRepository.signInWithGoogle(idToken, rawNonce)
            if (result.isSuccess) {
                val user = result.getOrNull()
                user?.let {
                    userPreferences.saveUserId(it.id)
                    if (it.name.isNotBlank()) userPreferences.saveUserName(it.name)
                    syncRemoteProfile(it.id)
                }
                _user.value = user
                onSuccess()
            } else {
                _error.value = result.exceptionOrNull()?.message ?: "Google login failed."
            }
            _isLoading.value = false
        }
    }

    fun startGoogleOAuthFallback() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            val result = authRepository.startGoogleOAuth()
            if (result.isFailure) {
                _error.value = result.exceptionOrNull()?.message
                    ?: "Could not open Google Sign-In in browser. Please try again."
            }
            _isLoading.value = false
        }
    }

    fun reportAuthError(message: String) {
        _error.value = message
    }
}
