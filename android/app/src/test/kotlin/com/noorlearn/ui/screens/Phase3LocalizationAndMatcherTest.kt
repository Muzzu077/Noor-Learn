package com.noorlearn.ui.screens

import com.noorlearn.data.local.DuaEmotionCategory
import com.noorlearn.data.local.DuasRegionalTranslations
import com.noorlearn.data.local.HABIT_SHIELD_OPTIONS
import com.noorlearn.data.local.OFFLINE_HEART_FAQS
import com.noorlearn.data.local.ONBOARDING_BASELINE_OPTIONS
import com.noorlearn.data.local.ONBOARDING_STRUGGLE_OPTIONS
import com.noorlearn.data.local.SALAH_TWO_RAKAH_STEPS
import com.noorlearn.data.local.WUDU_STEPS
import com.noorlearn.data.local.WorshipContentTranslations
import com.noorlearn.data.local.buildVocabLookupIndex
import com.noorlearn.data.local.computeVerseWordCoveragePercent
import com.noorlearn.data.local.matchVocabularyWordsInAyah
import com.noorlearn.data.local.normalizeArabicToken
import com.noorlearn.domain.model.AppLanguage
import com.noorlearn.domain.model.VocabularyWord
import com.noorlearn.ui.localization.UniversalUiTranslator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase3LocalizationAndMatcherTest {

    @Test
    fun `normalizeArabicToken strips diacritics and matches hamza variants`() {
        assertEquals("الحمد", normalizeArabicToken("الْحَمْدُ"))
        assertEquals("الله", normalizeArabicToken("اللَّهِ"))
        assertEquals("الي", normalizeArabicToken("إِلَىٰ"))
    }

    @Test
    fun `word-to-verse matcher finds vocabulary words with prefixes and computes coverage`() {
        val sampleCatalog = listOf(
            VocabularyWord(1, "رَحْمَةٌ", "Rahmah", "Mercy", occurrences = 114, exampleArabic = "", exampleTranslation = ""),
            VocabularyWord(2, "الْحَمْدُ", "Al-Hamd", "All Praise", occurrences = 43, exampleArabic = "", exampleTranslation = ""),
            VocabularyWord(3, "اللَّهُ", "Allah", "God / Allah", occurrences = 2699, exampleArabic = "", exampleTranslation = ""),
            VocabularyWord(4, "رَبِّ", "Rabb", "Lord", occurrences = 975, exampleArabic = "", exampleTranslation = ""),
            VocabularyWord(5, "الْعَالَمِينَ", "Al-Alamin", "The Worlds", occurrences = 73, exampleArabic = "", exampleTranslation = "")
        )
        val index = buildVocabLookupIndex(sampleCatalog)
        val matched = matchVocabularyWordsInAyah("الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ", index)
        assertTrue(matched.any { it.id == 2 })
        assertTrue(matched.any { it.id == 4 })
        assertTrue(matched.any { it.id == 5 })

        val coverage = computeVerseWordCoveragePercent(
            listOf("الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ"),
            index
        )
        assertTrue("Expected coverage >= 70, got $coverage", coverage >= 70)
    }

    @Test
    fun `universal ui translator translates every catalog key across all 4 regional languages`() {
        val keys = UniversalUiTranslator.catalogKeys()
        assertTrue("Expected comprehensive catalog (>= 120 keys), got ${keys.size}", keys.size >= 120)
        val nonEnglishLangs = listOf(AppLanguage.TELUGU, AppLanguage.HINDI, AppLanguage.TAMIL, AppLanguage.URDU)
        for (key in keys) {
            for (lang in nonEnglishLangs) {
                val translated = UniversalUiTranslator.translate(key, lang)
                assertTrue("Blank translation for '$key' in $lang", translated.isNotBlank())
                assertNotEquals("Untranslated key '$key' in $lang", key, translated)
            }
        }
    }

    @Test
    fun `dynamic translator handles interpolated strings properly`() {
        assertTrue(UniversalUiTranslator.translate("Total: 15  •  Cycle 2", AppLanguage.TELUGU).contains("15"))
        assertTrue(UniversalUiTranslator.translate("Tap a prayer to check in (3/5 today)", AppLanguage.HINDI).contains("3/5"))
        assertTrue(UniversalUiTranslator.translate("Ayah 7", AppLanguage.TAMIL).contains("7"))
        assertTrue(UniversalUiTranslator.translate("Next: Fajr in 2h 10m", AppLanguage.URDU).contains("فجر"))
    }

    @Test
    fun `duas and worship translations cover all regional languages`() {
        val testDuaTitles = listOf("Waking Up", "Dua for Anxiety", "Sayyid ul Istighfar", "Complete Tawbah", "Night of Power Dua", "Ayatul Kursi", "Dua for Parents")
        val regional = listOf(AppLanguage.TELUGU, AppLanguage.HINDI, AppLanguage.TAMIL, AppLanguage.URDU)

        for (title in testDuaTitles) {
            for (lang in regional) {
                val loc = DuasRegionalTranslations.localize(title, "fallback", lang)
                assertNotEquals("Dua title '$title' not localized in $lang", title, loc.title)
                assertNotEquals("Dua meaning '$title' not localized in $lang", "fallback", loc.meaning)
                assertTrue(loc.category in DuaEmotionCategory.entries)
            }
        }

        for (lang in regional) {
            ONBOARDING_STRUGGLE_OPTIONS.forEach { assertNotEquals(it.labelEn, WorshipContentTranslations.struggleTitle(it, lang)) }
            ONBOARDING_BASELINE_OPTIONS.forEach { assertNotEquals(it.labelEn, WorshipContentTranslations.baselineTitle(it, lang)) }
            HABIT_SHIELD_OPTIONS.forEach {
                assertNotEquals(it.titleEn, WorshipContentTranslations.habitTitle(it, lang))
                assertNotEquals(it.replacementEn, WorshipContentTranslations.habitReplacement(it, lang))
            }
            WUDU_STEPS.forEach { assertNotEquals(it.titleEn, WorshipContentTranslations.wuduTitle(it.stepNumber, it.titleEn, lang)) }
            SALAH_TWO_RAKAH_STEPS.forEach { assertNotEquals(it.titleEn, WorshipContentTranslations.salahTitle(it.stepNumber, it.titleEn, lang)) }
            OFFLINE_HEART_FAQS.forEach {
                assertNotEquals(it.questionEn, WorshipContentTranslations.faqQuestion(it, lang))
                assertNotEquals(it.answerEn, WorshipContentTranslations.faqAnswer(it, lang))
            }
        }
    }
}
