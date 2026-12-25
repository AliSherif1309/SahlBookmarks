package com.sahl.bookmarks.util

import android.content.Context
import android.database.Cursor
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class SahlPrayerState(
    val gentleRemembranceEnabled: Boolean = true,
    val isFriday: Boolean = false,
    val timeOfDayPeriod: String? = null
)

object SahlPrayerStateClient {
    const val AUTHORITY = "com.sahl.adhan.union"
    val CONTENT_URI: Uri = Uri.parse("content://$AUTHORITY/prayer_state")

    const val COL_GENTLE_REMEMBRANCE_ENABLED = "gentle_remembrance_enabled"
    const val COL_IS_FRIDAY = "is_friday"
    const val COL_TIME_OF_DAY_PERIOD = "time_of_day_period"

    private val PROJECTION = arrayOf(
        COL_GENTLE_REMEMBRANCE_ENABLED,
        COL_IS_FRIDAY,
        COL_TIME_OF_DAY_PERIOD
    )

    suspend fun read(context: Context): SahlPrayerState = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.query(CONTENT_URI, PROJECTION, null, null, null)?.use { cursor ->
                parseCursor(cursor)
            } ?: SahlPrayerState()
        }.getOrDefault(SahlPrayerState())
    }

    internal fun parseCursor(cursor: Cursor?): SahlPrayerState {
        if (cursor == null || !cursor.moveToFirst()) return SahlPrayerState()
        return SahlPrayerState(
            gentleRemembranceEnabled = cursor.readBoolean(
                COL_GENTLE_REMEMBRANCE_ENABLED,
                default = true
            ),
            isFriday = cursor.readBoolean(
                COL_IS_FRIDAY,
                default = false
            ),
            timeOfDayPeriod = cursor.readNullableString(COL_TIME_OF_DAY_PERIOD)
        )
    }

    fun shouldShowGentleRemembrance(
        localEnabled: Boolean,
        adhanState: SahlPrayerState
    ): Boolean = localEnabled && adhanState.gentleRemembranceEnabled

    private fun Cursor.readBoolean(columnName: String, default: Boolean): Boolean {
        val index = getColumnIndex(columnName)
        if (index < 0 || isNull(index)) return default
        return when (getType(index)) {
            Cursor.FIELD_TYPE_INTEGER -> getInt(index) != 0
            Cursor.FIELD_TYPE_STRING -> {
                when (getString(index)?.trim()?.lowercase()) {
                    "1", "true", "yes" -> true
                    "0", "false", "no" -> false
                    else -> default
                }
            }
            else -> default
        }
    }

    private fun Cursor.readNullableString(columnName: String): String? {
        val index = getColumnIndex(columnName)
        if (index < 0 || isNull(index)) return null
        return getString(index)?.trim()?.takeIf { it.isNotEmpty() }
    }
}
