package com.noorlearn.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.noorlearn.domain.model.ChatTurn
import com.noorlearn.domain.usecase.AskChatbotUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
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
    private val askChatbotUseCase: AskChatbotUseCase
) : ViewModel() {

    companion object {
        private const val MAX_STORED_MESSAGES = 50
        private const val MAX_HISTORY_TURNS = 8
    }

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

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
