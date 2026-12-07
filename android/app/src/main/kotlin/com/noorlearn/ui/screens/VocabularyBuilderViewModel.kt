package com.noorlearn.ui.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noorlearn.data.local.preferences.UserPreferencesDataStore
import com.noorlearn.domain.model.AppLanguage
import com.noorlearn.domain.model.VocabularyWord
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import javax.inject.Inject

@Serializable
private data class VocabularyCatalogDto(
    val version: Int = 1,
    val words: List<VocabularyEntryDto> = emptyList()
)

@Serializable
private data class VocabularyEntryDto(
    val id: Int,
    val arabic: String,
    val transliteration: String,
    val english: String,
    val meaningTe: String = "",
    val meaningHi: String = "",
    val meaningTa: String = "",
    val meaningUr: String = "",
    val category: String = "Qur'anic Foundations",
    val rootLetters: String = "",
    val occurrences: Int = 0,
    val exampleArabic: String = "",
    val exampleTranslation: String = "",
    val exampleTe: String = "",
    val exampleHi: String = "",
    val exampleTa: String = "",
    val exampleUr: String = "",
    val ttsText: String = "",
    val audioUrl: String? = null
)

data class VocabQuizQuestion(
    val word: VocabularyWord,
    val options: List<String>,
    val correctOption: String
)

private val vocabJson = Json { ignoreUnknownKeys = true; isLenient = true }

internal fun parseVocabularyCatalog(rawJson: String): List<VocabularyWord> {
    if (rawJson.isBlank()) return emptyList()
    val payload = vocabJson.decodeFromString(VocabularyCatalogDto.serializer(), rawJson)
    return payload.words.map { dto ->
        VocabularyWord(
            id = dto.id,
            arabic = dto.arabic,
            transliteration = dto.transliteration,
            english = dto.english,
            meaningTe = dto.meaningTe,
            meaningHi = dto.meaningHi,
            meaningTa = dto.meaningTa,
            meaningUr = dto.meaningUr,
            occurrences = dto.occurrences,
            exampleArabic = dto.exampleArabic,
            exampleTranslation = dto.exampleTranslation,
            exampleTe = dto.exampleTe,
            exampleHi = dto.exampleHi,
            exampleTa = dto.exampleTa,
            exampleUr = dto.exampleUr,
            category = dto.category,
            rootLetters = dto.rootLetters,
            ttsText = dto.ttsText.ifBlank { dto.arabic },
            audioUrl = dto.audioUrl
        )
    }
}

internal fun buildVocabQuizQuestions(
    pool: List<VocabularyWord>,
    allWords: List<VocabularyWord>,
    questionCount: Int = 5,
    language: AppLanguage = AppLanguage.ENGLISH
): List<VocabQuizQuestion> {
    val activePool = if (pool.size >= 4) pool else allWords
    if (activePool.size < 4 || allWords.size < 4) return emptyList()

    val targets = activePool.shuffled().take(questionCount.coerceAtMost(activePool.size))
    return targets.map { target ->
        val correctText = target.meaningFor(language)
        val distractors = allWords
            .asSequence()
            .filter { it.id != target.id }
            .map { it.meaningFor(language) }
            .filter { it != correctText }
            .distinct()
            .shuffled()
            .take(3)
            .toList()
        val options = (distractors + correctText).shuffled()
        VocabQuizQuestion(
            word = target,
            options = options,
            correctOption = correctText
        )
    }
}

private fun loadVocabularyFromAssets(context: Context): List<VocabularyWord> {
    return try {
        val raw = context.assets.open("arabic_vocabulary.json").bufferedReader().use { it.readText() }
        parseVocabularyCatalog(raw)
    } catch (_: Exception) {
        emptyList()
    }
}

@HiltViewModel
class VocabularyBuilderViewModel internal constructor(
    private val userPreferences: UserPreferencesDataStore,
    catalogProvider: () -> List<VocabularyWord>
) : ViewModel() {

    @Inject
    constructor(
        userPreferences: UserPreferencesDataStore,
        @ApplicationContext context: Context
    ) : this(
        userPreferences = userPreferences,
        catalogProvider = { loadVocabularyFromAssets(context) }
    )

    private val baseWords: List<VocabularyWord> = catalogProvider()

    private val _words = MutableStateFlow<List<VocabularyWord>>(emptyList())
    val words: StateFlow<List<VocabularyWord>> = _words.asStateFlow()

    private val _selectedFilter = MutableStateFlow("All")
    val selectedFilter: StateFlow<String> = _selectedFilter.asStateFlow()

    private val _quizQuestions = MutableStateFlow<List<VocabQuizQuestion>>(emptyList())
    val quizQuestions: StateFlow<List<VocabQuizQuestion>> = _quizQuestions.asStateFlow()

    val categories: List<String> = listOf("All", "Due Today") + baseWords.map { it.category }.distinct()

    init {
        viewModelScope.launch {
            combine(
                userPreferences.masteredVocabIds,
                userPreferences.vocabReviewStates
            ) { masteredIds, reviewStates ->
                val today = UserPreferencesDataStore.currentEpochDayUtc()
                baseWords.map { word ->
                    val review = reviewStates[word.id]
                    val isDue = review == null || today >= review.first
                    word.copy(
                        isMastered = masteredIds.contains(word.id),
                        isDueForReview = isDue,
                        reviewIntervalDays = review?.second ?: 0
                    )
                }
            }.collectLatest { updated ->
                _words.value = updated
            }
        }
    }

    fun selectFilter(filter: String) {
        _selectedFilter.value = filter
    }

    fun toggleMastery(wordId: Int) {
        viewModelScope.launch {
            userPreferences.toggleVocabMastery(wordId)
            userPreferences.updateStreak()
        }
    }

    fun recordStudyOutcome(wordId: Int, remembered: Boolean) {
        viewModelScope.launch {
            userPreferences.recordVocabReview(wordId, remembered)
            userPreferences.completeDailyJourneyTask("vocab_review")
            userPreferences.updateStreak()
        }
    }

    fun startQuiz(filteredWords: List<VocabularyWord>, language: AppLanguage = AppLanguage.ENGLISH) {
        _quizQuestions.value = buildVocabQuizQuestions(
            pool = filteredWords,
            allWords = _words.value.ifEmpty { baseWords },
            questionCount = 5,
            language = language
        )
    }

    fun dismissQuiz() {
        _quizQuestions.value = emptyList()
    }
}
