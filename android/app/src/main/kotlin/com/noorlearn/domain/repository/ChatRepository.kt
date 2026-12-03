package com.noorlearn.domain.repository

import com.noorlearn.domain.model.ChatTurn

interface ChatRepository {
    suspend fun askQuestion(
        question: String,
        history: List<ChatTurn> = emptyList()
    ): Result<String>
}
