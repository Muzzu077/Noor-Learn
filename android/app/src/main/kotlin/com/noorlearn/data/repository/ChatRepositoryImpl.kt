package com.noorlearn.data.repository

import com.noorlearn.data.remote.EdgeFunctionService
import com.noorlearn.domain.model.ChatTurn
import com.noorlearn.domain.repository.ChatRepository
import javax.inject.Inject

class ChatRepositoryImpl @Inject constructor(
    private val edgeFunctionService: EdgeFunctionService
) : ChatRepository {

    override suspend fun askQuestion(
        question: String,
        history: List<ChatTurn>
    ): Result<String> {
        return edgeFunctionService.askChatbot(question, history)
    }
}
