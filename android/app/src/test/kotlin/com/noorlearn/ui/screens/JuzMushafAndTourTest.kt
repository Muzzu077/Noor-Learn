package com.noorlearn.ui.screens

import androidx.compose.ui.geometry.Rect
import com.noorlearn.domain.model.Ayah
import com.noorlearn.ui.components.AppTourController
import com.noorlearn.ui.components.DEFAULT_APP_TOUR_STEPS
import com.noorlearn.ui.components.computePaddedTourTargetRect
import com.noorlearn.ui.components.shouldPlaceTourTooltipAbove
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class JuzMushafAndTourTest {

    private fun sampleAyah(
        id: Int,
        surahId: Int,
        ayahNumber: Int,
        arabic: String = "بِسْمِ اللَّهِ"
    ) = Ayah(
        id = id,
        surahId = surahId,
        ayahNumber = ayahNumber,
        arabicText = arabic,
        translationEn = "En $id",
        transliteration = "Tr $id",
        translationUr = "",
        tafsirShort = ""
    )

    @Test
    fun `toArabicIndicDigits formats integers into Eastern Arabic numerals`() {
        assertEquals("٠", toArabicIndicDigits(0))
        assertEquals("١", toArabicIndicDigits(1))
        assertEquals("٣٠", toArabicIndicDigits(30))
        assertEquals("٢٨٦", toArabicIndicDigits(286))
    }

    @Test
    fun `buildJuzMushafPages separates Surahs and applies Bismillah rules accurately`() {
        val ayahs = listOf(
            // Surah 1 (Bismillah IS Ayah 1 -> showBismillah = false)
            sampleAyah(1, surahId = 1, ayahNumber = 1),
            sampleAyah(2, surahId = 1, ayahNumber = 2),
            // Surah 2 starting from Ayah 1 -> showBismillah = true
            sampleAyah(8, surahId = 2, ayahNumber = 1),
            sampleAyah(9, surahId = 2, ayahNumber = 2),
            // Surah 9 starting from Ayah 1 -> showBismillah = false
            sampleAyah(1236, surahId = 9, ayahNumber = 1),
            // Mid-Surah continuation -> showBismillah = false
            sampleAyah(200, surahId = 10, ayahNumber = 42)
        )

        val pages = buildJuzMushafPages(ayahs)

        assertEquals(4, pages.size)
        assertEquals(listOf(1, 2, 3, 4), pages.map { it.pageNumberInJuz })

        assertEquals(1, pages[0].surahId)
        assertTrue(pages[0].showSurahHeader)
        assertFalse(pages[0].showBismillah)
        assertEquals(2, pages[0].ayahs.size)

        assertEquals(2, pages[1].surahId)
        assertTrue(pages[1].showSurahHeader)
        assertTrue(pages[1].showBismillah)

        assertEquals(9, pages[2].surahId)
        assertTrue(pages[2].showSurahHeader)
        assertFalse(pages[2].showBismillah)

        assertEquals(10, pages[3].surahId)
        assertTrue(pages[3].showSurahHeader)
        assertFalse(pages[3].showBismillah)
    }

    @Test
    fun `buildJuzMushafPages splits long Surahs into sequential Mushaf chunks without duplicating header`() {
        val longSurah = (1..25).map { num ->
            sampleAyah(id = 1000 + num, surahId = 2, ayahNumber = num, arabic = "قُلْ هُوَ اللَّهُ أَحَدٌ")
        }

        val pages = buildJuzMushafPages(longSurah, maxAyahsPerPage = 10, maxCharsPerPage = 5000)

        assertEquals(3, pages.size)
        assertEquals(listOf(10, 10, 5), pages.map { it.ayahs.size })
        assertTrue(pages[0].showSurahHeader)
        assertTrue(pages[0].showBismillah)
        assertFalse(pages[1].showSurahHeader)
        assertFalse(pages[1].showBismillah)
        assertFalse(pages[2].showSurahHeader)
        assertFalse(pages[2].showBismillah)
    }

    @Test
    fun `tooltip placement selects whichever vertical region has larger unobstructed clearance`() {
        // Target near bottom (e.g. BottomBar tab): lots of space above, minimal below -> place above
        assertTrue(
            shouldPlaceTourTooltipAbove(
                targetTop = 2100f,
                targetBottom = 2280f,
                topInsetPx = 80f,
                bottomInsetPx = 60f,
                containerHeightPx = 2400f
            )
        )
        // Target near top (e.g. Daily Journey card): much more space below -> place below
        assertFalse(
            shouldPlaceTourTooltipAbove(
                targetTop = 320f,
                targetBottom = 860f,
                topInsetPx = 80f,
                bottomInsetPx = 60f,
                containerHeightPx = 2400f
            )
        )
    }

    @Test
    fun `computePaddedTourTargetRect clamps padded bounds safely inside overlay viewport`() {
        val padded = computePaddedTourTargetRect(
            rawTarget = Rect(left = 2f, top = 4f, right = 1076f, bottom = 2390f),
            horizontalPadPx = 12f,
            verticalPadPx = 12f,
            maxWidthPx = 1080f,
            maxBottomPx = 2340f
        )

        assertEquals(8f, padded.left, 0.001f)
        assertEquals(8f, padded.top, 0.001f)
        assertEquals(1072f, padded.right, 0.001f)
        assertEquals(2340f, padded.bottom, 0.001f)
    }

    @Test
    fun `AppTourController manages start, next, previous, and completion state accurately`() {
        val controller = AppTourController()
        val total = DEFAULT_APP_TOUR_STEPS.size
        assertFalse(controller.isTourVisible)

        controller.startTour()
        assertTrue(controller.isTourVisible)
        assertEquals(0, controller.currentStepIndex)

        controller.previousStep()
        assertEquals(0, controller.currentStepIndex)

        repeat(total - 1) { idx ->
            val finished = controller.nextStep(total)
            assertFalse(finished)
            assertEquals(idx + 1, controller.currentStepIndex)
        }

        val completed = controller.nextStep(total)
        assertTrue(completed)
        assertFalse(controller.isTourVisible)
    }
}
