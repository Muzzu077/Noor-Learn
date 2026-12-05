package com.noorlearn.ui.screens

import com.noorlearn.ui.navigation.Screen
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Priority1GuestAndDashboardTest {

    @Test
    fun `beginner alphabet goal recommends Qaida Lesson 1 initially and tracks current chapter`() {
        val fresh = buildPersonalizedNextStep(
            primaryGoal = "Learning Arabic Alphabet",
            learningLevel = "Beginner",
            dailyCommitment = "5 mins",
            lastQaidaChapter = 1,
            completedQaidaCount = 0,
            lastReadSurahId = null,
            lastReadSurahName = null,
            lastReadAyahNumber = 1
        )
        assertEquals(DashboardRecommendationType.QAIDA, fresh.type)
        assertEquals("qaida?chapter=1", fresh.route)
        assertEquals("Start Lesson 1", fresh.ctaLabel)
        assertTrue(fresh.subtitle.contains("0 / 17"))

        val ongoing = buildPersonalizedNextStep(
            primaryGoal = "Learning Arabic Alphabet",
            learningLevel = "Beginner",
            dailyCommitment = "15 mins",
            lastQaidaChapter = 5,
            completedQaidaCount = 4,
            lastReadSurahId = null,
            lastReadSurahName = null,
            lastReadAyahNumber = 1
        )
        assertEquals(DashboardRecommendationType.QAIDA, ongoing.type)
        assertEquals("qaida?chapter=5", ongoing.route)
        assertTrue(ongoing.title.contains("Lesson 5"))
        assertEquals("Continue Lesson 5", ongoing.ctaLabel)
    }

    @Test
    fun `completing all 17 Qaida lessons transitions recommendation to Quran reading when resume exists`() {
        val step = buildPersonalizedNextStep(
            primaryGoal = "Learning Arabic Alphabet",
            learningLevel = "Intermediate",
            dailyCommitment = "15 mins",
            lastQaidaChapter = 17,
            completedQaidaCount = 17,
            lastReadSurahId = 2,
            lastReadSurahName = "Al-Baqarah",
            lastReadAyahNumber = 45
        )
        assertEquals(DashboardRecommendationType.QURAN, step.type)
        assertEquals("ayah_reader/2/Al-Baqarah?ayah=45", step.route)
        assertEquals("Resume", step.ctaLabel)
    }

    @Test
    fun `onboarding goals map to Reading Quran, Understanding Hadith, and Daily Duas accurately`() {
        val quran = buildPersonalizedNextStep(
            primaryGoal = "Reading Qur'an",
            learningLevel = "Intermediate",
            dailyCommitment = "30 mins",
            lastQaidaChapter = 1,
            completedQaidaCount = 0,
            lastReadSurahId = 36,
            lastReadSurahName = "Ya-Sin",
            lastReadAyahNumber = 12
        )
        assertEquals(DashboardRecommendationType.QURAN, quran.type)
        assertEquals("ayah_reader/36/Ya-Sin?ayah=12", quran.route)

        val hadith = buildPersonalizedNextStep(
            primaryGoal = "Understanding Hadith",
            learningLevel = "Beginner",
            dailyCommitment = "5 mins",
            lastQaidaChapter = 1,
            completedQaidaCount = 0,
            lastReadSurahId = null,
            lastReadSurahName = null,
            lastReadAyahNumber = 1
        )
        assertEquals(DashboardRecommendationType.HADITH, hadith.type)
        assertEquals("hadith_hub", hadith.route)

        val duas = buildPersonalizedNextStep(
            primaryGoal = "Daily Duas",
            learningLevel = "Beginner",
            dailyCommitment = "5 mins",
            lastQaidaChapter = 1,
            completedQaidaCount = 0,
            lastReadSurahId = null,
            lastReadSurahName = null,
            lastReadAyahNumber = 1
        )
        assertEquals(DashboardRecommendationType.DUAS, duas.type)
        assertEquals("tools?tab=1", duas.route)
    }

    @Test
    fun `bottom navigation Worship tab preserves tools route while exposing clear Duas+ label`() {
        assertEquals("tools", Screen.Tools.route)
        assertEquals("Duas+", Screen.Tools.title)
    }
}
