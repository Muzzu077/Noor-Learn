package com.noorlearn.ui.screens

import com.noorlearn.data.local.preferences.UserPreferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.Mockito.verify
import org.mockito.MockitoAnnotations

@OptIn(ExperimentalCoroutinesApi::class)
class DailyJourneyViewModelTest {

    @Mock
    private lateinit var userPreferences: UserPreferencesDataStore

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: DailyJourneyViewModel

    @Before
    fun setUp() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(testDispatcher)

        `when`(userPreferences.streakCount).thenReturn(flowOf(3))
        `when`(userPreferences.dailyJourneyTasksCompleted).thenReturn(flowOf(setOf("morning_adhkar")))
        `when`(userPreferences.totalNoorXp).thenReturn(flowOf(280))
        `when`(userPreferences.gentlePauseEnabled).thenReturn(flowOf(false))
        `when`(userPreferences.activeHabitIds).thenReturn(flowOf(setOf("protect_eyes")))
        `when`(userPreferences.habitCleanStartMs).thenReturn(flowOf(0L))

        viewModel = DailyJourneyViewModel(userPreferences)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `viewModel should load streak count and completed tasks from preferences`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.streakCount.collect {}
        }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.completedTasks.collect {}
        }

        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(3, viewModel.streakCount.value)
        assertTrue(viewModel.completedTasks.value.contains("morning_adhkar"))
    }

    @Test
    fun `noorPoints should emit persisted cumulative XP from preferences`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.noorPoints.collect {}
        }

        testDispatcher.scheduler.advanceUntilIdle()

        assertEquals(280, viewModel.noorPoints.value)
    }

    @Test
    fun `toggleTask should delegate to userPreferences add XP and update streak`() = runTest {
        `when`(userPreferences.toggleDailyJourneyTask("surah_reading")).thenReturn(true)

        viewModel.toggleTask("surah_reading")
        testDispatcher.scheduler.advanceUntilIdle()

        verify(userPreferences).toggleDailyJourneyTask("surah_reading")
        verify(userPreferences).addNoorXp(10)
        verify(userPreferences).updateStreak()
    }
}
