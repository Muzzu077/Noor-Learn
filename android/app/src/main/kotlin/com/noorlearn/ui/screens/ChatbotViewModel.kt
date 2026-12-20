package com.noorlearn.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noorlearn.BuildConfig
import com.noorlearn.data.local.OfflineComfortFaq
import com.noorlearn.data.local.WorshipContentTranslations
import com.noorlearn.data.local.dao.ChatDao
import com.noorlearn.data.local.entity.ChatMessageEntity
import com.noorlearn.data.local.preferences.UserPreferencesDataStore
import com.noorlearn.data.speech.AndroidSpeechRecognizer
import com.noorlearn.data.speech.SpeechState
import com.noorlearn.domain.model.AppLanguage
import com.noorlearn.domain.model.ChatTurn
import com.noorlearn.domain.usecase.AskChatbotUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChatMessage(
    val id: String = java.util.UUID.randomUUID().toString(),
    val text: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

@HiltViewModel
class ChatbotViewModel @Inject constructor(
    private val askChatbotUseCase: AskChatbotUseCase,
    private val supabaseClient: SupabaseClient,
    private val speechRecognizer: AndroidSpeechRecognizer,
    private val chatDao: ChatDao,
    userPreferences: UserPreferencesDataStore
) : ViewModel() {

    companion object {
        private const val MAX_STORED_MESSAGES = 50
        private const val MAX_HISTORY_TURNS = 8
    }

    val isSignedIn: StateFlow<Boolean> = combine(
        supabaseClient.auth.sessionStatus,
        userPreferences.userId
    ) { status, savedId ->
        status is SessionStatus.Authenticated || (BuildConfig.DEBUG && savedId?.startsWith("demo") == true)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    val speechState: StateFlow<SpeechState> = speechRecognizer.state

    init {
        loadPersistedHistory()
    }

    private fun loadPersistedHistory() {
        viewModelScope.launch {
            runCatching {
                val cached = chatDao.getRecentMessages(MAX_STORED_MESSAGES)
                if (cached.isNotEmpty() && _messages.value.isEmpty()) {
                    _messages.value = cached.map { entity ->
                        ChatMessage(
                            id = entity.id,
                            text = entity.content,
                            isUser = entity.role == "user",
                            timestamp = entity.timestamp
                        )
                    }
                }
            }
        }
    }

    private suspend fun persistMessage(message: ChatMessage) {
        runCatching {
            chatDao.insertMessage(
                ChatMessageEntity(
                    id = message.id,
                    role = if (message.isUser) "user" else "assistant",
                    content = message.text,
                    timestamp = message.timestamp
                )
            )
        }
    }

    fun startVoiceInput(language: AppLanguage) {
        speechRecognizer.startListening(language.speechLocaleTag)
    }

    fun stopVoiceInput() {
        speechRecognizer.stopListening()
    }

    fun resetVoiceInput() {
        speechRecognizer.reset()
    }

    override fun onCleared() {
        super.onCleared()
        speechRecognizer.stopListening()
        speechRecognizer.reset()
    }

    fun showOfflineFaq(faq: OfflineComfortFaq, language: AppLanguage = AppLanguage.ENGLISH) {
        val localizedQuestion = WorshipContentTranslations.faqQuestion(faq, language)
        val localizedAnswer = WorshipContentTranslations.faqAnswer(faq, language)
        val userMsg = ChatMessage(text = localizedQuestion, isUser = true)
        val formattedAnswer = buildString {
            append(localizedAnswer)
            if (faq.ayahOrDua.isNotBlank()) {
                append("\n\n")
                append(faq.ayahOrDua)
            }
        }
        val aiMsg = ChatMessage(text = formattedAnswer, isUser = false, timestamp = userMsg.timestamp + 1)
        _messages.value = (_messages.value + userMsg + aiMsg).takeLast(MAX_STORED_MESSAGES)
        viewModelScope.launch {
            persistMessage(userMsg)
            persistMessage(aiMsg)
        }
    }

    fun sendMessage(question: String) {
        if (question.isBlank() || _isLoading.value) return

        val recentHistory = _messages.value
            .takeLast(MAX_HISTORY_TURNS)
            .map { msg ->
                ChatTurn(
                    role = if (msg.isUser) "user" else "assistant",
                    content = msg.text
                )
            }

        val userMessage = ChatMessage(text = question.trim(), isUser = true)
        _messages.value = (_messages.value + userMessage).takeLast(MAX_STORED_MESSAGES)

        viewModelScope.launch {
            persistMessage(userMessage)
            _isLoading.value = true
            val result = askChatbotUseCase(question.trim(), recentHistory)

            val replyText = if (result.isSuccess) {
                result.getOrNull() ?: "Error parsing response."
            } else {
                result.exceptionOrNull()?.message
                    ?: "Sorry, I could not process your request. Check your connection."
            }
            val assistantMessage = ChatMessage(text = replyText, isUser = false)
            _messages.value = (_messages.value + assistantMessage).takeLast(MAX_STORED_MESSAGES)
            persistMessage(assistantMessage)
            _isLoading.value = false
        }
    }

    fun clearChat() {
        _messages.value = emptyList()
        viewModelScope.launch {
            runCatching { chatDao.clearAllMessages() }
        }
    }
}
