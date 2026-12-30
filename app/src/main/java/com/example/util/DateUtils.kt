package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    private fun keyFormat(): SimpleDateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private fun shortDayFormat(): SimpleDateFormat = SimpleDateFormat("EEE", Locale.US)
    private fun displayFormat(): SimpleDateFormat = SimpleDateFormat("EEE, MMM d", Locale.US)
    private fun timeFormat(): SimpleDateFormat = SimpleDateFormat("h:mm a", Locale.US)

    fun todayKey(): String = keyFormat().format(Date())

    fun offsetDateKey(baseDateKey: String, daysOffset: Int): String {
        val cal = parseCalendar(baseDateKey)
        cal.add(Calendar.DAY_OF_YEAR, daysOffset)
        return keyFormat().format(cal.time)
    }

    fun lastNDaysKeys(days: Int, endDateKey: String = todayKey()): List<String> {
        val result = mutableListOf<String>()
        for (i in (days - 1) downTo 0) {
            result.add(offsetDateKey(endDateKey, -i))
        }
        return result
    }

    fun shortDayLabel(dateKey: String): String {
        val cal = parseCalendar(dateKey)
        return shortDayFormat().format(cal.time).take(3)
    }

    fun friendlyDateLabel(dateKey: String): String {
        val today = todayKey()
        val yesterday = offsetDateKey(today, -1)
        val tomorrow = offsetDateKey(today, 1)
        return when (dateKey) {
            today -> "Today"
            yesterday -> "Yesterday"
            tomorrow -> "Tomorrow"
            else -> displayFormat().format(parseCalendar(dateKey).time)
        }
    }

    fun formatTime(timestampMillis: Long): String {
        return timeFormat().format(Date(timestampMillis))
    }

    fun greetingPrefix(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    private fun parseCalendar(dateKey: String): Calendar {
        val cal = Calendar.getInstance()
        try {
            val parsed = keyFormat().parse(dateKey)
            if (parsed != null) {
                cal.time = parsed
            }
        } catch (_: Exception) {
            // Keep current date on parse fallback
        }
        cal.set(Calendar.HOUR_OF_DAY, 12)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        return cal
    }
}
