package com.noorlearn.ui.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noorlearn.data.local.preferences.UserPreferencesDataStore
import com.noorlearn.domain.model.Hadith
import com.noorlearn.domain.model.RecitationLog
import com.noorlearn.domain.model.VocabularyWord
import com.noorlearn.domain.repository.HadithRepository
import com.noorlearn.domain.usecase.GetRecitationLogsUseCase
import com.noorlearn.notifications.ReminderScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import javax.inject.Inject

enum class DashboardRecommendationType {
    QAIDA,
    QURAN,
    HADITH,
    DUAS
}

data class DashboardNextStep(
    val badge: String,
    val title: String,
    val subtitle: String,
    val ctaLabel: String,
    val route: String,
    val type: DashboardRecommendationType
)

/**
 * Computes the single clear hero recommendation on Home from onboarding goal + real learner progress.
 */
internal fun buildPersonalizedNextStep(
    primaryGoal: String?,
    learningLevel: String?,
    dailyCommitment: String?,
    lastQaidaChapter: Int,
    completedQaidaCount: Int,
    lastReadSurahId: Int?,
    lastReadSurahName: String?,
    lastReadAyahNumber: Int
): DashboardNextStep {
    val safeCommitment = (dailyCommitment?.takeIf { it.isNotBlank() } ?: "5 mins").uppercase()
    val safeLevel = (learningLevel?.takeIf { it.isNotBlank() } ?: "Beginner").uppercase()
    val nextQaidaChapter = lastQaidaChapter.coerceIn(1, 17)
    val quranSurahId = lastReadSurahId ?: 1
    val quranSurahName = lastReadSurahName?.takeIf { it.isNotBlank() } ?: "Al-Fatihah"
    val quranAyah = if (lastReadSurahId == null) 1 else lastReadAyahNumber.coerceAtLeast(1)

    return when (primaryGoal) {
        "Reading Qur'an" -> DashboardNextStep(
            badge = "RECOMMENDED FOR YOU • $safeCommitment/DAY",
            title = if (lastReadSurahId == null) "Start Reading Qur'an" else "Continue Surah $quranSurahName",
            subtitle = if (lastReadSurahId == null) {
                "Open 114 Surahs or continuous 30 Juz Mushaf at Ayah 1"
            } else {
                "Resume from Ayah $quranAyah • 114 Surahs & 30 Juz"
            },
            ctaLabel = if (lastReadSurahId == null) "Start Reading" else "Resume",
            route = "ayah_reader/$quranSurahId/$quranSurahName?ayah=$quranAyah",
            type = DashboardRecommendationType.QURAN
        )
        "Understanding Hadith" -> DashboardNextStep(
            badge = "RECOMMENDED FOR YOU • $safeCommitment/DAY",
            title = "Explore Authentic Hadith",
            subtitle = "Read Sahih collections with simple Arabic & English explanations",
            ctaLabel = "Read Hadith",
            route = "hadith_hub",
            type = DashboardRecommendationType.HADITH
        )
        "Daily Duas" -> DashboardNextStep(
            badge = "RECOMMENDED FOR YOU • $safeCommitment/DAY",
            title = "Daily Duas & Remembrance",
            subtitle = "Morning & evening supplications, Tasbeeh & Qibla",
            ctaLabel = "Open Duas",
            route = "tools?tab=1",
            type = DashboardRecommendationType.DUAS
        )
        else -> {
            val allQaidaDone = completedQaidaCount >= 17
            if (allQaidaDone && lastReadSurahId != null) {
                DashboardNextStep(
                    badge = "QAIDA COMPLETED • CONTINUE QUR'AN",
                    title = "Surah $quranSurahName",
                    subtitle = "Apply your Tajweed skills from Ayah $quranAyah",
                    ctaLabel = "Resume",
                    route = "ayah_reader/$quranSurahId/$quranSurahName?ayah=$quranAyah",
                    type = DashboardRecommendationType.QURAN
                )
            } else {
                val isFresh = completedQaidaCount == 0 && nextQaidaChapter == 1
                DashboardNextStep(
                    badge = "$safeLevel PATH • $safeCommitment/DAY",
                    title = if (isFresh) "Start Arabic Alphabet (Qaida)" else "Noorani Qaida • Lesson $nextQaidaChapter",
                    subtitle = "$completedQaidaCount / 17 lessons completed • Letters, tracing & audio",
                    ctaLabel = if (isFresh) "Start Lesson 1" else "Continue Lesson $nextQaidaChapter",
                    route = "qaida?chapter=$nextQaidaChapter",
                    type = DashboardRecommendationType.QAIDA
                )
            }
        }
    }
}

private fun loadDashboardVocabCatalog(context: Context): List<VocabularyWord> {
    return try {
        val raw = context.assets.open("arabic_vocabulary.json").bufferedReader().use { it.readText() }
        parseVocabularyCatalog(raw)
    } catch (_: Exception) {
        emptyList()
    }
}

internal fun pickDailySpotlightWord(
    catalog: List<VocabularyWord>,
    dayOfYear: Int
): VocabularyWord? {
    if (catalog.isEmpty()) return null
    val rootWords = catalog.filter { it.rootLetters.isNotBlank() && it.occurrences > 0 }
    val pool = rootWords.ifEmpty { catalog }
    val safeIndex = ((dayOfYear % pool.size) + pool.size) % pool.size
    return pool[safeIndex]
}

@HiltViewModel
class DashboardViewModel internal constructor(
    private val hadithRepository: HadithRepository,
    private val userPreferences: UserPreferencesDataStore,
    private val getRecitationLogsUseCase: GetRecitationLogsUseCase,
    vocabProvider: () -> List<VocabularyWord>,
    private val rescheduleRemindersCallback: suspend () -> Unit = {}
) : ViewModel() {

    @Inject
    constructor(
        hadithRepository: HadithRepository,
        userPreferences: UserPreferencesDataStore,
        getRecitationLogsUseCase: GetRecitationLogsUseCase,
        @ApplicationContext context: Context
    ) : this(
        hadithRepository = hadithRepository,
        userPreferences = userPreferences,
        getRecitationLogsUseCase = getRecitationLogsUseCase,
        vocabProvider = { loadDashboardVocabCatalog(context) },
        rescheduleRemindersCallback = {
            try {
                ReminderScheduler.rescheduleFromPreferences(context, userPreferences)
            } catch (_: Throwable) {
            }
        }
    )

    val streakCount: StateFlow<Int> = userPreferences.streakCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val userName: StateFlow<String> = userPreferences.userName
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Learner")

    val isSignedIn: StateFlow<Boolean> = userPreferences.userId
        .map { !it.isNullOrBlank() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val learningLevel: StateFlow<String> = userPreferences.learningLevel
        .map { it ?: "Beginner" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Beginner")

    val primaryGoal: StateFlow<String?> = userPreferences.primaryGoal
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val dailyCommitment: StateFlow<String> = userPreferences.dailyCommitment
        .map { it ?: "5 mins" }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "5 mins")

    val lastQaidaChapter: StateFlow<Int> = userPreferences.lastQaidaChapter
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1)

    val completedQaidaCount: StateFlow<Int> = userPreferences.completedQaidaChapters
        .map { it.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val masteredVocabCount: StateFlow<Int> = userPreferences.masteredVocabIds
        .map { it.size }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val totalVocabCount: Int = vocabProvider().size.coerceAtLeast(124)

    val spotlightWord: VocabularyWord? = pickDailySpotlightWord(
        catalog = vocabProvider(),
        dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
    )

    val lastReadSurahId: StateFlow<Int?> = userPreferences.lastReadSurahId
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val lastReadSurahName: StateFlow<String?> = userPreferences.lastReadSurahName
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val lastReadAyahNumber: StateFlow<Int> = userPreferences.lastReadAyahNumber
        .map { it ?: 1 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 1)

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

    val heartStateId: StateFlow<String?> = userPreferences.userHeartState
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val faithBaseline: StateFlow<String?> = userPreferences.faithBaseline
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val dailyPrayersCompleted: StateFlow<Set<String>> = userPreferences.dailyPrayersCompleted
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val gentlePauseEnabled: StateFlow<Boolean> = userPreferences.gentlePauseEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun selectHeartState(stateId: String) {
        viewModelScope.launch {
            userPreferences.saveHeartState(stateId)
        }
    }

    fun toggleDailyPrayer(prayerName: String) {
        viewModelScope.launch {
            userPreferences.toggleDailyPrayer(prayerName)
            userPreferences.updateStreak()
        }
    }

    fun setGentlePause(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.setGentlePauseEnabled(enabled)
        }
    }

    val hasCompletedAppTour: StateFlow<Boolean?> = userPreferences.hasCompletedAppTour
        .map<Boolean, Boolean?> { it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val notificationPromptShown: StateFlow<Boolean> = userPreferences.notificationPromptShown
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    fun markNotificationPromptShown() {
        viewModelScope.launch {
            userPreferences.setNotificationPromptShown(true)
        }
    }

    fun enableRemindersFromPrompt() {
        viewModelScope.launch {
            userPreferences.setNotificationPromptShown(true)
            userPreferences.setRemindersEnabled(true)
            rescheduleRemindersCallback()
        }
    }

    fun updatePrayerSettings(method: String, isHanafiAsr: Boolean) {
        viewModelScope.launch {
            userPreferences.savePrayerSettings(method, isHanafiAsr)
            rescheduleRemindersCallback()
        }
    }

    fun updatePrayerCustomization(
        method: String,
        isHanafiAsr: Boolean,
        offsetsRaw: String,
        overridesRaw: String,
        leadMinutes: Int
    ) {
        viewModelScope.launch {
            userPreferences.savePrayerSettings(method, isHanafiAsr)
            userPreferences.savePrayerCustomizations(offsetsRaw, overridesRaw, leadMinutes)
            rescheduleRemindersCallback()
        }
    }

    val completedJourneyTasks: StateFlow<Set<String>> = userPreferences.dailyJourneyTasksCompleted
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    // Matches DailyJourneyViewModel.TOTAL_DAILY_TASKS (5 daily tasks)
    val journeyProgressPercent: StateFlow<Float> = userPreferences.dailyJourneyTasksCompleted
        .map { completed -> completed.size.coerceAtMost(DailyJourneyViewModel.TOTAL_DAILY_TASKS) / DailyJourneyViewModel.TOTAL_DAILY_TASKS.toFloat() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0f)

    private val _dailyHadith = MutableStateFlow<Hadith?>(null)
    val dailyHadith: StateFlow<Hadith?> = _dailyHadith.asStateFlow()

    private val _recitationLogs = MutableStateFlow<List<RecitationLog>>(emptyList())
    val recitationLogs: StateFlow<List<RecitationLog>> = _recitationLogs.asStateFlow()

    init {
        checkDailyReset()
        loadDailyHadith()
        loadRecitationLogs()
    }

    private fun checkDailyReset() {
        viewModelScope.launch {
            val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
            userPreferences.checkAndResetDailyTasks(today)
        }
    }

    private fun loadDailyHadith() {
        viewModelScope.launch {
            try {
                _dailyHadith.value = hadithRepository.getDailyHadith()
            } catch (_: Exception) { }
        }
    }

    private fun loadRecitationLogs() {
        viewModelScope.launch {
            userPreferences.userId.collect { userId ->
                if (!userId.isNullOrBlank()) {
                    try {
                        val result = getRecitationLogsUseCase(userId)
                        if (result.isSuccess) {
                            _recitationLogs.value = result.getOrDefault(emptyList())
                        }
                    } catch (_: Exception) {}
                } else {
                    _recitationLogs.value = emptyList()
                }
            }
        }
    }
}
