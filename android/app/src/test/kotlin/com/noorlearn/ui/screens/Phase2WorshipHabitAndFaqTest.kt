package com.noorlearn.ui.screens

import com.noorlearn.data.local.HABIT_SHIELD_OPTIONS
import com.noorlearn.data.local.OFFLINE_HEART_FAQS
import com.noorlearn.data.local.SALAH_TWO_RAKAH_STEPS
import com.noorlearn.data.local.WUDU_STEPS
import com.noorlearn.data.local.computeHabitCleanDays
import com.noorlearn.data.local.salahEncouragementFor
import com.noorlearn.domain.model.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase2WorshipHabitAndFaqTest {

    @Test
    fun `wudu and salah steps are ordered and complete`() {
        assertEquals(7, WUDU_STEPS.size)
        assertEquals((1..7).toList(), WUDU_STEPS.map { it.stepNumber })
        assertTrue(WUDU_STEPS.first().arabic.isNotBlank())
        assertTrue(WUDU_STEPS.last().arabic.isNotBlank())

        assertEquals(8, SALAH_TWO_RAKAH_STEPS.size)
        assertEquals((1..8).toList(), SALAH_TWO_RAKAH_STEPS.map { it.stepNumber })
        assertTrue(SALAH_TWO_RAKAH_STEPS.count { it.arabic.isNotBlank() } >= 6)
    }

    @Test
    fun `computeHabitCleanDays handles boundary cases accurately`() {
        val dayMs = 86_400_000L
        assertEquals(0, computeHabitCleanDays(0L, 10 * dayMs))
        assertEquals(0, computeHabitCleanDays(10 * dayMs, 5 * dayMs))
        assertEquals(0, computeHabitCleanDays(10 * dayMs, 10 * dayMs + dayMs / 2))
        assertEquals(1, computeHabitCleanDays(10 * dayMs, 11 * dayMs))
        assertEquals(7, computeHabitCleanDays(10 * dayMs, 17 * dayMs + 1000L))
    }

    @Test
    fun `habit shield options and offline comfort faqs are populated`() {
        assertTrue(HABIT_SHIELD_OPTIONS.size >= 4)
        HABIT_SHIELD_OPTIONS.forEach {
            assertTrue(it.id.isNotBlank())
            assertTrue(it.titleEn.isNotBlank())
            assertTrue(it.replacementEn.isNotBlank())
        }

        assertTrue(OFFLINE_HEART_FAQS.size >= 6)
        OFFLINE_HEART_FAQS.forEach {
            assertTrue(it.questionEn.isNotBlank())
            assertTrue(it.answerEn.isNotBlank())
            assertTrue(it.ayahOrDua.isNotBlank())
        }
    }

    @Test
    fun `salah encouragement message exists for all 5 app languages`() {
        AppLanguage.entries.forEach { lang ->
            assertTrue("blank encouragement for $lang", salahEncouragementFor(lang).isNotBlank())
        }
    }
}
