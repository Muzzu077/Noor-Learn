package com.noorlearn.domain.model

import kotlinx.serialization.Serializable

/**
 * Root container for the bundled 17-chapter Noorani Qaida curriculum.
 */
@Serializable
data class QaidaBook(
    val version: Int = 1,
    val title: String = "Noorani Qaida",
    val chapters: List<QaidaChapter> = emptyList()
)

/**
 * Single chapter (Lesson 1–17) in the Noorani Qaida curriculum.
 */
@Serializable
data class QaidaChapter(
    val chapterNumber: Int,
    val title: String,
    val arabicTitle: String,
    val subtitle: String = "",
    val ruleExplanation: String = "",
    val items: List<QaidaItem> = emptyList()
)

/**
 * Individual letter, compound form, vowel drill, or Tajweed word/phrase card.
 */
@Serializable
data class QaidaItem(
    val id: String,
    val arabic: String,
    val transliteration: String,
    val pronunciationTip: String = "",
    val ruleTag: String = "",
    val audioAssets: List<String> = emptyList(),
    val audioUrls: List<String> = emptyList(),
    val ttsText: String = arabic
) {
    /** URIs playable sequentially by Media3 ExoPlayer (offline assets prioritized over remote Qari clips). */
    val playableMediaUris: List<String>
        get() = when {
            audioAssets.isNotEmpty() -> audioAssets.map { "asset:///$it" }
            audioUrls.isNotEmpty() -> audioUrls
            else -> emptyList()
        }

    val hasRecordedAudio: Boolean
        get() = audioAssets.isNotEmpty() || audioUrls.isNotEmpty()

    val isOfflineAudio: Boolean
        get() = audioAssets.isNotEmpty()

    val isRemoteAudio: Boolean
        get() = audioAssets.isEmpty() && audioUrls.isNotEmpty()
}

/**
 * Single multiple-choice listening question for a Noorani Qaida chapter quiz.
 */
data class QaidaQuizQuestion(
    val target: QaidaItem,
    val options: List<QaidaItem>
)

/**
 * Builds up to [maxQuestions] distinct "Listen & Pick" questions with 4 unique options per question.
 */
internal fun generateChapterQuiz(
    chapter: QaidaChapter,
    maxQuestions: Int = 5
): List<QaidaQuizQuestion> {
    val distinctItems = chapter.items.distinctBy { it.arabic.trim() }
    if (distinctItems.size < 2) return emptyList()

    val optionCount = minOf(4, distinctItems.size)
    val targets = distinctItems.shuffled().take(minOf(maxQuestions, distinctItems.size))

    return targets.map { target ->
        val distractors = distinctItems
            .filter { it.id != target.id }
            .shuffled()
            .take(optionCount - 1)
        QaidaQuizQuestion(
            target = target,
            options = (listOf(target) + distractors).shuffled()
        )
    }
}
