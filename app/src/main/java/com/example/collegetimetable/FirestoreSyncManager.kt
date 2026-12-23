package com.example.collegetimetable

import android.content.Context
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

object FirestoreSyncManager {

    private val auth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }
    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    private fun parseDayOfWeek(doc: DocumentSnapshot): Int {
        val valAny = doc.get("day") ?: doc.get("dayOfWeek") ?: doc.get("day_of_week")
        return when (valAny) {
            is Number -> valAny.toInt()
            is String -> {
                valAny.toIntOrNull() ?: when (valAny.trim().lowercase()) {
                    "mon", "monday" -> 1
                    "tue", "tuesday" -> 2
                    "wed", "wednesday" -> 3
                    "thu", "thursday" -> 4
                    "fri", "friday" -> 5
                    "sat", "saturday" -> 6
                    "sun", "sunday" -> 7
                    else -> 1
                }
            }
            else -> 1
        }
    }

    private fun extractDateFromDoc(doc: DocumentSnapshot): Pair<String, Int?> {
        val fieldNames = listOf("dateIso", "date", "specificDate", "eventDate", "event_date", "dueDate", "due_date", "timestamp", "created_at", "createdAt")
        for (f in fieldNames) {
            val valAny = doc.get(f) ?: continue

            if (valAny is Timestamp) {
                val localDate = valAny.toDate().toInstant().atZone(ZoneId.systemDefault()).toLocalDate()
                return Pair(localDate.toString(), localDate.dayOfWeek.value)
            }
            if (valAny is Number && valAny.toLong() > 1000000000L) {
                val millis = if (valAny.toLong() < 10000000000L) valAny.toLong() * 1000L else valAny.toLong()
                val localDate = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
                return Pair(localDate.toString(), localDate.dayOfWeek.value)
            }
            if (valAny is String) {
                val str = valAny.trim()
                if (str.isEmpty()) continue

                val parsedDate = try {
                    if (str.length >= 10 && str[4] == '-' && str[7] == '-') {
                        LocalDate.parse(str.take(10))
                    } else if (str.length >= 10 && (str[2] == '/' || str[2] == '-')) {
                        val parts = str.take(10).split('/', '-')
                        if (parts.size == 3 && parts[2].length == 4) {
                            LocalDate.of(parts[2].toInt(), parts[1].toInt(), parts[0].toInt())
                        } else null
                    } else null
                } catch (_: Exception) {
                    null
                }

                if (parsedDate != null) {
                    return Pair(parsedDate.toString(), parsedDate.dayOfWeek.value)
                }
            }
        }
        return Pair("", null)
    }

    private fun parseMinutesFromField(
        doc: DocumentSnapshot,
        vararg fieldNames: String,
        defaultMin: Int
    ): Int {
        for (f in fieldNames) {
            val valAny = doc.get(f) ?: continue
            if (valAny is Number) return valAny.toInt()
            if (valAny is String) {
                val num = valAny.toIntOrNull()
                if (num != null) return num
                if (valAny.contains(":")) {
                    val parts = valAny.split(":")
                    val h = parts.getOrNull(0)?.toIntOrNull()
                    val m = parts.getOrNull(1)?.filter { it.isDigit() }?.toIntOrNull()
                    if (h != null && m != null) return h * 60 + m
                }
            }
        }
        return defaultMin
    }

    private fun parseNumberField(
        doc: DocumentSnapshot,
        vararg fieldNames: String,
        defaultVal: Int
    ): Int {
        for (f in fieldNames) {
            val valAny = doc.get(f) ?: continue
            if (valAny is Number) return valAny.toInt()
            if (valAny is String) {
                val num = valAny.toIntOrNull()
                if (num != null) return num
            }
        }
        return defaultVal
    }

    private fun parseClassEntry(doc: DocumentSnapshot): ClassEntry? {
        val id = doc.getString("id") ?: doc.id
        val subject = doc.getString("subject")
            ?: doc.getString("title")
            ?: doc.getString("name")
            ?: doc.getString("course")
            ?: return null

        val room = doc.getString("room") ?: doc.getString("location") ?: doc.getString("venue") ?: ""
        val teacher = doc.getString("teacher") ?: doc.getString("instructor") ?: doc.getString("professor") ?: ""

        val (extractedDateIso, derivedDay) = extractDateFromDoc(doc)
        val day = derivedDay ?: parseDayOfWeek(doc)

        val startMin = parseMinutesFromField(doc, "startMin", "startTime", "start_min", "start", defaultMin = 540)
        val endMin = parseMinutesFromField(doc, "endMin", "endTime", "end_min", "end", defaultMin = 600)
        val colorIndex = parseNumberField(doc, "colorIndex", "color_index", "color", defaultVal = 0)

        return ClassEntry(
            id = id,
            subject = subject,
            room = room,
            teacher = teacher,
            day = day,
            startMin = startMin,
            endMin = endMin,
            colorIndex = colorIndex,
            dateIso = extractedDateIso
        )
    }

    fun syncEntriesToCloud(context: Context, entry: ClassEntry) {
        val user = auth.currentUser ?: return
        val map = mapOf(
            "id" to entry.id,
            "subject" to entry.subject,
            "room" to entry.room,
            "teacher" to entry.teacher,
            "day" to entry.day,
            "startMin" to entry.startMin,
            "endMin" to entry.endMin,
            "colorIndex" to entry.colorIndex,
            "dateIso" to entry.dateIso
        )
        db.collection("users").document(user.uid)
            .collection("entries").document(entry.id)
            .set(map)
    }

    fun deleteEntryFromCloud(entryId: String) {
        val user = auth.currentUser ?: return
        db.collection("users").document(user.uid)
            .collection("entries").document(entryId)
            .delete()
    }

    fun syncAttendanceToCloud(record: AttendanceRecord) {
        val user = auth.currentUser ?: return
        val map = mapOf(
            "subject" to record.subject,
            "attended" to record.attended,
            "missed" to record.missed,
            "totalConducted" to record.totalConducted,
            "percentage" to record.percentage
        )
        db.collection("users").document(user.uid)
            .collection("attendance").document(record.subject)
            .set(map)
    }

    fun syncExamToCloud(exam: ExamEntry) {
        val user = auth.currentUser ?: return
        val map = mapOf(
            "id" to exam.id,
            "title" to exam.title,
            "subject" to exam.subject,
            "dateIso" to exam.dateIso,
            "priority" to exam.priority.name
        )
        db.collection("users").document(user.uid)
            .collection("exams").document(exam.id)
            .set(map)
    }

    fun deleteExamFromCloud(examId: String) {
        val user = auth.currentUser ?: return
        db.collection("users").document(user.uid)
            .collection("exams").document(examId)
            .delete()
    }

    fun startRealtimeSync(
        context: Context,
        onEntriesUpdated: (List<ClassEntry>) -> Unit,
        onAttendanceUpdated: (Map<String, AttendanceRecord>) -> Unit,
        onExamsUpdated: (List<ExamEntry>) -> Unit
    ) {
        val user = auth.currentUser ?: return

        // 1. Entries Realtime Listener (check entries & classes collections)
        db.collection("users").document(user.uid)
            .collection("entries")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                val list = snapshot.documents.mapNotNull { parseClassEntry(it) }
                onEntriesUpdated(list)
            }

        // 2. Attendance Realtime Listener
        db.collection("users").document(user.uid)
            .collection("attendance")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                val map = mutableMapOf<String, AttendanceRecord>()
                snapshot.documents.forEach { doc ->
                    val subject = doc.getString("subject") ?: doc.getString("title") ?: doc.id
                    val attended = parseNumberField(doc, "attended", "present", defaultVal = 0)
                    val missed = parseNumberField(doc, "missed", "absent", defaultVal = 0)

                    map[subject] = AttendanceRecord(
                        subject = subject,
                        attended = attended,
                        missed = missed
                    )
                }
                onAttendanceUpdated(map)
            }

        // 3. Exams Realtime Listener
        db.collection("users").document(user.uid)
            .collection("exams")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                val list = snapshot.documents.mapNotNull { doc ->
                    val id = doc.getString("id") ?: doc.id
                    val title = doc.getString("title") ?: doc.getString("subject") ?: doc.getString("name") ?: return@mapNotNull null
                    val subject = doc.getString("subject") ?: doc.getString("title") ?: ""
                    val (extractedDateIso, _) = extractDateFromDoc(doc)
                    val priorityStr = doc.getString("priority") ?: "MEDIUM"
                    val priority = try { ExamPriority.valueOf(priorityStr.uppercase()) } catch (_: Exception) { ExamPriority.MEDIUM }

                    ExamEntry(
                        id = id,
                        title = title,
                        subject = subject,
                        dateIso = extractedDateIso,
                        priority = priority
                    )
                }
                onExamsUpdated(list)
            }
    }

    /** Synthesizes all local and cloud Firebase data bidirectionally */
    fun synthesizeAllDataFromCloud(
        context: Context,
        localEntries: List<ClassEntry> = emptyList(),
        localAttendance: Map<String, AttendanceRecord> = emptyMap(),
        localExams: List<ExamEntry> = emptyList(),
        onEntriesUpdated: (List<ClassEntry>) -> Unit,
        onAttendanceUpdated: (Map<String, AttendanceRecord>) -> Unit,
        onExamsUpdated: (List<ExamEntry>) -> Unit,
        onComplete: (Boolean) -> Unit = {}
    ) {
        val user = auth.currentUser ?: run {
            onComplete(false)
            return
        }

        // Sync local entries, attendance & exams to cloud if present
        localEntries.forEach { syncEntriesToCloud(context, it) }
        localAttendance.values.forEach { syncAttendanceToCloud(it) }
        localExams.forEach { syncExamToCloud(it) }

        val userDocRef = db.collection("users").document(user.uid)

        // Synthesize Cloud Entries (Read entries & classes collections)
        userDocRef.collection("entries").get().addOnSuccessListener { snapshot ->
            val list = snapshot.documents.mapNotNull { parseClassEntry(it) }
            if (list.isNotEmpty()) {
                onEntriesUpdated(list)
            } else {
                // Fallback check 'classes' collection
                userDocRef.collection("classes").get().addOnSuccessListener { classesSnapshot ->
                    val classesList = classesSnapshot.documents.mapNotNull { parseClassEntry(it) }
                    if (classesList.isNotEmpty()) onEntriesUpdated(classesList)
                }
            }
        }

        // Synthesize Cloud Attendance
        userDocRef.collection("attendance").get().addOnSuccessListener { snapshot ->
            val map = mutableMapOf<String, AttendanceRecord>()
            snapshot.documents.forEach { doc ->
                val subject = doc.getString("subject") ?: doc.getString("title") ?: doc.id
                val attended = parseNumberField(doc, "attended", "present", defaultVal = 0)
                val missed = parseNumberField(doc, "missed", "absent", defaultVal = 0)

                map[subject] = AttendanceRecord(
                    subject = subject,
                    attended = attended,
                    missed = missed
                )
            }
            if (map.isNotEmpty()) onAttendanceUpdated(map)
        }

        // Synthesize Cloud Exams
        userDocRef.collection("exams").get().addOnSuccessListener { snapshot ->
            val list = snapshot.documents.mapNotNull { doc ->
                val id = doc.getString("id") ?: doc.id
                val title = doc.getString("title") ?: doc.getString("subject") ?: doc.getString("name") ?: return@mapNotNull null
                val subject = doc.getString("subject") ?: doc.getString("title") ?: ""
                val (extractedDateIso, _) = extractDateFromDoc(doc)
                val priorityStr = doc.getString("priority") ?: "MEDIUM"
                val priority = try { ExamPriority.valueOf(priorityStr.uppercase()) } catch (_: Exception) { ExamPriority.MEDIUM }

                ExamEntry(
                    id = id,
                    title = title,
                    subject = subject,
                    dateIso = extractedDateIso,
                    priority = priority
                )
            }
            if (list.isNotEmpty()) onExamsUpdated(list)
            onComplete(true)
        }.addOnFailureListener {
            onComplete(false)
        }
    }

    /** Permanently clears all Cloud Firestore data for the currently authenticated user */
    fun clearAllUserDataFromCloud(onComplete: (Boolean) -> Unit) {
        val user = auth.currentUser ?: run {
            onComplete(false)
            return
        }
        val userDocRef = db.collection("users").document(user.uid)

        val collections = listOf("entries", "classes", "attendance", "exams", "profile")
        var completedCount = 0
        var hasError = false

        for (colName in collections) {
            userDocRef.collection(colName).get()
                .addOnSuccessListener { snapshot ->
                    if (snapshot.isEmpty) {
                        completedCount++
                        if (completedCount == collections.size) {
                            userDocRef.delete().addOnCompleteListener { onComplete(!hasError) }
                        }
                    } else {
                        val batch = db.batch()
                        snapshot.documents.forEach { doc ->
                            batch.delete(doc.reference)
                        }
                        batch.commit().addOnCompleteListener { task ->
                            if (!task.isSuccessful) hasError = true
                            completedCount++
                            if (completedCount == collections.size) {
                                userDocRef.delete().addOnCompleteListener { onComplete(!hasError) }
                            }
                        }
                    }
                }
                .addOnFailureListener {
                    hasError = true
                    completedCount++
                    if (completedCount == collections.size) {
                        onComplete(false)
                    }
                }
        }
    }
}
