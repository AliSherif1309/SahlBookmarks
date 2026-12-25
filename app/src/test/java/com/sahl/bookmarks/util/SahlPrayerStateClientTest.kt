package com.sahl.bookmarks.util

import android.content.Context
import android.database.MatrixCursor
import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SahlPrayerStateClientTest {

    @Test
    fun parseCursor_returnsDefaultsWhenNullOrEmpty() {
        assertEquals(SahlPrayerState(), SahlPrayerStateClient.parseCursor(null))

        val empty = MatrixCursor(
            arrayOf(
                SahlPrayerStateClient.COL_GENTLE_REMEMBRANCE_ENABLED,
                SahlPrayerStateClient.COL_IS_FRIDAY,
                SahlPrayerStateClient.COL_TIME_OF_DAY_PERIOD
            )
        )
        empty.use {
            assertEquals(SahlPrayerState(), SahlPrayerStateClient.parseCursor(it))
        }
    }

    @Test
    fun parseCursor_readsIntegerValues() {
        val cursor = MatrixCursor(
            arrayOf(
                SahlPrayerStateClient.COL_GENTLE_REMEMBRANCE_ENABLED,
                SahlPrayerStateClient.COL_IS_FRIDAY,
                SahlPrayerStateClient.COL_TIME_OF_DAY_PERIOD
            )
        )
        cursor.addRow(arrayOf<Any?>(0, 1, "morning"))
        cursor.use {
            val state = SahlPrayerStateClient.parseCursor(it)
            assertFalse(state.gentleRemembranceEnabled)
            assertTrue(state.isFriday)
            assertEquals("morning", state.timeOfDayPeriod)
        }
    }

    @Test
    fun parseCursor_readsStringBooleansAndBlankPeriod() {
        val cursor = MatrixCursor(
            arrayOf(
                SahlPrayerStateClient.COL_GENTLE_REMEMBRANCE_ENABLED,
                SahlPrayerStateClient.COL_IS_FRIDAY,
                SahlPrayerStateClient.COL_TIME_OF_DAY_PERIOD
            )
        )
        cursor.addRow(arrayOf<Any?>("true", "false", "   "))
        cursor.use {
            val state = SahlPrayerStateClient.parseCursor(it)
            assertTrue(state.gentleRemembranceEnabled)
            assertFalse(state.isFriday)
            assertNull(state.timeOfDayPeriod)
        }
    }

    @Test
    fun read_fallsBackSilentlyWhenProviderMissing() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val state = SahlPrayerStateClient.read(context)
        assertTrue(state.gentleRemembranceEnabled)
        assertFalse(state.isFriday)
        assertNull(state.timeOfDayPeriod)
    }

    @Test
    fun shouldShowGentleRemembrance_requiresBothLocalAndAdhanEnabled() {
        val enabledState = SahlPrayerState(gentleRemembranceEnabled = true)
        val disabledState = SahlPrayerState(gentleRemembranceEnabled = false)

        assertTrue(SahlPrayerStateClient.shouldShowGentleRemembrance(true, enabledState))
        assertFalse(SahlPrayerStateClient.shouldShowGentleRemembrance(false, enabledState))
        assertFalse(SahlPrayerStateClient.shouldShowGentleRemembrance(true, disabledState))
        assertFalse(SahlPrayerStateClient.shouldShowGentleRemembrance(false, disabledState))
    }
}
