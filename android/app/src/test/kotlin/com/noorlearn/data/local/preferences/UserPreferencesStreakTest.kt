package com.noorlearn.data.local.preferences

import org.junit.Assert.assertEquals
import org.junit.Test

class UserPreferencesStreakTest {

    @Test
    fun `first activity sets streak to 1 and longest to 1`() {
        val (streak, longest, day) = UserPreferencesDataStore.computeNextStreakState(
            lastActiveDay = null,
            todayDay = "2026-12-01",
            yesterdayDay = "2026-11-30",
            currentStreak = 0,
            longestStreak = 0
        )
        assertEquals(1, streak)
        assertEquals(1, longest)
        assertEquals("2026-12-01", day)
    }

    @Test
    fun `activity on consecutive calendar day increments streak regardless of hour`() {
        val (streak, longest, day) = UserPreferencesDataStore.computeNextStreakState(
            lastActiveDay = "2026-11-30",
            todayDay = "2026-12-01",
            yesterdayDay = "2026-11-30",
            currentStreak = 4,
            longestStreak = 4
        )
        assertEquals(5, streak)
        assertEquals(5, longest)
        assertEquals("2026-12-01", day)
    }

    @Test
    fun `same calendar day activity does not double increment`() {
        val (streak, longest, _) = UserPreferencesDataStore.computeNextStreakState(
            lastActiveDay = "2026-12-01",
            todayDay = "2026-12-01",
            yesterdayDay = "2026-11-30",
            currentStreak = 3,
            longestStreak = 7
        )
        assertEquals(3, streak)
        assertEquals(7, longest)
    }

    @Test
    fun `gap larger than one calendar day resets current streak while preserving longest`() {
        val (streak, longest, day) = UserPreferencesDataStore.computeNextStreakState(
            lastActiveDay = "2026-11-28",
            todayDay = "2026-12-01",
            yesterdayDay = "2026-11-30",
            currentStreak = 6,
            longestStreak = 12
        )
        assertEquals(1, streak)
        assertEquals(12, longest)
        assertEquals("2026-12-01", day)
    }
}
