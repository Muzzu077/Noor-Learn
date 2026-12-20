package com.noorlearn.ui.screens

import com.noorlearn.data.local.FAITH_FOUNDATION_TOPICS
import com.noorlearn.data.local.HEALING_NAMES_OF_ALLAH
import com.noorlearn.data.local.HeartState
import com.noorlearn.data.local.SpiritualRegionalTranslations
import com.noorlearn.data.local.buildPersonalizedPlan
import com.noorlearn.data.local.safetySupportMessage
import com.noorlearn.domain.model.AppLanguage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase1SanctuaryAndOnboardingTest {

    @Test
    fun `heartState fromId returns matching enum and falls back to STRESSED`() {
        assertEquals(HeartState.LOW_SPIRIT, HeartState.fromId("LOW_SPIRIT"))
        assertEquals(HeartState.FIGHTING_HABITS, HeartState.fromId("fighting_habits"))
        assertEquals(HeartState.STRESSED, HeartState.fromId(null))
        assertEquals(HeartState.STRESSED, HeartState.fromId("unknown_state"))
    }

    @Test
    fun `buildPersonalizedPlan maps every HeartState to 3 actionable steps`() {
        HeartState.entries.forEach { state ->
            val plan = buildPersonalizedPlan(
                heartState = state,
                struggleTags = setOf("anxiety_stress"),
                faithBaselineId = "restarting",
                commitment = "7 mins"
            )
            assertEquals(3, plan.steps.size)
            assertTrue(plan.planTitleEn.isNotBlank())
            assertTrue(plan.steps.first().route.startsWith("heart_sanctuary/${state.id}"))
            assertEquals("Beginner", plan.legacyLevel)
        }
    }

    @Test
    fun `buildPersonalizedPlan prioritizes foundations for exploring users and arabic when requested`() {
        val exploring = buildPersonalizedPlan(
            heartState = HeartState.SEEKING_WHY,
            struggleTags = setOf("why_islam", "learn_arabic"),
            faithBaselineId = "new_or_exploring",
            commitment = "15 mins"
        )
        assertTrue(exploring.steps.any { it.route == "faith_foundations" })
        assertTrue(exploring.steps.any { it.route == "qaida" })
        assertEquals("Learning Arabic Alphabet", exploring.legacyGoal)
        assertEquals("Beginner", exploring.legacyLevel)
    }

    @Test
    fun `buildPersonalizedPlan routes prayer_restart users to Al-Fatihah`() {
        val prayerRestart = buildPersonalizedPlan(
            heartState = HeartState.DISTANT,
            struggleTags = setOf("prayer_restart"),
            faithBaselineId = "building_prayer",
            commitment = "7 mins"
        )
        assertTrue(prayerRestart.steps.any { it.route == "ayah_reader/1/Al-Fatihah?ayah=1" })
        assertEquals("Reading Qur'an", prayerRestart.legacyGoal)
        assertEquals("Intermediate", prayerRestart.legacyLevel)
    }

    @Test
    fun `all regional translations are populated and non-blank across all 5 languages`() {
        AppLanguage.entries.forEach { lang ->
            HeartState.entries.forEach { state ->
                val loc = SpiritualRegionalTranslations.heartState(state, lang)
                assertTrue("blank shortLabel for $state/$lang", loc.shortLabel.isNotBlank())
                assertTrue("blank title for $state/$lang", loc.title.isNotBlank())
                assertTrue("blank empathyMessage for $state/$lang", loc.empathyMessage.isNotBlank())
                assertTrue("blank ayahTranslation for $state/$lang", loc.ayahTranslation.isNotBlank())
                assertTrue("blank duaMeaning for $state/$lang", loc.duaMeaning.isNotBlank())
            }
            FAITH_FOUNDATION_TOPICS.forEach { topic ->
                val loc = SpiritualRegionalTranslations.foundationTopic(topic, lang)
                assertTrue("blank title for ${topic.id}/$lang", loc.title.isNotBlank())
                assertTrue("blank summary for ${topic.id}/$lang", loc.summary.isNotBlank())
                assertTrue("blank takeaway for ${topic.id}/$lang", loc.takeaway.isNotBlank())
            }
            HEALING_NAMES_OF_ALLAH.forEach { name ->
                val loc = SpiritualRegionalTranslations.healingName(name, lang)
                assertTrue("blank meaning for ${name.id}/$lang", loc.meaning.isNotBlank())
                assertTrue("blank whenToCall for ${name.id}/$lang", loc.whenToCall.isNotBlank())
            }
            assertTrue(safetySupportMessage(lang).contains("14416"))
        }
    }
}
