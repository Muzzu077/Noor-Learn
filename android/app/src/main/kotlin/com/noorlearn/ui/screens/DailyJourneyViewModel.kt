package com.noorlearn.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noorlearn.data.local.computeHabitCleanDays
import com.noorlearn.data.local.preferences.UserPreferencesDataStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject

data class JourneyTask(
    val id: String,
    val title: String,
    val description: String,
    val route: String,
    val iconType: String // "adhkar", "quran", "vocab", "hadith", "reflection"
)

data class DailySurahPick(
    val surahId: Int,
    val surahName: String,
    val description: String
)

private val DAILY_SURAH_ROTATION = listOf(
    DailySurahPick(67, "Al-Mulk", "Read Surah Al-Mulk for protection and reflection."),
    DailySurahPick(55, "Ar-Rahman", "Reflect on Allah's favors in Surah Ar-Rahman."),
    DailySurahPick(36, "Ya-Sin", "Recite Surah Ya-Sin with meaning and clarity."),
    DailySurahPick(56, "Al-Waqi'ah", "Read Surah Al-Waqi'ah with peaceful contemplation."),
    DailySurahPick(73, "Al-Muzzammil", "Read Surah Al-Muzzammil on devotion and prayer."),
    DailySurahPick(32, "As-Sajdah", "Read Surah As-Sajdah and reflect on creation."),
    DailySurahPick(76, "Al-Insan", "Read Surah Al-Insan on gratitude and patience.")
)

internal fun pickDailySurahRecommendation(dayOfYear: Int, dayOfWeek: Int): DailySurahPick {
    if (dayOfWeek == Calendar.FRIDAY) {
        return DailySurahPick(
            surahId = 18,
            surahName = "Al-Kahf",
            description = "Friday Sunnah — Read Surah Al-Kahf for light between two Fridays."
        )
    }
    val idx = ((dayOfYear % DAILY_SURAH_ROTATION.size) + DAILY_SURAH_ROTATION.size) % DAILY_SURAH_ROTATION.size
    return DAILY_SURAH_ROTATION[idx]
}

@HiltViewModel
class DailyJourneyViewModel @Inject constructor(
    private val userPreferences: UserPreferencesDataStore
) : ViewModel() {

    companion object {
        const val TOTAL_DAILY_TASKS = 5
    }

    private val cal = Calendar.getInstance()
    private val dailySurah = pickDailySurahRecommendation(
        dayOfYear = cal.get(Calendar.DAY_OF_YEAR),
        dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
    )

    val tasks: List<JourneyTask> = listOf(
        JourneyTask(
            id = "morning_adhkar",
            title = "Morning Adhkar",
            description = "\"Remember Me; I will remember you.\"",
            route = "tools?tab=1",
            iconType = "adhkar"
        ),
        JourneyTask(
            id = "surah_reading",
            title = "Surah ${dailySurah.surahName}",
            description = dailySurah.description,
            route = "ayah_reader/${dailySurah.surahId}/${dailySurah.surahName}",
            iconType = "quran"
        ),
        JourneyTask(
            id = "vocab_review",
            title = "Arabic Word Drill",
            description = "Learn or review 5 essential Arabic words in Word Builder.",
            route = "vocabulary_builder",
            iconType = "vocab"
        ),
        JourneyTask(
            id = "hadith_day",
            title = "Hadith of the Day",
            description = "Read the Prophet's ﷺ wisdom for today.",
            route = "hadith_hub",
            iconType = "hadith"
        ),
        JourneyTask(
            id = "reflection_journal",
            title = "Reflection Journal",
            description = "Record one sincere thought or gratitude note today.",
            route = "reflection_journal",
            iconType = "reflection"
        )
    )

    val streakCount: StateFlow<Int> = userPreferences.streakCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val completedTasks: StateFlow<Set<String>> = userPreferences.dailyJourneyTasksCompleted
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    // Persisted cumulative Noor XP (never lost when daily tasks reset)
    val noorPoints: StateFlow<Int> = userPreferences.totalNoorXp
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 200)

    val gentlePauseEnabled: StateFlow<Boolean> = userPreferences.gentlePauseEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val activeHabitIds: StateFlow<Set<String>> = userPreferences.activeHabitIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), setOf("protect_eyes"))

    val habitCleanDays: StateFlow<Int> = userPreferences.habitCleanStartMs
        .map { startMs -> computeHabitCleanDays(startMs) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    init {
        checkDailyReset()
        ensureHabitTimer()
    }

    private fun checkDailyReset() {
        viewModelScope.launch {
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            userPreferences.checkAndResetDailyTasks(today)
        }
    }

    private fun ensureHabitTimer() {
        viewModelScope.launch {
            userPreferences.ensureHabitTimerStarted()
        }
    }

    fun toggleTask(taskId: String) {
        viewModelScope.launch {
            val nowCompleted = userPreferences.toggleDailyJourneyTask(taskId)
            if (nowCompleted) {
                userPreferences.addNoorXp(10)
            }
            userPreferences.updateStreak()
        }
    }

    fun setGentlePause(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.setGentlePauseEnabled(enabled)
        }
    }

    fun toggleActiveHabit(habitId: String) {
        viewModelScope.launch {
            userPreferences.toggleActiveHabit(habitId)
        }
    }

    fun tawbahFreshStart() {
        viewModelScope.launch {
            userPreferences.resetHabitCleanTimer()
        }
    }
}
