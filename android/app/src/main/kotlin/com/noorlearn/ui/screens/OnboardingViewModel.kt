package com.noorlearn.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noorlearn.data.local.HeartState
import com.noorlearn.data.local.buildPersonalizedPlan
import com.noorlearn.data.local.preferences.UserPreferencesDataStore
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val dataStore: UserPreferencesDataStore,
    private val supabaseClient: SupabaseClient
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    @Serializable
    data class UserProfileUpdate(
        val learning_level: String,
        val primary_goal: String,
        val daily_commitment: String
    )

    @Serializable
    data class EmpathyProfileUpdate(
        val learning_level: String,
        val primary_goal: String,
        val daily_commitment: String,
        val heart_state: String,
        val struggle_tags: String,
        val faith_baseline: String
    )

    @Serializable
    data class UserProfileInsert(
        val id: String,
        val learning_level: String,
        val primary_goal: String,
        val daily_commitment: String
    )

    fun completeEmpathyOnboarding(
        heartState: HeartState,
        struggleTags: Set<String>,
        faithBaselineId: String,
        commitment: String,
        onComplete: () -> Unit
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            val plan = buildPersonalizedPlan(
                heartState = heartState,
                struggleTags = struggleTags,
                faithBaselineId = faithBaselineId,
                commitment = commitment
            )
            val tagsCsv = struggleTags.filter { it.isNotBlank() }.sorted().joinToString(",")

            // 1. Always persist offline first so onboarding completes instantaneously
            dataStore.saveEmpathyOnboarding(
                heartState = heartState.id,
                struggleTags = struggleTags,
                faithBaseline = faithBaselineId,
                level = plan.legacyLevel,
                goal = plan.legacyGoal,
                commitment = commitment
            )

            // 2. Best-effort sync to Supabase if authenticated
            val userId = supabaseClient.auth.currentUserOrNull()?.id
            if (userId != null) {
                try {
                    supabaseClient.postgrest["user_profiles"]
                        .update(
                            EmpathyProfileUpdate(
                                learning_level = plan.legacyLevel,
                                primary_goal = plan.legacyGoal,
                                daily_commitment = commitment,
                                heart_state = heartState.id,
                                struggle_tags = tagsCsv,
                                faith_baseline = faithBaselineId
                            )
                        ) {
                            filter { eq("id", userId) }
                        }
                } catch (_: Exception) {
                    // Fallback to legacy 3 columns if the remote schema migration hasn't run yet
                    syncLegacyRemoteProfile(userId, plan.legacyLevel, plan.legacyGoal, commitment)
                }
            }

            _isLoading.value = false
            onComplete()
        }
    }

    fun completeOnboarding(level: String, goal: String, commitment: String, onComplete: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            dataStore.saveOnboardingPreferences(level, goal, commitment)
            val userId = supabaseClient.auth.currentUserOrNull()?.id
            if (userId != null) {
                syncLegacyRemoteProfile(userId, level, goal, commitment)
            }
            _isLoading.value = false
            onComplete()
        }
    }

    private suspend fun syncLegacyRemoteProfile(
        userId: String,
        level: String,
        goal: String,
        commitment: String
    ) {
        try {
            supabaseClient.postgrest["user_profiles"]
                .update(UserProfileUpdate(level, goal, commitment)) {
                    filter { eq("id", userId) }
                }
        } catch (e: Exception) {
            android.util.Log.e("OnboardingVM", "Failed to update remote profile", e)
            try {
                supabaseClient.postgrest["user_profiles"].upsert(
                    UserProfileInsert(userId, level, goal, commitment)
                )
            } catch (e2: Exception) {
                android.util.Log.e("OnboardingVM", "Failed to upsert remote profile", e2)
            }
        }
    }

    fun skipOnboarding(onComplete: () -> Unit) {
        viewModelScope.launch {
            dataStore.setOnboardingCompleted(true)
            onComplete()
        }
    }
}
