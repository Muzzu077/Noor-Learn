package com.noorlearn.data.local.entity

import androidx.room.Entity

@Entity(
    tableName = "ayah_translations",
    primaryKeys = ["surahId", "ayahNumber", "languageCode"]
)
data class AyahTranslationEntity(
    val surahId: Int,
    val ayahNumber: Int,
    val languageCode: String,
    val translatedText: String
)
