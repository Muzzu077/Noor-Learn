package com.noorlearn.ui.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noorlearn.data.local.preferences.UserPreferencesDataStore
import com.noorlearn.notifications.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ToolsViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val userPreferences: UserPreferencesDataStore
) : ViewModel() {

    val tasbeehCount: StateFlow<Int> = userPreferences.tasbeehCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val savedLocation: StateFlow<Triple<Double, Double, String>?> = userPreferences.savedLocation
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun completeAdhkarTask() {
        viewModelScope.launch {
            userPreferences.completeDailyJourneyTask("morning_adhkar")
        }
    }

    fun incrementTasbeeh() {
        viewModelScope.launch {
            userPreferences.saveTasbeehCount(tasbeehCount.value + 1)
        }
    }

    fun decrementTasbeeh() {
        viewModelScope.launch {
            userPreferences.saveTasbeehCount((tasbeehCount.value - 1).coerceAtLeast(0))
        }
    }

    fun resetTasbeeh() {
        viewModelScope.launch {
            userPreferences.saveTasbeehCount(0)
        }
    }

    fun updateLocation(latitude: Double, longitude: Double, cityLabel: String) {
        viewModelScope.launch {
            userPreferences.saveLocation(latitude, longitude, cityLabel)
            runCatching { ReminderScheduler.rescheduleFromPreferences(context, userPreferences) }
        }
    }
}
