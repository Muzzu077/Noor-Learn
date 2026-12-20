package com.noorlearn.ui.screens

import androidx.compose.ui.graphics.luminance
import com.noorlearn.data.local.FAITH_FOUNDATION_TOPICS
import com.noorlearn.data.local.HeartState
import com.noorlearn.data.local.LongFormTranslations
import com.noorlearn.data.local.ParaStoriesData
import com.noorlearn.data.local.PrayerCustomizations
import com.noorlearn.data.local.PrayerTime
import com.noorlearn.data.local.PrayerTimesHelper
import com.noorlearn.data.local.SALAH_TWO_RAKAH_STEPS
import com.noorlearn.data.local.WUDU_STEPS
import com.noorlearn.data.local.entity.RecitationLogEntity
import com.noorlearn.domain.model.AppLanguage
import com.noorlearn.notifications.CloudNotificationChecker
import com.noorlearn.notifications.ReminderKind
import com.noorlearn.notifications.ReminderNotifications
import com.noorlearn.notifications.ReminderScheduler
import com.noorlearn.ui.localization.UniversalUiTranslator
import com.noorlearn.ui.theme.AmberInk
import com.noorlearn.ui.theme.AmberSoft
import com.noorlearn.ui.theme.BeigeBackground
import com.noorlearn.ui.theme.CardIvory
import com.noorlearn.ui.theme.CardWhite
import com.noorlearn.ui.theme.DarkText
import com.noorlearn.ui.theme.NoorThemeState
import com.noorlearn.ui.theme.OceanInk
import com.noorlearn.ui.theme.OceanSoft
import com.noorlearn.ui.theme.PrimaryTextAccent
import com.noorlearn.ui.theme.RoyalPlumInk
import com.noorlearn.ui.theme.RoyalPlumSoft
import com.noorlearn.ui.theme.SunsetInk
import com.noorlearn.ui.theme.SunsetSoft
import com.noorlearn.ui.theme.TwilightInk
import com.noorlearn.ui.theme.TwilightSoft
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class Phase4NotificationsDarkThemeAndCacheTest {

    @After
    fun tearDown() {
        NoorThemeState.isDark = false
    }

    private fun contrastRatio(a: androidx.compose.ui.graphics.Color, b: androidx.compose.ui.graphics.Color): Double {
        val l1 = maxOf(a.luminance(), b.luminance()) + 0.05
        val l2 = minOf(a.luminance(), b.luminance()) + 0.05
        return l1 / l2
    }

    @Test
    fun `daily trigger schedules same day when future and rolls over when past or equal`() {
        val ist = TimeZone.getTimeZone("Asia/Kolkata")
        val nowCal = Calendar.getInstance(ist).apply {
            set(2026, Calendar.DECEMBER, 20, 7, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val sameDay = ReminderScheduler.computeNextDailyTriggerMillis(nowCal.timeInMillis, 8, 0, ist)
        val sameDayCal = Calendar.getInstance(ist).apply { timeInMillis = sameDay }
        assertEquals(20, sameDayCal.get(Calendar.DAY_OF_MONTH))
        assertEquals(8, sameDayCal.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, sameDayCal.get(Calendar.MINUTE))

        val exactOrPast = ReminderScheduler.computeNextDailyTriggerMillis(nowCal.timeInMillis, 7, 30, ist)
        val nextDayCal = Calendar.getInstance(ist).apply { timeInMillis = exactOrPast }
        assertEquals(21, nextDayCal.get(Calendar.DAY_OF_MONTH))
        assertEquals(7, nextDayCal.get(Calendar.HOUR_OF_DAY))
        assertEquals(30, nextDayCal.get(Calendar.MINUTE))
    }

    @Test
    fun `next prayer alarm picks upcoming prayer today and rolls to tomorrow Fajr after Isha`() {
        val ist = TimeZone.getTimeZone("Asia/Kolkata")
        val midMorning = Calendar.getInstance(ist).apply {
            set(2026, Calendar.DECEMBER, 20, 9, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val dhuhrAlarm = ReminderScheduler.computeNextPrayerAlarm(
            nowMillis = midMorning.timeInMillis,
            latitude = 13.0827,
            longitude = 80.2707,
            methodId = "MWL",
            isHanafiAsr = false,
            timeZone = ist
        )
        assertNotNull(dhuhrAlarm)
        assertEquals("Dhuhr", dhuhrAlarm!!.prayerName)
        assertTrue(dhuhrAlarm.triggerAtMillis > midMorning.timeInMillis)

        val lateNight = Calendar.getInstance(ist).apply {
            set(2026, Calendar.DECEMBER, 20, 23, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val fajrAlarm = ReminderScheduler.computeNextPrayerAlarm(
            nowMillis = lateNight.timeInMillis,
            latitude = 13.0827,
            longitude = 80.2707,
            methodId = "MWL",
            isHanafiAsr = false,
            timeZone = ist
        )
        assertNotNull(fajrAlarm)
        assertEquals("Fajr", fajrAlarm!!.prayerName)
        val fajrCal = Calendar.getInstance(ist).apply { timeInMillis = fajrAlarm.triggerAtMillis }
        assertEquals(21, fajrCal.get(Calendar.DAY_OF_MONTH))
    }

    @Test
    fun `reminder copy is populated and localized in all 5 languages`() {
        AppLanguage.entries.forEach { lang ->
            ReminderKind.entries.forEach { kind ->
                val msg = ReminderNotifications.messageFor(
                    kind = kind,
                    language = lang,
                    prayerName = "Fajr",
                    dayOfYear = 123
                )
                assertTrue("${lang}/${kind} title blank", msg.title.isNotBlank())
                assertTrue("${lang}/${kind} body blank", msg.body.isNotBlank())
                if (lang != AppLanguage.ENGLISH) {
                    val enMsg = ReminderNotifications.messageFor(kind, AppLanguage.ENGLISH, "Fajr", 123)
                    assertNotEquals("${lang}/${kind} fell back to English", enMsg.title, msg.title)
                }
            }
        }
    }

    @Test
    fun `midnight sanctuary dark mode flips surfaces and preserves high WCAG contrast`() {
        NoorThemeState.isDark = false
        val lightBg = BeigeBackground
        val lightCard = CardWhite
        assertTrue("Light DarkText contrast too low", contrastRatio(DarkText, lightCard) >= 7.0)
        assertTrue("Light PrimaryTextAccent contrast too low", contrastRatio(PrimaryTextAccent, lightCard) >= 4.5)

        NoorThemeState.isDark = true
        val darkBg = BeigeBackground
        val darkCard = CardWhite
        val darkIvory = CardIvory
        assertNotEquals(lightBg, darkBg)
        assertNotEquals(lightCard, darkCard)
        assertTrue("Dark DarkText contrast on CardWhite too low", contrastRatio(DarkText, darkCard) >= 7.0)
        assertTrue("Dark DarkText contrast on CardIvory too low", contrastRatio(DarkText, darkIvory) >= 7.0)
        assertTrue("Dark PrimaryTextAccent contrast too low", contrastRatio(PrimaryTextAccent, darkCard) >= 4.5)
        assertTrue("Dark AmberInk contrast on AmberSoft too low", contrastRatio(AmberInk, AmberSoft) >= 4.5)
        assertTrue("Dark TwilightInk contrast on TwilightSoft too low", contrastRatio(TwilightInk, TwilightSoft) >= 4.5)
        assertTrue("Dark OceanInk contrast on OceanSoft too low", contrastRatio(OceanInk, OceanSoft) >= 4.5)
        assertTrue("Dark SunsetInk contrast on SunsetSoft too low", contrastRatio(SunsetInk, SunsetSoft) >= 4.5)
        assertTrue("Dark RoyalPlumInk contrast on RoyalPlumSoft too low", contrastRatio(RoyalPlumInk, RoyalPlumSoft) >= 4.5)
    }

    @Test
    fun `long form translations cover heart states, wudu, salah, foundations and all 30 juz`() {
        val regional = listOf(AppLanguage.TELUGU, AppLanguage.HINDI, AppLanguage.TAMIL, AppLanguage.URDU)
        regional.forEach { lang ->
            HeartState.entries.forEach { state ->
                assertNotEquals(state.subtitleEn, LongFormTranslations.heartSubtitle(state, lang))
                assertNotEquals(state.breathingDhikrMeaningEn, LongFormTranslations.heartDhikrMeaning(state, lang))
                assertNotEquals(state.ayahHeartNoteEn, LongFormTranslations.heartAyahNote(state, lang))
                assertNotEquals(state.microStepTitleEn, LongFormTranslations.heartMicroTitle(state, lang))
                assertNotEquals(state.reflectionPromptEn, LongFormTranslations.heartReflectionPrompt(state, lang))
            }
            WUDU_STEPS.forEach { step ->
                assertNotEquals(step.instructionEn, LongFormTranslations.wuduInstruction(step.stepNumber, step.instructionEn, lang))
            }
            SALAH_TWO_RAKAH_STEPS.forEach { step ->
                assertNotEquals(step.instructionEn, LongFormTranslations.salahInstruction(step.stepNumber, step.instructionEn, lang))
            }
            FAITH_FOUNDATION_TOPICS.forEach { topic ->
                topic.cards.forEachIndexed { idx, card ->
                    assertNotEquals(card.headingEn, LongFormTranslations.foundationCardHeading(topic.id, idx, card.headingEn, lang))
                    assertNotEquals(card.bodyEn, LongFormTranslations.foundationCardBody(topic.id, idx, card.bodyEn, lang))
                }
            }
            ParaStoriesData.ALL_JUZ_STORIES.forEach { story ->
                assertNotEquals(story.story, LongFormTranslations.juzSummary(story.juzNumber, story.story, lang))
            }
            assertNotEquals("Reminders & Notifications", UniversalUiTranslator.translate("Reminders & Notifications", lang))
            assertNotEquals("Send Test Notification", UniversalUiTranslator.translate("Send Test Notification", lang))
        }
    }

    @Test
    fun `recitation log entity converts accurately to domain model`() {
        val entity = RecitationLogEntity(
            id = "log-1",
            userId = "guest",
            surahId = 1,
            ayahId = 2,
            transcribedText = "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
            accuracyScore = 92.5f,
            feedbackText = "Clear madd!",
            timestamp = 1734700000000L
        )
        val domain = entity.toDomain()
        assertEquals("log-1", domain.id)
        assertEquals("guest", domain.userId)
        assertEquals(2, domain.ayahId)
        assertEquals(92.5f, domain.accuracyScore, 0.001f)
        assertEquals("1734700000000", domain.createdAt)
    }

    @Test
    fun `prayer customizations serialize, apply offsets and exact Masjid overrides accurately`() {
        val offsets = mapOf("Fajr" to 10, "Maghrib" to -5, "Isha" to 0)
        val overrides = mapOf("Dhuhr" to (13 to 15), "Asr" to (16 to 45))

        val parsedOffsets = PrayerCustomizations.parseOffsets(PrayerCustomizations.formatOffsets(offsets))
        val parsedOverrides = PrayerCustomizations.parseOverrides(PrayerCustomizations.formatOverrides(overrides))
        assertEquals(mapOf("Fajr" to 10, "Maghrib" to -5), parsedOffsets)
        assertEquals(overrides, parsedOverrides)

        val base = listOf(
            PrayerTime("Fajr", "05:10 AM", "Fajr", 5, 10),
            PrayerTime("Dhuhr", "12:05 PM", "Dhuhr", 12, 5),
            PrayerTime("Asr", "03:30 PM", "Asr", 15, 30),
            PrayerTime("Maghrib", "05:50 PM", "Maghrib", 17, 50),
            PrayerTime("Isha", "07:05 PM", "Isha", 19, 5)
        )
        val custom = PrayerTimesHelper.applyCustomizations(
            base,
            PrayerCustomizations(
                offsetsMinutes = mapOf("Fajr" to 10, "Dhuhr" to 25, "Maghrib" to -5),
                overridesHHMM = mapOf("Dhuhr" to (13 to 15)),
                reminderLeadMinutes = 10
            )
        )
        assertEquals("05:20 AM", custom.first { it.name == "Fajr" }.time)
        // Override must take precedence over offset for Dhuhr
        assertEquals("01:15 PM", custom.first { it.name == "Dhuhr" }.time)
        assertEquals("05:45 PM", custom.first { it.name == "Maghrib" }.time)
        assertEquals("07:05 PM", custom.first { it.name == "Isha" }.time)
    }

    @Test
    fun `next prayer alarm honors exact Masjid override and lead minutes`() {
        val ist = TimeZone.getTimeZone("Asia/Kolkata")
        val beforeDhuhr = Calendar.getInstance(ist).apply {
            set(2026, Calendar.DECEMBER, 20, 12, 50, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val alarm = ReminderScheduler.computeNextPrayerAlarm(
            nowMillis = beforeDhuhr.timeInMillis,
            latitude = 13.0827,
            longitude = 80.2707,
            methodId = "MWL",
            isHanafiAsr = false,
            timeZone = ist,
            customizations = PrayerCustomizations(
                overridesHHMM = mapOf("Dhuhr" to (13 to 15)),
                reminderLeadMinutes = 10
            )
        )
        assertNotNull(alarm)
        assertEquals("Dhuhr", alarm!!.prayerName)
        assertEquals("01:15 PM", alarm.prayerTimeLabel)
        assertEquals(10, alarm.leadMinutes)
        val triggerCal = Calendar.getInstance(ist).apply { timeInMillis = alarm.triggerAtMillis }
        assertEquals(13, triggerCal.get(Calendar.HOUR_OF_DAY))
        assertEquals(5, triggerCal.get(Calendar.MINUTE))
    }

    @Test
    fun `cloud notification check respects 12h rate limit and lead-time copy localizes cleanly`() {
        val t0 = 1_734_700_000_000L
        assertTrue(CloudNotificationChecker.shouldRunOnlineCheck(0L, t0))
        assertTrue(!CloudNotificationChecker.shouldRunOnlineCheck(t0, t0 + 60_000L))
        assertTrue(CloudNotificationChecker.shouldRunOnlineCheck(t0, t0 + CloudNotificationChecker.CHECK_INTERVAL_MS))

        AppLanguage.entries.forEach { lang ->
            val leadMsg = ReminderNotifications.messageFor(
                kind = ReminderKind.PRAYER,
                language = lang,
                prayerName = "Dhuhr",
                prayerTimeLabel = "01:15 PM",
                leadMinutes = 10
            )
            assertTrue(leadMsg.title.contains("10"))
            assertTrue(leadMsg.title.contains("01:15 PM"))
        }
    }
}
