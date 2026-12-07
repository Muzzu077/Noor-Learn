package com.noorlearn.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noorlearn.domain.model.AppLanguage
import com.noorlearn.domain.model.Ayah
import com.noorlearn.domain.model.QuranJuz
import com.noorlearn.domain.model.Surah
import com.noorlearn.domain.repository.QuranRepository
import com.noorlearn.domain.usecase.AskChatbotUseCase
import com.noorlearn.data.local.preferences.UserPreferencesDataStore
import com.noorlearn.data.speech.AndroidSpeechRecognizer
import com.noorlearn.data.speech.SpeechState
import com.noorlearn.data.speech.AlignedWord
import com.noorlearn.data.speech.RecitationFeedbackEngine
import com.noorlearn.domain.usecase.SubmitRecitationUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class Reciter(val name: String, val id: Int)

val RECITERS = listOf(
    Reciter("Mishary Rashid Alafasy", 7),
    Reciter("Abdul Basit (Murattal)", 2),
    Reciter("Abdul Basit (Mujawwad)", 1),
    Reciter("Abu Bakr Al-Shatri", 4),
    Reciter("Abdur-Rahman as-Sudais", 3),
    Reciter("Hani Ar-Rifai", 5),
    Reciter("Mahmoud Khalil Al-Husary", 6),
    Reciter("Mohamed Siddiq al-Minshawi", 9),
    Reciter("Sa'ud Ash-Shuraim", 10)
)

@HiltViewModel
class AyahReaderViewModel @Inject constructor(
    private val quranRepository: QuranRepository,
    private val askChatbotUseCase: AskChatbotUseCase,
    private val userPreferences: UserPreferencesDataStore,
    private val speechRecognizer: AndroidSpeechRecognizer,
    private val submitRecitationUseCase: SubmitRecitationUseCase
) : ViewModel() {

    private val _ayahs = MutableStateFlow<List<Ayah>>(emptyList())
    val ayahs: StateFlow<List<Ayah>> = _ayahs.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    // Audio state
    private val _audioUrl = MutableStateFlow<String?>(null)
    val audioUrl: StateFlow<String?> = _audioUrl.asStateFlow()

    private val _isAudioLoading = MutableStateFlow(false)
    val isAudioLoading: StateFlow<Boolean> = _isAudioLoading.asStateFlow()

    private val _audioError = MutableStateFlow<String?>(null)
    val audioError: StateFlow<String?> = _audioError.asStateFlow()

    private val _selectedReciter = MutableStateFlow(RECITERS[0])
    val selectedReciter: StateFlow<Reciter> = _selectedReciter.asStateFlow()

    // Bookmark state
    private val _bookmarkedAyahIds = MutableStateFlow<Set<Int>>(emptySet())
    val bookmarkedAyahIds: StateFlow<Set<Int>> = _bookmarkedAyahIds.asStateFlow()

    // Explain This state
    private val _explainAyahId = MutableStateFlow<Int?>(null)
    val explainAyahId: StateFlow<Int?> = _explainAyahId.asStateFlow()

    private val _explanation = MutableStateFlow<String?>(null)
    val explanation: StateFlow<String?> = _explanation.asStateFlow()

    private val _isExplaining = MutableStateFlow(false)
    val isExplaining: StateFlow<Boolean> = _isExplaining.asStateFlow()

    private val _activeJuz = MutableStateFlow<QuranJuz?>(null)
    val activeJuz: StateFlow<QuranJuz?> = _activeJuz.asStateFlow()

    private val _surahMap = MutableStateFlow<Map<Int, Surah>>(emptyMap())
    val surahMap: StateFlow<Map<Int, Surah>> = _surahMap.asStateFlow()

    private val _audioSurahName = MutableStateFlow("")
    val audioSurahName: StateFlow<String> = _audioSurahName.asStateFlow()

    val appLanguage: StateFlow<AppLanguage> = userPreferences.appLanguage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppLanguage.ENGLISH)

    private val _regionalTranslations = MutableStateFlow<Map<Int, String>>(emptyMap())
    val regionalTranslations: StateFlow<Map<Int, String>> = _regionalTranslations.asStateFlow()

    private val _isTranslationLoading = MutableStateFlow(false)
    val isTranslationLoading: StateFlow<Boolean> = _isTranslationLoading.asStateFlow()

    private var currentSurahId: Int = 0
    private var currentUserId: String? = null
    private var isDemoUser = false

    fun loadAyahs(surahId: Int, surahName: String, initialAyahNumber: Int = 1) {
        currentSurahId = surahId
        _activeJuz.value = null
        _ayahs.value = emptyList()
        _isLoading.value = true
        _error.value = null
        _audioSurahName.value = surahName
        viewModelScope.launch {
            try {
                userPreferences.updateStreak()
                _ayahs.value = quranRepository.getAyahs(surahId)
                if (_ayahs.value.isEmpty()) {
                    _error.value = "No ayahs found for this surah. Data may not be loaded yet."
                } else {
                    userPreferences.saveLastRead(surahId, surahName, initialAyahNumber.coerceAtLeast(1))
                    userPreferences.recordSurahVisited(surahId)
                    userPreferences.addStudyMinutes(1)
                    val cal = java.util.Calendar.getInstance()
                    val recommendedDailySurah = pickDailySurahRecommendation(
                        dayOfYear = cal.get(java.util.Calendar.DAY_OF_YEAR),
                        dayOfWeek = cal.get(java.util.Calendar.DAY_OF_WEEK)
                    )
                    if (surahId == recommendedDailySurah.surahId) {
                        userPreferences.completeDailyJourneyTask("surah_reading")
                    }
                    loadRegionalTranslationsForSurah(surahId)
                }
            } catch (e: Exception) {
                _error.value = "Failed to load ayahs: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
        loadAudio(surahId, _selectedReciter.value.id)
        loadBookmarks()
    }

    fun loadJuz(juzNumber: Int) {
        _ayahs.value = emptyList()
        _isLoading.value = true
        _error.value = null
        viewModelScope.launch {
            try {
                userPreferences.updateStreak()
                val surahs = quranRepository.getSurahs()
                val surahById = surahs.associateBy { it.id }
                _surahMap.value = surahById

                val juzList = quranRepository.getJuzList()
                val juzInfo = juzList.firstOrNull { it.juzNumber == juzNumber }
                _activeJuz.value = juzInfo

                val juzAyahs = quranRepository.getAyahsByJuz(juzNumber)
                _ayahs.value = juzAyahs
                if (juzAyahs.isEmpty()) {
                    _error.value = "No ayahs found for Juz $juzNumber. Data may not be loaded yet."
                } else {
                    val firstAyah = juzAyahs.first()
                    currentSurahId = firstAyah.surahId
                    val firstSurahName = surahById[firstAyah.surahId]?.nameRoman ?: "Surah ${firstAyah.surahId}"
                    _audioSurahName.value = firstSurahName
                    userPreferences.saveLastRead(firstAyah.surahId, firstSurahName, firstAyah.ayahNumber)
                    userPreferences.addStudyMinutes(1)
                    loadAudio(firstAyah.surahId, _selectedReciter.value.id)
                }
            } catch (e: Exception) {
                _error.value = "Failed to load Juz $juzNumber: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
        loadBookmarks()
    }

    fun playSurahAudioInJuz(surahId: Int) {
        if (surahId <= 0) return
        currentSurahId = surahId
        _audioSurahName.value = _surahMap.value[surahId]?.nameRoman ?: "Surah $surahId"
        loadAudio(surahId, _selectedReciter.value.id)
    }

    fun loadRegionalTranslationsForSurah(surahId: Int, language: AppLanguage = appLanguage.value) {
        if (surahId <= 0) return
        if (language == AppLanguage.ENGLISH) {
            _regionalTranslations.value = emptyMap()
            _isTranslationLoading.value = false
            return
        }
        viewModelScope.launch {
            _isTranslationLoading.value = true
            try {
                val map = quranRepository.getSurahTranslations(surahId, language)
                val updated = _regionalTranslations.value.toMutableMap()
                map.forEach { (ayahNum, text) ->
                    updated[surahId * 1000 + ayahNum] = text
                }
                _regionalTranslations.value = updated
            } finally {
                _isTranslationLoading.value = false
            }
        }
    }

    fun updateLastReadAyah(surahId: Int, surahName: String, ayahNumber: Int) {
        if (surahId <= 0 || ayahNumber <= 0) return
        viewModelScope.launch {
            userPreferences.saveLastRead(surahId, surahName, ayahNumber)
        }
    }

    private fun loadBookmarks() {
        viewModelScope.launch {
            val userId = userPreferences.userId.first()
            currentUserId = userId
            isDemoUser = userId?.startsWith("demo") == true

            // Always load from DataStore first (works for both demo and real users)
            _bookmarkedAyahIds.value = userPreferences.bookmarkedAyahIds.first()

            // For real users, also merge from Supabase
            if (userId != null && !isDemoUser) {
                try {
                    val remote = quranRepository.getBookmarkedAyahIds(userId)
                    if (remote.isNotEmpty()) {
                        _bookmarkedAyahIds.value = _bookmarkedAyahIds.value + remote
                    }
                } catch (_: Exception) { }
            }
        }
    }

    fun toggleBookmark(ayahId: Int) {
        viewModelScope.launch {
            // Always persist locally via DataStore
            userPreferences.toggleLocalBookmark(ayahId)
            _bookmarkedAyahIds.value = userPreferences.bookmarkedAyahIds.first()

            // For real users, also sync to Supabase
            val userId = currentUserId
            if (userId != null && !isDemoUser) {
                quranRepository.toggleBookmark(userId, ayahId)
            }
        }
    }

    fun explainAyah(ayah: Ayah) {
        _explainAyahId.value = ayah.id
        _explanation.value = null
        _isExplaining.value = true
        viewModelScope.launch {
            val lang = userPreferences.appLanguage.first()
            val translationHint = _regionalTranslations.value[ayah.surahId * 1000 + ayah.ayahNumber]
                ?: ayah.translationEn
            val prompt = "Explain this Qur'an verse briefly (3-4 simple sentences) in ${lang.aiLanguageInstruction}. Give historical context, simple Arabic root insight if helpful, and main lesson:\n\nArabic: ${ayah.arabicText}\nTranslation: $translationHint"
            val result = askChatbotUseCase(prompt)
            _explanation.value = result.getOrElse {
                it.message ?: "Could not load explanation. Please try again."
            }
            _isExplaining.value = false
        }
    }

    fun dismissExplanation() {
        _explainAyahId.value = null
        _explanation.value = null
    }

    fun loadAudio(surahId: Int, reciterId: Int) {
        viewModelScope.launch {
            _isAudioLoading.value = true
            _audioError.value = null
            _audioUrl.value = null
            val result = quranRepository.getSurahAudioUrl(reciterId, surahId)
            if (result.isSuccess) {
                _audioUrl.value = result.getOrNull()
            } else {
                _audioError.value = "Audio unavailable offline. Check internet and tap Retry."
            }
            _isAudioLoading.value = false
        }
    }

    fun retryAudio() {
        if (currentSurahId > 0) {
            loadAudio(currentSurahId, _selectedReciter.value.id)
        }
    }

    fun selectReciter(reciter: Reciter) {
        _selectedReciter.value = reciter
        if (currentSurahId > 0) {
            loadAudio(currentSurahId, reciter.id)
        }
    }

    // Recitation states
    val recitationState = speechRecognizer.state
    
    private val _alignedWords = MutableStateFlow<List<AlignedWord>?>(null)
    val alignedWords: StateFlow<List<AlignedWord>?> = _alignedWords.asStateFlow()
    
    private val _recitationScore = MutableStateFlow<Float?>(null)
    val recitationScore: StateFlow<Float?> = _recitationScore.asStateFlow()
    
    private val _recitationFeedback = MutableStateFlow<String?>(null)
    val recitationFeedback: StateFlow<String?> = _recitationFeedback.asStateFlow()
    
    private val _isFeedbackLoading = MutableStateFlow(false)
    val isFeedbackLoading: StateFlow<Boolean> = _isFeedbackLoading.asStateFlow()
    
    private val _activeRecitationAyahId = MutableStateFlow<Int?>(null)
    val activeRecitationAyahId: StateFlow<Int?> = _activeRecitationAyahId.asStateFlow()

    init {
        viewModelScope.launch {
            userPreferences.appLanguage.collectLatest { lang ->
                _regionalTranslations.value = emptyMap()
                if (_activeJuz.value == null && currentSurahId > 0) {
                    loadRegionalTranslationsForSurah(currentSurahId, lang)
                }
            }
        }
        viewModelScope.launch {
            speechRecognizer.state.collect { state ->
                if (state is SpeechState.Success) {
                    val ayahId = _activeRecitationAyahId.value
                    if (ayahId != null) {
                        val ayah = _ayahs.value.find { it.id == ayahId }
                        if (ayah != null) {
                            val resolvedName = _surahMap.value[ayah.surahId]?.nameRoman
                                ?: _audioSurahName.value.ifBlank { "Surah ${ayah.surahId}" }
                            handleSpeechSuccess(resolvedName, ayah.surahId, ayah, state.text)
                        }
                    }
                }
            }
        }
    }

    fun startRecitation(ayahId: Int) {
        _activeRecitationAyahId.value = ayahId
        _alignedWords.value = null
        _recitationScore.value = null
        _recitationFeedback.value = null
        speechRecognizer.reset()
        speechRecognizer.startListening()
    }
    
    fun stopRecitation() {
        speechRecognizer.stopListening()
    }
    
    fun resetRecitation() {
        _activeRecitationAyahId.value = null
        _alignedWords.value = null
        _recitationScore.value = null
        _recitationFeedback.value = null
        speechRecognizer.reset()
    }
    
    private fun handleSpeechSuccess(surahName: String, surahId: Int, ayah: Ayah, transcribedText: String) {
        viewModelScope.launch {
            _isFeedbackLoading.value = true
            
            // Step 1: Compare text & calculate score
            val (aligned, score) = RecitationFeedbackEngine.analyzeRecitation(ayah.arabicText, transcribedText)
            _alignedWords.value = aligned
            _recitationScore.value = score
            
            // Step 2: Get AI tips if needed
            var feedback = "Excellent! You recited this verse perfectly."
            if (score < 90f && transcribedText.isNotBlank()) {
                val prompt = RecitationFeedbackEngine.buildFeedbackPrompt(
                    surahName = surahName,
                    ayahNumber = ayah.ayahNumber,
                    referenceText = ayah.arabicText,
                    transcribedText = transcribedText,
                    alignedWords = aligned
                )
                val result = askChatbotUseCase(prompt)
                feedback = result.getOrElse { "Nice attempt! Keep practicing to improve your pronunciation." }
            } else if (transcribedText.isBlank()) {
                feedback = "No speech detected. Please speak clearly into the microphone."
            }
            _recitationFeedback.value = feedback
            _isFeedbackLoading.value = false
            
            // Step 3: Save recitation log & record study time
            if (transcribedText.isNotBlank()) {
                userPreferences.addStudyMinutes(1)
                userPreferences.updateStreak()
            }
            val userId = currentUserId
            if (userId != null) {
                submitRecitationUseCase(
                    userId = userId,
                    surahId = surahId,
                    ayahId = ayah.id,
                    transcribedText = transcribedText,
                    accuracyScore = score,
                    tipAi = feedback
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        speechRecognizer.destroy()
    }
}
