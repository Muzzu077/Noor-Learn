package com.noorlearn.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noorlearn.BuildConfig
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

        val currentMessages = (_messages.value + ChatMessage(text = question.trim(), isUser = true))
            .takeLast(MAX_STORED_MESSAGES)
        _messages.value = currentMessages

        viewModelScope.launch {
            _isLoading.value = true
            val result = askChatbotUseCase(question.trim(), recentHistory)

            val replyText = if (result.isSuccess) {
                result.getOrNull() ?: "Error parsing response."
            } else {
                result.exceptionOrNull()?.message
                    ?: "Sorry, I could not process your request. Check your connection."
            }
            _messages.value = (_messages.value + ChatMessage(text = replyText, isUser = false))
                .takeLast(MAX_STORED_MESSAGES)
            _isLoading.value = false
        }
    }

    fun clearChat() {
        _messages.value = emptyList()
    }
}
