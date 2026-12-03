package com.noorlearn.domain.model

import com.noorlearn.data.repository.QuranPayloadLocal
import com.noorlearn.ui.components.DEFAULT_APP_TOUR_STEPS
import com.noorlearn.ui.components.TourTargetId
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class QuranJuzTest {

    private fun resolveAssetsDir(): File {
        val candidates = listOf(
            File("src/main/assets"),
            File("app/src/main/assets"),
            File("android/app/src/main/assets")
        )
        return candidates.firstOrNull { it.isDirectory && File(it, "juz_data.json").isFile }
            ?: error("Could not locate src/main/assets/juz_data.json from ${File(".").absolutePath}")
    }

    @Test
    fun `juz_data json parses all 30 juz and partitions all 6236 ayahs cleanly without gaps or overlaps`() {
        val assetsDir = resolveAssetsDir()
        val rawJuz = File(assetsDir, "juz_data.json").readText()
        val rawQuran = File(assetsDir, "quran_data.json").readText()

        val decoder = Json { ignoreUnknownKeys = true; isLenient = true }
        val payload = decoder.decodeFromString(QuranPayloadLocal.serializer(), rawQuran)
        val surahs = payload.surahList.map {
            Surah(
                id = it.id,
                name = it.name,
                nameRoman = it.nameRoman,
                arabicName = it.arabicName,
                revelationType = it.revelationType,
                totalAyah = it.totalAyah,
                meaning = it.meaning
            )
        }

        val juzList = parseJuzCatalog(rawJuz, surahs)

        assertEquals(30, juzList.size)
        assertEquals((1..30).toList(), juzList.map { it.juzNumber })
        assertEquals(6236, juzList.sumOf { it.totalAyahs })

        // Verify key Juz metadata (Juz 1 and Juz 30)
        val juz1 = juzList.first()
        assertEquals(1, juz1.startSurahId)
        assertEquals(1, juz1.startAyahNumber)
        assertEquals(2, juz1.endSurahId)
        assertEquals(141, juz1.endAyahNumber)
        assertEquals(148, juz1.totalAyahs)

        val juz30 = juzList.last()
        assertEquals(78, juz30.startSurahId)
        assertEquals(1, juz30.startAyahNumber)
        assertEquals(114, juz30.endSurahId)
        assertEquals(6, juz30.endAyahNumber)
        assertEquals(37, juz30.surahCount)
        assertEquals(564, juz30.totalAyahs)

        // Verify every ayah in quran_data.json maps to exactly 1 Juz
        val ayahKeys = payload.ayahList.map { it.surahId * 1000 + it.ayahNumber }
        var assignedTotal = 0
        juzList.forEach { juz ->
            assertTrue(juz.nameEnglish.isNotBlank())
            assertTrue(juz.nameArabic.isNotBlank())
            val startKey = juz.startSurahId * 1000 + juz.startAyahNumber
            val endKey = juz.endSurahId * 1000 + juz.endAyahNumber
            val matched = ayahKeys.count { it in startKey..endKey }
            assertEquals("Mismatch in Juz ${juz.juzNumber}", juz.totalAyahs, matched)
            assignedTotal += matched
        }
        assertEquals(6236, assignedTotal)
    }

    @Test
    fun `app tour covers all essential destinations cleanly without duplicates`() {
        val targetIds = DEFAULT_APP_TOUR_STEPS.map { it.targetId }
        assertEquals(TourTargetId.entries.size, targetIds.distinct().size)
        assertTrue(TourTargetId.NAV_QURAN in targetIds)
        assertTrue(TourTargetId.QAIDA_CARD in targetIds)
        assertTrue(TourTargetId.HADITH_CARD in targetIds)
        assertTrue(TourTargetId.AI_CHAT_CARD in targetIds)
        assertTrue(TourTargetId.NAV_TOOLS in targetIds)
        assertTrue(TourTargetId.NAV_PROFILE in targetIds)
    }
}
