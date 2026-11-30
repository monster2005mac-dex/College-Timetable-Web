package com.example.collegetimetable

import android.content.Context
import android.content.Intent
import android.util.Base64
import androidx.core.content.FileProvider
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.nio.charset.StandardCharsets
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import java.util.UUID

object TimetableExporter {

    fun exportToIcs(context: Context, entries: List<ClassEntry>) {
        val sb = StringBuilder()
        sb.append("BEGIN:VCALENDAR\n")
        sb.append("VERSION:2.0\n")
        sb.append("PRODID:-//Grimoire//NONSGML v1.0//EN\n")

        val today = LocalDate.now()

        val overridesByOriginal = entries
            .filter { it.dateIso != null && it.overrideOfId != null }
            .groupBy { it.overrideOfId }

        entries.forEach { entry ->
            if (entry.isCancelled) return@forEach
            val eventDate = entry.dateIso?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            if (entry.dateIso != null && eventDate == null) return@forEach
            val isOneOff = eventDate != null
            val date = eventDate ?: run {
                val dayOfWeek = try { DayOfWeek.of(entry.day) } catch (_: Exception) { DayOfWeek.MONDAY }
                today.with(TemporalAdjusters.nextOrSame(dayOfWeek))
            }
            val baseEntry = entry.overrideOfId?.let { originalId -> entries.firstOrNull { it.id == originalId } }
            val startH = entry.startMin / 60
            val startM = entry.startMin % 60
            val endH = entry.endMin / 60
            val endM = entry.endMin % 60

            val dateStr = date.toString().replace("-", "")
            val dtStart = "%sT%02d%02d00".format(dateStr, startH, startM)
            val dtEnd = "%sT%02d%02d00".format(dateStr, endH, endM)

            sb.append("BEGIN:VEVENT\n")
            sb.append("UID:${baseEntry?.id ?: entry.id}@collegetimetable\n")
            sb.append("SUMMARY:${entry.subject}\n")
            if (entry.room.isNotEmpty()) sb.append("LOCATION:${entry.room}\n")
            if (entry.teacher.isNotEmpty()) sb.append("DESCRIPTION:Instructor: ${entry.teacher}\n")
            sb.append("DTSTART:$dtStart\n")
            sb.append("DTEND:$dtEnd\n")

            if (baseEntry != null) {
                val recurrenceId = "%sT%02d%02d00".format(
                    dateStr,
                    baseEntry.startMin / 60,
                    baseEntry.startMin % 60
                )
                sb.append("RECURRENCE-ID:$recurrenceId\n")
            } else if (!isOneOff) {
                val rruleDay = when (entry.day) {
                    1 -> "MO"
                    2 -> "TU"
                    3 -> "WE"
                    4 -> "TH"
                    5 -> "FR"
                    6 -> "SA"
                    else -> "SU"
                }
                sb.append("RRULE:FREQ=WEEKLY;BYDAY=$rruleDay\n")
                overridesByOriginal[entry.id].orEmpty().forEach overrideLoop@{ override ->
                    val overrideDate = runCatching { LocalDate.parse(override.dateIso) }.getOrNull() ?: return@overrideLoop
                    sb.append("EXDATE:%sT%02d%02d00\n".format(
                        overrideDate.toString().replace("-", ""),
                        entry.startMin / 60,
                        entry.startMin % 60
                    ))
                }
            }
            sb.append("END:VEVENT\n")
        }

        sb.append("END:VCALENDAR\n")

        try {
            val file = File(context.cacheDir, "College_Timetable.ics")
            file.writeText(sb.toString())

            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/calendar"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Share / Export Timetable (.ics)"))
        } catch (e: Exception) {
            // Share intent fallback
        }
    }

    fun shareAsJson(context: Context, entries: List<ClassEntry>) {
        val arr = JSONArray()
        entries.forEach { e ->
            arr.put(
                JSONObject()
                    .put("subject", e.subject)
                    .put("room", e.room)
                    .put("teacher", e.teacher)
                    .put("day", e.day)
                    .put("startMin", e.startMin)
                    .put("endMin", e.endMin)
                    .put("colorIndex", e.colorIndex)
                    .put("dateIso", e.dateIso)
                    .put("overrideOfId", e.overrideOfId)
                    .put("isCancelled", e.isCancelled)
            )
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, arr.toString(2))
        }
        context.startActivity(Intent.createChooser(intent, "Share Timetable Data"))
    }

    fun exportAllDataJson(
        context: Context,
        userEmail: String?,
        displayName: String,
        profile: UserProfile,
        entries: List<ClassEntry>,
        attendance: Map<String, AttendanceRecord>,
        exams: List<ExamEntry>
    ): Boolean {
        return try {
            val scheduleArr = JSONArray()
            entries.forEach { e ->
                scheduleArr.put(
                    JSONObject()
                        .put("id", e.id)
                        .put("subject", e.subject)
                        .put("room", e.room)
                        .put("teacher", e.teacher)
                        .put("day", e.day)
                        .put("startMin", e.startMin)
                        .put("endMin", e.endMin)
                        .put("colorIndex", e.colorIndex)
                        .put("dateIso", e.dateIso ?: JSONObject.NULL)
                        .put("overrideOfId", e.overrideOfId ?: JSONObject.NULL)
                        .put("isCancelled", e.isCancelled)
                )
            }

            val attendanceArr = JSONArray()
            attendance.values.forEach { r ->
                attendanceArr.put(
                    JSONObject()
                        .put("id", r.subject)
                        .put("subject", r.subject)
                        .put("attended", r.attended)
                        .put("missed", r.missed)
                        .put("totalConducted", r.totalConducted)
                        .put("percentage", r.percentage)
                )
            }

            val examsArr = JSONArray()
            exams.forEach { ex ->
                examsArr.put(
                    JSONObject()
                        .put("id", ex.id)
                        .put("title", ex.title)
                        .put("subject", ex.subject)
                        .put("dateIso", ex.dateIso)
                        .put("priority", ex.priority.name)
                )
            }

            val root = JSONObject()
                .put("exportedAt", java.time.Instant.now().toString())
                .put(
                    "profile",
                    JSONObject()
                        .put("displayName", profile.displayName)
                        .put("profileDriveUrl", profile.profileDriveUrl)
                        .put("profileImageUrl", profile.profileImageUrl)
                )
                .put("schedule", scheduleArr)
                .put("attendance", attendanceArr)
                .put("exams", examsArr)
                .put(
                    "account",
                    JSONObject()
                        .put("email", userEmail ?: JSONObject.NULL)
                        .put("displayName", displayName)
                )

            val fileName = "campus-orbit-data-${LocalDate.now()}.json"
            val file = File(context.cacheDir, fileName)
            file.writeText(root.toString(2))

            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, fileName)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Save / Export Grimoire Data"))
            true
        } catch (_: Exception) {
            false
        }
    }

    fun exportShareCode(entries: List<ClassEntry>): String {
        val arr = JSONArray()
        entries.filter { it.dateIso == null && !it.isCancelled }.forEach { e ->
            arr.put(
                JSONObject()
                    .put("subject", e.subject)
                    .put("room", e.room)
                    .put("teacher", e.teacher)
                    .put("day", e.day)
                    .put("startMin", e.startMin)
                    .put("endMin", e.endMin)
                    .put("colorIndex", e.colorIndex)
            )
        }
        val encoded = Base64.encodeToString(
            arr.toString().toByteArray(StandardCharsets.UTF_8),
            Base64.NO_WRAP
        )
        return "GRIMOIRE1:$encoded"
    }

    fun importFromCodeOrJson(raw: String): List<ClassEntry> {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return emptyList()
        val jsonText = if (trimmed.startsWith("GRIMOIRE1:")) {
            val payload = trimmed.removePrefix("GRIMOIRE1:").trim()
            String(Base64.decode(payload, Base64.DEFAULT), StandardCharsets.UTF_8)
        } else {
            trimmed
        }

        val arr = if (jsonText.trimStart().startsWith("{")) {
            JSONObject(jsonText).optJSONArray("schedule") ?: JSONArray()
        } else {
            JSONArray(jsonText)
        }

        val result = mutableListOf<ClassEntry>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val subject = obj.optString("subject", "").trim()
            if (subject.isEmpty()) continue
            val day = obj.optInt("day", 1).coerceIn(1, 7)
            val startMin = obj.optInt("startMin", 540).coerceIn(0, 1439)
            val endMin = obj.optInt("endMin", startMin + 60).coerceIn(startMin + 5, 1440)
            result.add(
                ClassEntry(
                    id = UUID.randomUUID().toString(),
                    subject = subject,
                    room = obj.optString("room", ""),
                    teacher = obj.optString("teacher", ""),
                    day = day,
                    startMin = startMin,
                    endMin = endMin,
                    colorIndex = obj.optInt("colorIndex", i % 8),
                    dateIso = obj.optString("dateIso", "").takeIf { it.isNotBlank() && it != "null" },
                    isCancelled = obj.optBoolean("isCancelled", false)
                )
            )
        }
        return result
    }
}
