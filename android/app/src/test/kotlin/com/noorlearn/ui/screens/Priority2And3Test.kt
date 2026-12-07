package com.noorlearn.ui.screens

import com.noorlearn.data.local.RegionalContentTranslations
import com.noorlearn.data.local.preferences.UserPreferencesDataStore
import com.noorlearn.data.repository.sanitizeQuranTranslation
import com.noorlearn.domain.model.AppLanguage
import com.noorlearn.domain.model.Ayah
import com.noorlearn.ui.components.arabicWordToLetterAssetUris
import com.noorlearn.ui.components.normalizeArabicForSpeech
import com.noorlearn.ui.components.sanitizeTranslationForSpeech
import com.noorlearn.ui.localization.stringsFor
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

    @Test
    fun `AppLanguage resolves translation IDs, locales, and UI string bundles for all 5 languages`() {
        assertEquals(AppLanguage.TELUGU, AppLanguage.fromCode("te"))
        assertEquals(AppLanguage.HINDI, AppLanguage.fromCode(" HI "))
        assertEquals(AppLanguage.TAMIL, AppLanguage.fromCode("ta"))
        assertEquals(AppLanguage.URDU, AppLanguage.fromCode("ur"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode("unknown"))
        assertEquals(AppLanguage.ENGLISH, AppLanguage.fromCode(null))

        assertEquals(null, AppLanguage.ENGLISH.quranComTranslationId)
        assertEquals(227, AppLanguage.TELUGU.quranComTranslationId)
        assertEquals(122, AppLanguage.HINDI.quranComTranslationId)
        assertEquals(229, AppLanguage.TAMIL.quranComTranslationId)
        assertEquals(234, AppLanguage.URDU.quranComTranslationId)

        AppLanguage.entries.forEach { lang ->
            val bundle = stringsFor(lang)
            assertTrue(bundle.navHome.isNotBlank())
            assertTrue(bundle.hearMeaning.isNotBlank())
            assertTrue(bundle.spellLetters.isNotBlank())
            assertEquals(4, bundle.suggestedQuestions.size)
        }
    }

    @Test
    fun `enriched arabic_vocabulary json provides regional translations, harakat TTS, valid WBW URLs, and localized quizzes`() {
        val raw = File(resolveAssetsDir(), "arabic_vocabulary.json").readText()
        val catalog = parseVocabularyCatalog(raw)

        assertTrue(catalog.all { it.ttsText.isNotBlank() && !it.ttsText.contains("ىا") && !it.ttsText.contains('\u0670') && !it.ttsText.contains('ٱ') })
        assertTrue(catalog.all { it.meaningTe.isNotBlank() && it.meaningHi.isNotBlank() && it.meaningTa.isNotBlank() && it.meaningUr.isNotBlank() })
        assertTrue(catalog.all { it.exampleTe.isNotBlank() && it.exampleHi.isNotBlank() && it.exampleTa.isNotBlank() && it.exampleUr.isNotBlank() })
        assertTrue(
            "Expected concise matched example translations without full-verse bloat",
            catalog.all { w ->
                val maxAllowed = (w.exampleTranslation.length * 3).coerceAtLeast(140)
                w.exampleTe.length <= maxAllowed &&
                    w.exampleHi.length <= maxAllowed &&
                    w.exampleTa.length <= maxAllowed &&
                    w.exampleUr.length <= maxAllowed
            }
        )

        val wbwWords = catalog.filter { it.audioUrl != null }
        assertEquals(24, wbwWords.size)
        assertTrue(wbwWords.all { it.audioUrl!!.startsWith("https://audio.qurancdn.com/wbw/") && it.audioUrl!!.endsWith(".mp3") })

        val first = catalog.first()
        assertEquals(first.meaningTe, first.meaningFor(AppLanguage.TELUGU))
        assertEquals(first.exampleHi, first.exampleTranslationFor(AppLanguage.HINDI))

        val teluguQuiz = buildVocabQuizQuestions(
            pool = catalog.take(12),
            allWords = catalog,
            questionCount = 4,
            language = AppLanguage.TELUGU
        )
        assertEquals(4, teluguQuiz.size)
        teluguQuiz.forEach { q ->
            assertEquals(q.word.meaningTe, q.correctOption)
            assertEquals(4, q.options.distinct().size)
            assertTrue(q.correctOption in q.options)
        }
    }

    @Test
    fun `arabicWordToLetterAssetUris maps Arabic words to real bundled qaida_audio MP3 files`() {
        val assetsDir = resolveAssetsDir()
        val mapped = arabicWordToLetterAssetUris("كَتَبَ")
        assertEquals(
            listOf(
                "asset:///qaida_audio/kaaf.mp3",
                "asset:///qaida_audio/taa.mp3",
                "asset:///qaida_audio/ba.mp3"
            ),
            mapped
        )

        // Verify Haa (ح -> ha.mp3), Ha (ه -> haa.mp3), Dagger Alif (ٰ), and Alif Maqsura (ىٰ)
        assertEquals(
            listOf(
                "asset:///qaida_audio/raa.mp3",
                "asset:///qaida_audio/ha.mp3",
                "asset:///qaida_audio/meem.mp3",
                "asset:///qaida_audio/alif.mp3",
                "asset:///qaida_audio/noon.mp3"
            ),
            arabicWordToLetterAssetUris("رَحْمَٰن")
        )
        assertEquals(
            listOf(
                "asset:///qaida_audio/taa.mp3",
                "asset:///qaida_audio/qaaf.mp3",
                "asset:///qaida_audio/waw.mp3",
                "asset:///qaida_audio/alif.mp3"
            ),
            arabicWordToLetterAssetUris("تَقْوَىٰ")
        )
        assertEquals(
            listOf(
                "asset:///qaida_audio/noon.mp3",
                "asset:///qaida_audio/ba.mp3",
                "asset:///qaida_audio/yaa.mp3"
            ),
            arabicWordToLetterAssetUris("نَبِىّ")
        )
        assertEquals(listOf("asset:///qaida_audio/haa.mp3"), arabicWordToLetterAssetUris("ه"))

        val qaidaRaw = File(assetsDir, "noorani_qaida.json").readText()
        assertTrue(qaidaRaw.contains("\"id\": \"ch1_6\"") && qaidaRaw.contains("\"arabic\": \"ح\""))
        assertTrue(Regex("\"id\": \"ch1_6\"[\\s\\S]{0,300}\"qaida_audio/ha\\.mp3\"").containsMatchIn(qaidaRaw))
        assertTrue(Regex("\"id\": \"ch1_26\"[\\s\\S]{0,300}\"qaida_audio/haa\\.mp3\"").containsMatchIn(qaidaRaw))

        assertEquals("رَحْمَان", normalizeArabicForSpeech("رَحْمَٰن ۖ"))
        assertEquals("تَقْوَى", normalizeArabicForSpeech("تَقْوَىٰ"))
        assertEquals("ప్రభువు, పోషకుడు", sanitizeTranslationForSpeech("ప్రభువు / పోషకుడు", AppLanguage.TELUGU))

        val catalog = parseVocabularyCatalog(File(assetsDir, "arabic_vocabulary.json").readText())
        catalog.forEach { word ->
            val uris = arabicWordToLetterAssetUris(word.arabic)
            assertTrue("Expected letter audio mapping for ${word.arabic}", uris.isNotEmpty())
            uris.forEach { uri ->
                val relativePath = uri.removePrefix("asset:///")
                assertTrue("Missing asset $relativePath", File(assetsDir, relativePath).isFile)
            }
        }
    }

    @Test
    fun `sanitizeQuranTranslation removes footnote HTML tags and normalizes spaces`() {
        val dirty = "यकीनन <sup foot_note=195721>1</sup>  हम ने ही  <b>क़ुरआन</b> नाज़िल किया।"
        assertEquals("यकीनन हम ने ही क़ुरआन नाज़िल किया।", sanitizeQuranTranslation(dirty))
        assertEquals("", sanitizeQuranTranslation("   "))
    }

    @Test
    fun `RegionalContentTranslations provides curated translations for Hadiths, Qaida chapters, and Prophets`() {
        assertTrue(RegionalContentTranslations.translateHadith(1L, "Fallback EN", AppLanguage.TELUGU) != "Fallback EN")
        assertTrue(RegionalContentTranslations.translateHadith(1L, "Fallback EN", AppLanguage.HINDI) != "Fallback EN")
        assertTrue(RegionalContentTranslations.translateHadith(1L, "Fallback EN", AppLanguage.TAMIL) != "Fallback EN")
        assertTrue(RegionalContentTranslations.translateHadith(1L, "Fallback EN", AppLanguage.URDU) != "Fallback EN")
        assertEquals("Fallback EN", RegionalContentTranslations.translateHadith(1L, "Fallback EN", AppLanguage.ENGLISH))

        (1..17).forEach { chapter ->
            val pair = RegionalContentTranslations.translateQaidaChapter(chapter, "Title EN", "Body EN", AppLanguage.TELUGU)
            assertTrue("Expected Telugu title for chapter $chapter", pair.title.isNotBlank() && pair.title != "Title EN")
            assertTrue("Expected Telugu body for chapter $chapter", pair.body.isNotBlank() && pair.body != "Body EN")
        }

        (1..6).forEach { prophetId ->
            val pair = RegionalContentTranslations.translateProphet(prophetId, "Summary EN", "Moral EN", AppLanguage.URDU)
            assertTrue("Expected Urdu summary for prophet $prophetId", pair.title.isNotBlank() && pair.title != "Summary EN")
            assertTrue("Expected Urdu moral for prophet $prophetId", pair.body.isNotBlank() && pair.body != "Moral EN")
        }
    }
}
