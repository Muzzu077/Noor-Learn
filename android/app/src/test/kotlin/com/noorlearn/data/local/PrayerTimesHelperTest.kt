package com.noorlearn.data.local

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class PrayerTimesHelperTest {

    @Test
    fun `getPrayerTimes produces chronologically ordered realistic times for Hyderabad`() {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata")).apply {
            set(2026, Calendar.JUNE, 21, 10, 0, 0)
        }
        val times = PrayerTimesHelper.getPrayerTimes(
            calendar = cal,
            latitude = 17.385,
            longitude = 78.4867,
            timeZoneOffsetHours = 5.5,
            method = PrayerCalculationMethod.KARACHI,
            isHanafiAsr = false
        )

        assertEquals(5, times.size)
        val mins = times.map { it.hour * 60 + it.minute }
        for (i in 0 until mins.lastIndex) {
            assertTrue("Expected prayer $i (${times[i]}) before ${times[i + 1]}", mins[i] < mins[i + 1])
        }

        // Summer solstice in Hyderabad: Fajr ~04:10-04:40, Dhuhr ~12:15-12:30, Maghrib ~18:45-19:05
        assertEquals(4, times[0].hour)
        assertEquals(12, times[1].hour)
        assertEquals(18, times[3].hour)
    }

    @Test
    fun `Hanafi Asr occurs later than Shafi Asr on same day and location`() {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Riyadh")).apply {
            set(2026, Calendar.MARCH, 20, 12, 0, 0)
        }
        val shafi = PrayerTimesHelper.getPrayerTimes(cal, 21.4225, 39.8262, 3.0, PrayerCalculationMethod.MAKKAH, false)
        val hanafi = PrayerTimesHelper.getPrayerTimes(cal, 21.4225, 39.8262, 3.0, PrayerCalculationMethod.MAKKAH, true)

        val shafiAsr = shafi[2].hour * 60 + shafi[2].minute
        val hanafiAsr = hanafi[2].hour * 60 + hanafi[2].minute
        assertTrue("Expected Hanafi Asr ($hanafiAsr) later than Shafi Asr ($shafiAsr)", hanafiAsr > shafiAsr + 30)
    }

    @Test
    fun `getNextPrayer wraps to tomorrow Fajr after Isha`() {
        val cal = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 1, 23, 30, 0)
        }
        val times = listOf(
            PrayerTime("Fajr", "05:00 AM", "Fajr", 5, 0),
            PrayerTime("Dhuhr", "12:15 PM", "Dhuhr", 12, 15),
            PrayerTime("Asr", "03:30 PM", "Asr", 15, 30),
            PrayerTime("Maghrib", "05:45 PM", "Maghrib", 17, 45),
            PrayerTime("Isha", "07:05 PM", "Isha", 19, 5)
        )
        val (next, countdown) = PrayerTimesHelper.getNextPrayer(cal, times)
        assertEquals("Fajr", next.name)
        assertEquals("5h 30m", countdown)
    }

    @Test
    fun `default prayer calendar uses Asia Kolkata timezone and Chennai IST prayer windows`() {
        val defaultCal = PrayerTimesHelper.defaultCalendar()
        assertEquals("Asia/Kolkata", defaultCal.timeZone.id)
        assertEquals(13.0827, PrayerTimesHelper.DEFAULT_LATITUDE, 0.0001)
        assertEquals(80.2707, PrayerTimesHelper.DEFAULT_LONGITUDE, 0.0001)

        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata")).apply {
            set(2026, Calendar.DECEMBER, 5, 10, 0, 0)
        }
        val times = PrayerTimesHelper.getPrayerTimes(calendar = cal)
        assertEquals(5, times.size)
        // Chennai in December (IST): Fajr ~05:00-05:25, Dhuhr ~11:55-12:15, Maghrib ~17:35-17:55
        assertEquals(5, times[0].hour)
        assertTrue("Expected Chennai Dhuhr around 11-12 IST, was ${times[1]}", times[1].hour in 11..12)
        assertEquals(17, times[3].hour)
    }
}
