package com.noorlearn.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.noorlearn.domain.model.RecitationLog

@Entity(tableName = "recitation_logs")
data class RecitationLogEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val surahId: Int,
    val ayahId: Int,
    val transcribedText: String,
    val accuracyScore: Float,
    val feedbackText: String?,
    val timestamp: Long
) {
    fun toDomain(): RecitationLog = RecitationLog(
        id = id,
        userId = userId,
        ayahId = ayahId,
        transcribedText = transcribedText,
        accuracyScore = accuracyScore,
        feedbackText = feedbackText,
        createdAt = timestamp.toString()
    )
}
