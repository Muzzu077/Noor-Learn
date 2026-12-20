package com.noorlearn.ui.screens

import com.noorlearn.data.local.LegalContentTranslations
import com.noorlearn.domain.model.AppLanguage
import com.noorlearn.notifications.CloudAnnouncementDto
import com.noorlearn.notifications.CloudNotificationChecker
import com.noorlearn.notifications.CloudPushManager
import com.noorlearn.notifications.ReminderKind
import com.noorlearn.notifications.ReminderNotifications
import com.noorlearn.ui.localization.UniversalUiTranslator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase5CloudPushAndLegalTest {

    @Test
    fun `legal content translations cover privacy and terms in all 5 languages`() {
        val enPrivacy = LegalContentTranslations.privacySections(AppLanguage.ENGLISH)
        val enTerms = LegalContentTranslations.termsSections(AppLanguage.ENGLISH)
        assertEquals(4, enPrivacy.size)
        assertEquals(3, enTerms.size)

        listOf(AppLanguage.TELUGU, AppLanguage.HINDI, AppLanguage.TAMIL, AppLanguage.URDU).forEach { lang ->
            val p = LegalContentTranslations.privacySections(lang)
            val t = LegalContentTranslations.termsSections(lang)
            assertEquals(enPrivacy.size, p.size)
            assertEquals(enTerms.size, t.size)
            p.forEachIndexed { idx, (title, body) ->
                assertTrue(title.isNotBlank() && body.isNotBlank())
                assertNotEquals(enPrivacy[idx].first, title)
            }
            t.forEachIndexed { idx, (title, body) ->
                assertTrue(title.isNotBlank() && body.isNotBlank())
                assertNotEquals(enTerms[idx].first, title)
            }
        }
    }

    @Test
    fun `fcm topic naming and announcement language selection behave predictably`() {
        assertEquals("noor_en", CloudPushManager.topicForLanguage(AppLanguage.ENGLISH))
        assertEquals("noor_te", CloudPushManager.topicForLanguage(AppLanguage.TELUGU))
        assertEquals("noor_hi", CloudPushManager.topicForLanguage(AppLanguage.HINDI))
        assertEquals("noor_ta", CloudPushManager.topicForLanguage(AppLanguage.TAMIL))
        assertEquals("noor_ur", CloudPushManager.topicForLanguage(AppLanguage.URDU))

        val items = listOf(
            CloudAnnouncementDto("1", "Global", "All users", "dashboard", "all"),
            CloudAnnouncementDto("2", "Telugu", "Telugu msg", "surah_list", "te")
        )
        assertEquals("2", CloudNotificationChecker.pickAnnouncementForLanguage(items, "te")?.id)
        assertEquals("1", CloudNotificationChecker.pickAnnouncementForLanguage(items, "hi")?.id)
    }

    @Test
    fun `announcement copy and remaining profile legal strings translate across languages`() {
        listOf(AppLanguage.TELUGU, AppLanguage.HINDI, AppLanguage.TAMIL, AppLanguage.URDU).forEach { lang ->
            val msg = ReminderNotifications.messageFor(ReminderKind.ANNOUNCEMENT, lang)
            assertNotNull(msg)
            assertNotEquals("Noor Learn Reminder", msg.title)
            assertNotEquals("Sign Out", UniversalUiTranslator.translate("Sign Out", lang))
            assertNotEquals("Delete Account", UniversalUiTranslator.translate("Delete Account", lang))
            assertNotEquals("Back Up Progress & Unlock Noor AI", UniversalUiTranslator.translate("Back Up Progress & Unlock Noor AI", lang))
        }
    }
}
