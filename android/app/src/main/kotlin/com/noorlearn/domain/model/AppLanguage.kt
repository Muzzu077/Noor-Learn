package com.noorlearn.domain.model

import java.util.Locale

enum class AppLanguage(
    val code: String,
    val nativeName: String,
    val englishName: String,
    val bcp47Tag: String,
    val speechLocaleTag: String,
    val quranComTranslationId: Int?,
    val aiLanguageInstruction: String
) {
    ENGLISH(
        code = "en",
        nativeName = "English",
        englishName = "English",
        bcp47Tag = "en-IN",
        speechLocaleTag = "en-IN",
        quranComTranslationId = null,
        aiLanguageInstruction = "English"
    ),
    TELUGU(
        code = "te",
        nativeName = "తెలుగు",
        englishName = "Telugu",
        bcp47Tag = "te-IN",
        speechLocaleTag = "te-IN",
        quranComTranslationId = 227,
        aiLanguageInstruction = "Telugu (తెలుగు) using natural conversational Telugu script"
    ),
    HINDI(
        code = "hi",
        nativeName = "हिन्दी",
        englishName = "Hindi",
        bcp47Tag = "hi-IN",
        speechLocaleTag = "hi-IN",
        quranComTranslationId = 122,
        aiLanguageInstruction = "Hindi (हिन्दी) using natural conversational Devanagari Hindi"
    ),
    TAMIL(
        code = "ta",
        nativeName = "தமிழ்",
        englishName = "Tamil",
        bcp47Tag = "ta-IN",
        speechLocaleTag = "ta-IN",
        quranComTranslationId = 229,
        aiLanguageInstruction = "Tamil (தமிழ்) using natural conversational Tamil script"
    ),
    URDU(
        code = "ur",
        nativeName = "اردو",
        englishName = "Urdu",
        bcp47Tag = "ur-PK",
        speechLocaleTag = "ur-IN",
        quranComTranslationId = 234,
        aiLanguageInstruction = "Urdu (اردو) using clear respectful Urdu script"
    );

    fun toTtsLocale(): Locale = Locale.forLanguageTag(bcp47Tag)

    fun toSpeechLocale(): Locale = Locale.forLanguageTag(speechLocaleTag)

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code.equals(code?.trim(), ignoreCase = true) } ?: ENGLISH
    }
}
