package com.sahl.bookmarks.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object TimeFormatter {

    fun formatRelative(
        timestampMs: Long,
        nowMs: Long = System.currentTimeMillis(),
        locale: Locale = Locale.getDefault()
    ): String {
        if (timestampMs <= 0L) return ""
        val isArabic = locale.language.equals("ar", ignoreCase = true)
        val diffMs = (nowMs - timestampMs).coerceAtLeast(0L)
        val minutes = diffMs / 60_000L
        val hours = minutes / 60L
        val days = hours / 24L

        return when {
            minutes < 1L -> if (isArabic) "الآن" else "Just now"
            minutes < 60L -> if (isArabic) "منذ $minutes د" else "${minutes}m ago"
            hours < 24L -> if (isArabic) "منذ $hours س" else "${hours}h ago"
            days < 7L -> if (isArabic) "منذ $days ي" else "${days}d ago"
            else -> {
                val pattern = if (days > 300L) "MMM d, yyyy" else "MMM d"
                SimpleDateFormat(pattern, locale).format(Date(timestampMs))
            }
        }
    }
}
