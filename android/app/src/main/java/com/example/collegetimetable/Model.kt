package com.example.collegetimetable

import android.net.Uri
import androidx.compose.ui.graphics.Color
import java.time.LocalDate
import java.util.UUID

/** One class slot. day: 1 = Monday ... 7 = Sunday. Times are minutes since midnight. */
data class ClassEntry(
    val id: String = UUID.randomUUID().toString(),
    val subject: String,
    val room: String,
    val teacher: String,
    val day: Int,
    val startMin: Int,
    val endMin: Int,
    val colorIndex: Int,
    val dateIso: String? = null,
    val overrideOfId: String? = null,
    val isCancelled: Boolean = false
)

fun entriesForDate(entries: List<ClassEntry>, date: LocalDate): List<ClassEntry> {
    val dateIso = date.toString()
    val datedEntries = entries.filter { it.dateIso == dateIso }
    val overriddenIds = datedEntries.mapNotNull { it.overrideOfId }.toSet()

    return entries.filter { entry ->
        if (entry.dateIso != null) {
            entry.dateIso == dateIso && !entry.isCancelled
        } else {
            entry.day == date.dayOfWeek.value && entry.id !in overriddenIds && !entry.isCancelled
        }
    }.sortedBy { it.startMin }
}

val dayNames = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
val dayShort = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

val classColors = listOf(
    Color(0xFF00F5D4), // Hyper Cyan
    Color(0xFF5B6CFF), // Electric Indigo
    Color(0xFFA3FF12), // Plasma Lime
    Color(0xFFFFB800), // Signal Amber
    Color(0xFFFF2A5F), // Laser Crimson
    Color(0xFF38BDF8), // Sky Laser
    Color(0xFFC084FC), // Neon Violet
    Color(0xFF2DD4BF)  // Teal Pulse
)

fun formatTime(minutes: Int): String {
    val h = minutes / 60
    val m = minutes % 60
    val suffix = if (h >= 12) "PM" else "AM"
    val h12 = if (h % 12 == 0) 12 else h % 12
    return "%d:%02d %s".format(h12, m, suffix)
}

data class UserProfile(
    val displayName: String = "",
    val profileDriveUrl: String = "",
    val profileImageUrl: String = "",
    val accentTheme: String = ""
)

data class NoteEntry(
    val id: String = UUID.randomUUID().toString(),
    val subject: String = "",
    val title: String,
    val content: String = "",
    val isDone: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

data class DriveImageLink(
    val shareUrl: String,
    val imageUrl: String
)

fun parseDriveImageLink(value: String): DriveImageLink? {
    val trimmed = value.trim()
    if (trimmed.isEmpty()) return null
    val uri = runCatching { Uri.parse(trimmed) }.getOrNull() ?: return null
    if (!uri.scheme.equals("https", ignoreCase = true) ||
        !uri.host.equals("drive.google.com", ignoreCase = true)
    ) {
        return null
    }

    val path = uri.path.orEmpty()
    val pathMatch = Regex("/file/d/([\\w-]+)").find(path)
    val fileId = pathMatch?.groupValues?.getOrNull(1) ?: uri.getQueryParameter("id")
    if (fileId.isNullOrBlank() || !Regex("^[\\w-]{10,200}$").matches(fileId)) {
        return null
    }

    return DriveImageLink(
        shareUrl = "https://drive.google.com/file/d/$fileId/view",
        imageUrl = "https://drive.google.com/thumbnail?id=${Uri.encode(fileId)}&sz=w512"
    )
}
