package com.noorlearn.ui.screens

import com.noorlearn.data.local.preferences.UserPreferencesDataStore
import com.noorlearn.domain.model.Ayah
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.util.Calendar

class Priority2And3Test {

    private fun resolveAssetsDir(): File {
        val candidates = listOf(
            File("src/main/assets"),
            File("app/src/main/assets"),
            File("android/app/src/main/assets")
        )
        return candidates.firstOrNull { it.isDirectory && File(it, "arabic_vocabulary.json").isFile }
            ?: error("Could not locate arabic_vocabulary.json")
    }

    @Test
    fun `arabic_vocabulary json parses 124 unique words across 5 categories cleanly`() {
        val raw = File(resolveAssetsDir(), "arabic_vocabulary.json").readText()
        val catalog = parseVocabularyCatalog(raw)

        assertEquals(124, catalog.size)
        assertEquals(124, catalog.map { it.id }.distinct().size)
        assertEquals(5, catalog.map { it.category }.distinct().size)
        assertTrue(catalog.all { it.arabic.isNotBlank() && it.english.isNotBlank() && it.rootLetters.isNotBlank() })
    }

    @Test
    fun `SRS computeNextSrsState scales interval when remembered and resets to 1 day when forgotten`() {
        val today = 20_000L
        assertEquals((today + 1) to 1, UserPreferencesDataStore.computeNextSrsState(0, today, true))
        assertEquals((today + 3) to 3, UserPreferencesDataStore.computeNextSrsState(1, today, true))
        assertEquals((today + 7) to 7, UserPreferencesDataStore.computeNextSrsState(3, today, true))
        assertEquals((today + 14) to 14, UserPreferencesDataStore.computeNextSrsState(7, today, true))
        assertEquals((today + 30) to 30, UserPreferencesDataStore.computeNextSrsState(14, today, true))

        // Forgotten resets to 1 day
        assertEquals((today + 1) to 1, UserPreferencesDataStore.computeNextSrsState(14, today, false))
    }

    @Test
    fun `buildVocabQuizQuestions builds distinct 4-choice questions from catalog`() {
        val raw = File(resolveAssetsDir(), "arabic_vocabulary.json").readText()
        val catalog = parseVocabularyCatalog(raw)
        val questions = buildVocabQuizQuestions(catalog, catalog, questionCount = 5)

        assertEquals(5, questions.size)
        questions.forEach { q ->
            assertEquals(4, q.options.size)
            assertEquals(4, q.options.distinct().size)
            assertTrue(q.correctOption in q.options)
        }
    }

    @Test
    fun `Arabic letter form rules distinguish non-connecting letters from full connectors`() {
        assertEquals(28, ARABIC_LETTER_FORMS.size)
        val baa = ARABIC_LETTER_FORMS.first { it.letter == "ب" }
        val raa = ARABIC_LETTER_FORMS.first { it.letter == "ر" }

        assertTrue(baa.connectsLeft)
        assertFalse(raa.connectsLeft)
        assertEquals("ب\u200D", formatPositionalForm(baa, ArabicPosition.INITIAL))
        assertEquals("ر", formatPositionalForm(raa, ArabicPosition.INITIAL))
        assertEquals("كتب", joinLettersIntoWord(STARTER_JOIN_WORDS.first().parts.map { c -> ARABIC_LETTER_FORMS.first { it.letter == c } }))
    }

    @Test
    fun `findTajweedSpans detects Ghunnah, Qalqalah, Madd, and Tanween rules cleanly`() {
        val spans = findTajweedSpans("إِنَّ ٱلْحَقْ آيَةً")
        val detectedRules = spans.map { it.rule }

        assertTrue(TajweedRuleType.GHUNNAH in detectedRules)
        assertTrue(TajweedRuleType.QALQALAH in detectedRules)
        assertTrue(TajweedRuleType.MADD in detectedRules)
        assertTrue(TajweedRuleType.NOON_SAKINAH in detectedRules)
    }

    @Test
    fun `daily surah rotation picks Al-Kahf on Fridays and rotates across 7 surahs otherwise`() {
        val fridayPick = pickDailySurahRecommendation(dayOfYear = 100, dayOfWeek = Calendar.FRIDAY)
        assertEquals(18, fridayPick.surahId)
        assertEquals("Al-Kahf", fridayPick.surahName)

        val mondayPicks = (0..6).map { offset ->
            pickDailySurahRecommendation(dayOfYear = offset, dayOfWeek = Calendar.MONDAY).surahId
        }
        assertEquals(7, mondayPicks.distinct().size)
    }

    @Test
    fun `pickDailySpotlightWord rotates deterministically and handles empty catalog`() {
        assertNull(pickDailySpotlightWord(emptyList(), dayOfYear = 1))

        val catalog = parseVocabularyCatalog(File(resolveAssetsDir(), "arabic_vocabulary.json").readText())
        val day1 = pickDailySpotlightWord(catalog, dayOfYear = 1)
        val day2 = pickDailySpotlightWord(catalog, dayOfYear = 2)
        assertNotNull(day1)
        assertNotNull(day2)
        assertTrue(day1!!.id != day2!!.id)
        assertEquals(day1, pickDailySpotlightWord(catalog, dayOfYear = 1))
    }

    @Test
    fun `computeWordPositionalShapes respects non-connecting right-join breaks`() {
        val ktb = listOf("ك", "ت", "ب").map { ch -> ARABIC_LETTER_FORMS.first { it.letter == ch } }
        val ktbShapes = computeWordPositionalShapes(ktb).map { it.second }
        assertEquals(listOf("ك\u200D", "\u200Dت\u200D", "\u200Dب"), ktbShapes)

        val nrs = listOf("ن", "ر", "س").map { ch -> ARABIC_LETTER_FORMS.first { it.letter == ch } }
        val nrsShapes = computeWordPositionalShapes(nrs).map { it.second }
        assertEquals(listOf("ن\u200D", "\u200Dر", "س"), nrsShapes)
    }

    @Test
    fun `buildJuzSurahJumpTargets captures first page index per Surah and Tajweed rules map to valid Qaida chapters`() {
        val sampleAyahs = listOf(
            Ayah(1, 78, 1, "عَمَّ", "", "", "", ""),
            Ayah(2, 79, 1, "وَٱلنَّٰزِعَٰتِ", "", "", "", ""),
            Ayah(3, 80, 1, "عَبَسَ", "", "", "", "")
        )
        val pages = buildJuzMushafPages(sampleAyahs)
        val targets = buildJuzSurahJumpTargets(pages)
        assertEquals(listOf(78 to 0, 79 to 1, 80 to 2), targets)

        assertTrue(TajweedRuleType.entries.all { it.qaidaChapter in 1..17 })
    }
}
