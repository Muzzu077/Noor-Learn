package com.noorlearn.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noorlearn.data.local.ParaStoriesData
import com.noorlearn.domain.model.Prophet
import com.noorlearn.domain.model.ParaStory
import com.noorlearn.domain.repository.ProphetRepository
import com.noorlearn.domain.usecase.AskChatbotUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProphetStoriesViewModel @Inject constructor(
    private val prophetRepository: ProphetRepository,
    private val askChatbotUseCase: AskChatbotUseCase
) : ViewModel() {

    private val _prophets = MutableStateFlow<List<Prophet>>(emptyList())
    val prophets: StateFlow<List<Prophet>> = _prophets.asStateFlow()

    private val _paraStories = MutableStateFlow<List<ParaStory>>(emptyList())
    val paraStories: StateFlow<List<ParaStory>> = _paraStories.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Explain Story state
    private val _explainProphetId = MutableStateFlow<Int?>(null)
    val explainProphetId: StateFlow<Int?> = _explainProphetId.asStateFlow()

    private val _explanation = MutableStateFlow<String?>(null)
    val explanation: StateFlow<String?> = _explanation.asStateFlow()

    private val _isExplaining = MutableStateFlow(false)
    val isExplaining: StateFlow<Boolean> = _isExplaining.asStateFlow()

    private val staticStories = ParaStoriesData.ALL_JUZ_STORIES

    init {
        loadProphets()
        loadParaStories()
    }

    private fun loadProphets() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _prophets.value = prophetRepository.getProphetStories()
            } catch (e: Exception) {
                // Handle error
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun loadParaStories() {
        _paraStories.value = staticStories
    }

    fun explainProphetStory(prophet: Prophet) {
        _explainProphetId.value = prophet.id
        _explanation.value = null
        _isExplaining.value = true
        viewModelScope.launch {
            val prompt = "Explain the key lessons and historical background of the story of Prophet ${prophet.name} (${prophet.arabicName}) briefly (3-4 sentences). Outline the relevance to our daily life:\n\nSummary: ${prophet.summary}\nPeriod: ${prophet.period}\n\nKeep it simple and practical."
            val result = askChatbotUseCase(prompt)
            _explanation.value = result.getOrElse { "Could not load explanation. Please try again." }
            _isExplaining.value = false
        }
    }

    fun dismissExplanation() {
        _explainProphetId.value = null
        _explanation.value = null
    }
}
