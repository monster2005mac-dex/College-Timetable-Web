package com.example.collegetimetable

import androidx.compose.ui.graphics.Color
import java.util.UUID

/** One class slot. day: 1 = Monday ... 7 = Sunday. Times are minutes since midnight. dateIso: Optional specific date "YYYY-MM-DD" */
data class ClassEntry(
    val id: String = UUID.randomUUID().toString(),
    val subject: String,
    val room: String,
    val teacher: String,
    val day: Int,
    val startMin: Int,
    val endMin: Int,
    val colorIndex: Int,
    val dateIso: String = ""
)

/** Returns true if entry belongs to target date (either matching specific dateIso or recurring day of week) */
fun matchesDate(entry: ClassEntry, date: java.time.LocalDate): Boolean {
    val trimmedIso = entry.dateIso.trim()
    return if (trimmedIso.isNotEmpty()) {
        try {
            java.time.LocalDate.parse(trimmedIso) == date
        } catch (_: Exception) {
            trimmedIso == date.toString()
        }
    } else {
        entry.day == date.dayOfWeek.value
    }
}

val dayNames = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
val dayShort = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

val classColors = listOf(
    Color(0xFF00F5D4), Color(0xFF5B6CFF), Color(0xFFA3FF12), Color(0xFFFFB800),
    Color(0xFFFF2A5F), Color(0xFF38BDF8), Color(0xFFC084FC), Color(0xFF2DD4BF)
)

fun formatTime(minutes: Int): String {
    val h = minutes / 60
    val m = minutes % 60
    val suffix = if (h >= 12) "PM" else "AM"
    val h12 = if (h % 12 == 0) 12 else h % 12
    return "%d:%02d %s".format(h12, m, suffix)
}

