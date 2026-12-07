package com.noorlearn.domain.model

data class VocabularyWord(
    val id: Int,
    val arabic: String,
    val transliteration: String,
    val english: String,
    val meaningTe: String = "",
    val meaningHi: String = "",
    val meaningTa: String = "",
    val meaningUr: String = "",
    val occurrences: Int,
    val exampleArabic: String,
    val exampleTranslation: String,
    val exampleTe: String = "",
    val exampleHi: String = "",
    val exampleTa: String = "",
    val exampleUr: String = "",
    val isMastered: Boolean = false,
    val category: String = "Qur'anic Foundations",
    val rootLetters: String = "",
    val ttsText: String = arabic,
    val audioUrl: String? = null,
    val isDueForReview: Boolean = true,
    val reviewIntervalDays: Int = 0
) {
    fun meaningFor(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> english
        AppLanguage.TELUGU -> meaningTe.ifBlank { english }
        AppLanguage.HINDI -> meaningHi.ifBlank { english }
        AppLanguage.TAMIL -> meaningTa.ifBlank { english }
        AppLanguage.URDU -> meaningUr.ifBlank { english }
    }

    fun exampleTranslationFor(language: AppLanguage): String = when (language) {
        AppLanguage.ENGLISH -> exampleTranslation
        AppLanguage.TELUGU -> exampleTe.ifBlank { exampleTranslation }
        AppLanguage.HINDI -> exampleHi.ifBlank { exampleTranslation }
        AppLanguage.TAMIL -> exampleTa.ifBlank { exampleTranslation }
        AppLanguage.URDU -> exampleUr.ifBlank { exampleTranslation }
    }
}
