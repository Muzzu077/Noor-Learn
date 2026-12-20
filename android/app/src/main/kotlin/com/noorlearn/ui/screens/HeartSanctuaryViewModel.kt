package com.noorlearn.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noorlearn.data.local.HeartState
import com.noorlearn.data.local.preferences.UserPreferencesDataStore
import com.noorlearn.domain.model.Reflection
import com.noorlearn.domain.repository.QuranRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class HeartSanctuaryViewModel @Inject constructor(
    private val userPreferences: UserPreferencesDataStore,
    private val quranRepository: QuranRepository
) : ViewModel() {

    private val _reflectionSaved = MutableStateFlow(false)
    val reflectionSaved: StateFlow<Boolean> = _reflectionSaved.asStateFlow()

    fun recordHeartState(state: HeartState) {
        viewModelScope.launch {
            userPreferences.saveHeartState(state.id)
        }
    }

    fun saveSanctuaryReflection(state: HeartState, note: String) {
        val trimmed = note.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            try {
                val uId = userPreferences.userId.first() ?: "demo-user"
                val now = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date())
                val entry = Reflection(
                    id = UUID.randomUUID().toString(),
                    userId = uId,
                    content = "[${state.shortLabelEn}] $trimmed",
                    date = now,
                    linkedAyahId = null
                )
                val result = quranRepository.saveReflection(uId, entry)
                if (result.isSuccess) {
                    userPreferences.updateStreak()
                    userPreferences.completeDailyJourneyTask("reflection_journal")
                    _reflectionSaved.value = true
                }
            } catch (_: Exception) {
                // Non-fatal offline guard
            }
        }
    }

    fun resetReflectionSaved() {
        _reflectionSaved.value = false
    }
}
