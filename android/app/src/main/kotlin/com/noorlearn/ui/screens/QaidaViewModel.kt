package com.noorlearn.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noorlearn.data.local.preferences.UserPreferencesDataStore
import com.noorlearn.data.repository.QaidaRepository
import com.noorlearn.domain.model.QaidaChapter
import com.noorlearn.domain.model.QaidaQuizQuestion
import com.noorlearn.domain.model.generateChapterQuiz
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * UI state for the 17-chapter Noorani Qaida book reader, audio player, and listening quiz.
 */
data class QaidaUiState(
    val bookTitle: String = "Noorani Qaida",
    val chapters: List<QaidaChapter> = emptyList(),
    val selectedChapterNumber: Int? = null,
    val completedChapters: Set<Int> = emptySet(),
    val lastChapterNumber: Int = 1,
    val playbackSpeed: Float = 1.0f,
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val quizQuestions: List<QaidaQuizQuestion> = emptyList()
) {
    val selectedChapter: QaidaChapter?
        get() = selectedChapterNumber?.let { target ->
            chapters.firstOrNull { it.chapterNumber == target }
        }
}

@HiltViewModel
class QaidaViewModel @Inject constructor(
    private val qaidaRepository: QaidaRepository,
    private val userPreferences: UserPreferencesDataStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(QaidaUiState())
    val uiState: StateFlow<QaidaUiState> = _uiState.asStateFlow()

    init {
        loadCurriculum()
        observeProgress()
    }

    fun retryLoad() {
        loadCurriculum()
    }

    private fun loadCurriculum() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val book = qaidaRepository.getBook()
                _uiState.update {
                    it.copy(
                        bookTitle = book.title,
                        chapters = book.chapters,
                        isLoading = false,
                        errorMessage = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.localizedMessage ?: "Failed to load Noorani Qaida lessons."
                    )
                }
            }
        }
    }

    private fun observeProgress() {
        viewModelScope.launch {
            userPreferences.completedQaidaChapters.collectLatest { completed ->
                _uiState.update { it.copy(completedChapters = completed) }
            }
        }
        viewModelScope.launch {
            userPreferences.lastQaidaChapter.collectLatest { lastChapter ->
                _uiState.update { it.copy(lastChapterNumber = lastChapter) }
            }
        }
    }

    fun openChapter(chapterNumber: Int) {
        _uiState.update {
            it.copy(
                selectedChapterNumber = chapterNumber,
                quizQuestions = emptyList()
            )
        }
        viewModelScope.launch {
            userPreferences.saveLastQaidaChapter(chapterNumber)
            userPreferences.updateStreak()
        }
    }

    fun closeChapter() {
        _uiState.update { it.copy(selectedChapterNumber = null, quizQuestions = emptyList()) }
    }

    fun openAdjacentChapter(offset: Int) {
        val current = _uiState.value.selectedChapterNumber ?: return
        val chapters = _uiState.value.chapters
        val currentIdx = chapters.indexOfFirst { it.chapterNumber == current }
        if (currentIdx < 0) return
        val nextChapter = chapters.getOrNull(currentIdx + offset) ?: return
        openChapter(nextChapter.chapterNumber)
    }

    fun toggleChapterCompleted(chapterNumber: Int) {
        viewModelScope.launch {
            val completed = userPreferences.toggleQaidaChapterCompleted(chapterNumber)
            if (completed) {
                userPreferences.addStudyMinutes(3)
                userPreferences.updateStreak()
            }
        }
    }

    fun cyclePlaybackSpeed() {
        _uiState.update { state ->
            val nextSpeed = when (state.playbackSpeed) {
                1.0f -> 0.75f
                0.75f -> 1.25f
                else -> 1.0f
            }
            state.copy(playbackSpeed = nextSpeed)
        }
    }

    fun startQuiz(chapter: QaidaChapter) {
        val questions = generateChapterQuiz(chapter, maxQuestions = 5)
        _uiState.update { it.copy(quizQuestions = questions) }
    }

    fun dismissQuiz() {
        _uiState.update { it.copy(quizQuestions = emptyList()) }
    }

    fun recordQuizCompletion(chapterNumber: Int, score: Int, total: Int) {
        viewModelScope.launch {
            userPreferences.addStudyMinutes(2)
            userPreferences.updateStreak()
            if (total > 0 && score * 5 >= total * 3) {
                userPreferences.markQaidaChapterCompleted(chapterNumber)
            }
        }
    }
}
