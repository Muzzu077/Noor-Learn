package com.noorlearn.data.local

import com.noorlearn.domain.model.VocabularyWord

private val DIACRITICS_REGEX = Regex("[\u0610-\u061A\u064B-\u065F\u0670\u06D6-\u06ED\u0640]")
private val NON_ARABIC_EDGE_REGEX = Regex("^[^\\p{InArabic}]+|[^\\p{InArabic}]+$")

private val COMMON_ARABIC_PREFIXES = listOf("وال", "فال", "بال", "كال", "لل", "ال", "و", "ف", "ب", "ل", "ك")

/**
 * Strips Quranic tashkeel/ornaments and normalizes hamza/alef variants so vocabulary words
 * can be matched accurately against Uthmani Qur'anic tokens.
 */
fun normalizeArabicToken(raw: String): String {
    val stripped = raw
        .replace(DIACRITICS_REGEX, "")
        .replace('أ', 'ا')
        .replace('إ', 'ا')
        .replace('آ', 'ا')
        .replace('ٱ', 'ا')
        .replace('ى', 'ي')
        .replace('ة', 'ه')
        .replace(NON_ARABIC_EDGE_REGEX, "")
        .trim()
    return stripped
}

private fun candidateStems(normalized: String): Set<String> {
    if (normalized.isEmpty()) return emptySet()
    val out = mutableSetOf(normalized)
    COMMON_ARABIC_PREFIXES.forEach { prefix ->
        if (normalized.startsWith(prefix) && normalized.length - prefix.length >= 2) {
            out.add(normalized.removePrefix(prefix))
        }
    }
    return out
}

/**
 * Builds a fast normalized-lemma index mapping normalized Arabic keys to catalog [VocabularyWord]s.
 */
fun buildVocabLookupIndex(catalog: List<VocabularyWord>): Map<String, VocabularyWord> {
    val index = LinkedHashMap<String, VocabularyWord>()
    catalog.forEach { word ->
        val norm = normalizeArabicToken(word.arabic)
        if (norm.length >= 2 && !index.containsKey(norm)) {
            index[norm] = word
        }
        val bare = if (norm.startsWith("ال") && norm.length > 3) norm.removePrefix("ال") else null
        if (bare != null && !index.containsKey(bare)) {
            index[bare] = word
        }
    }
    return index
}

/**
 * Returns distinct [VocabularyWord] entries matched inside an Arabic Qur'anic verse.
 */
fun matchVocabularyWordsInAyah(
    ayahArabic: String,
    lookupIndex: Map<String, VocabularyWord>
): List<VocabularyWord> {
    if (ayahArabic.isBlank() || lookupIndex.isEmpty()) return emptyList()
    val matched = LinkedHashMap<Int, VocabularyWord>()
    val tokens = ayahArabic.split(Regex("\\s+"))
    for (token in tokens) {
        val norm = normalizeArabicToken(token)
        if (norm.length < 2) continue
        for (stem in candidateStems(norm)) {
            val hit = lookupIndex[stem]
            if (hit != null) {
                matched[hit.id] = hit
                break
            }
        }
    }
    return matched.values.toList()
}

/**
 * Computes percentage (0..100) of distinct normalized tokens across sample verses recognized
 * via the learner's catalog or mastered word set.
 */
fun computeVerseWordCoveragePercent(
    sampleAyahsArabic: List<String>,
    lookupIndex: Map<String, VocabularyWord>,
    masteredOnlyIds: Set<Int>? = null
): Int {
    val uniqueTokens = sampleAyahsArabic
        .flatMap { it.split(Regex("\\s+")) }
        .map { normalizeArabicToken(it) }
        .filter { it.length >= 2 }
        .toSet()
    if (uniqueTokens.isEmpty()) return 0

    var recognized = 0
    for (token in uniqueTokens) {
        val hit = candidateStems(token).firstNotNullOfOrNull { stem -> lookupIndex[stem] }
        if (hit != null && (masteredOnlyIds == null || hit.id in masteredOnlyIds)) {
            recognized++
        }
    }
    return ((recognized * 100f) / uniqueTokens.size.toFloat()).toInt().coerceIn(0, 100)
}
