package com.example.collegetimetable.components

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.collegetimetable.GlassDialogShape
import com.example.collegetimetable.GlassErrorColor
import com.example.collegetimetable.GlassPanel
import com.example.collegetimetable.NoteEntry
import com.example.collegetimetable.OrbitForeground
import com.example.collegetimetable.OrbitLine
import com.example.collegetimetable.OrbitMonoFamily
import com.example.collegetimetable.OrbitMuted
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.delay
import org.json.JSONArray
import org.json.JSONObject

class NoteRepository(context: Context) {
    private val prefs = context.getSharedPreferences("notes_prefs", Context.MODE_PRIVATE)

    fun loadAll(): List<NoteEntry> {
        val raw = prefs.getString("notes", null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { i ->
                val obj = arr.optJSONObject(i) ?: return@mapNotNull null
                val title = obj.optString("title", "").takeIf { it.isNotBlank() } ?: return@mapNotNull null
                NoteEntry(
                    id = obj.optString("id"),
                    subject = obj.optString("subject", ""),
                    title = title,
                    content = obj.optString("content", ""),
                    isDone = obj.optBoolean("isDone", false),
                    updatedAt = obj.optLong("updatedAt", 0L)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveAll(notes: List<NoteEntry>) {
        val arr = JSONArray()
        notes.forEach { n ->
            arr.put(
                JSONObject()
                    .put("id", n.id)
                    .put("subject", n.subject)
                    .put("title", n.title)
                    .put("content", n.content)
                    .put("isDone", n.isDone)
                    .put("updatedAt", n.updatedAt)
            )
        }
        prefs.edit().putString("notes", arr.toString()).apply()
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }
}

@Composable
fun FocusTimerDialog(
    subjects: List<String>,
    accentColor: Color,
    hazeState: HazeState,
    onDismiss: () -> Unit
) {
    val presets = listOf(25 to "Focus 25m", 15 to "Sprint 15m", 5 to "Break 5m")
    var selectedMinutes by remember { mutableIntStateOf(25) }
    var remainingSeconds by remember { mutableIntStateOf(25 * 60) }
    var isRunning by remember { mutableStateOf(false) }
    var selectedSubject by remember { mutableStateOf(subjects.firstOrNull() ?: "General Study") }

    LaunchedEffect(isRunning, remainingSeconds) {
        if (isRunning && remainingSeconds > 0) {
            delay(1000L)
            remainingSeconds -= 1
        } else if (remainingSeconds == 0) {
            isRunning = false
        }
    }

    val totalSeconds = (selectedMinutes * 60).coerceAtLeast(1)
    val progress = remainingSeconds.toFloat() / totalSeconds.toFloat()
    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        GlassPanel(
            hazeState = hazeState,
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .padding(vertical = 16.dp),
            shape = GlassDialogShape,
            shadowElevation = 24.dp,
            glassAlphaTop = 0.96f,
            glassAlphaBottom = 0.92f
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Timer,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "FOCUS TIMER",
                            fontFamily = OrbitMonoFamily,
                            fontSize = 11.sp,
                            color = accentColor,
                            letterSpacing = 1.2.sp
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = OrbitMuted,
                        modifier = Modifier
                            .size(22.dp)
                            .clickable { onDismiss() }
                    )
                }

                // Presets
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    presets.forEach { (m, label) ->
                        val active = selectedMinutes == m
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (active) accentColor.copy(alpha = 0.2f) else OrbitForeground.copy(alpha = 0.06f))
                                .border(1.dp, if (active) accentColor else OrbitLine, CircleShape)
                                .clickable {
                                    isRunning = false
                                    selectedMinutes = m
                                    remainingSeconds = m * 60
                                }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) accentColor else OrbitMuted
                            )
                        }
                    }
                }

                // Countdown Ring
                Box(
                    modifier = Modifier.size(168.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(156.dp)) {
                        drawArc(
                            color = OrbitForeground.copy(alpha = 0.1f),
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = accentColor,
                            startAngle = -90f,
                            sweepAngle = 360f * progress,
                            useCenter = false,
                            style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "%02d:%02d".format(mins, secs),
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = OrbitForeground
                        )
                        Text(
                            text = selectedSubject,
                            style = MaterialTheme.typography.bodySmall,
                            color = OrbitMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Subject chips
                if (subjects.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        (listOf("General Study") + subjects).distinct().forEach { subj ->
                            val active = selectedSubject == subj
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (active) accentColor.copy(alpha = 0.16f) else OrbitForeground.copy(alpha = 0.05f))
                                    .border(1.dp, if (active) accentColor.copy(alpha = 0.6f) else OrbitLine, CircleShape)
                                    .clickable { selectedSubject = subj }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = subj,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) OrbitForeground else OrbitMuted
                                )
                            }
                        }
                    }
                }

                // Controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            isRunning = false
                            remainingSeconds = selectedMinutes * 60
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, tint = OrbitForeground, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reset", color = OrbitForeground)
                    }
                    Button(
                        onClick = { isRunning = !isRunning },
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1.4f)
                    ) {
                        Icon(
                            imageVector = if (isRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = null,
                            tint = Color(0xFFFFFDF9),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isRunning) "Pause" else "Start",
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFFFDF9)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NotesDialog(
    notes: List<NoteEntry>,
    subjects: List<String>,
    accentColor: Color,
    hazeState: HazeState,
    onSaveNote: (NoteEntry) -> Unit,
    onDeleteNote: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var selectedSubject by remember { mutableStateOf(subjects.firstOrNull() ?: "General") }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = accentColor,
        unfocusedBorderColor = OrbitForeground.copy(alpha = 0.22f),
        focusedLabelColor = accentColor,
        unfocusedLabelColor = OrbitMuted,
        focusedTextColor = OrbitForeground,
        unfocusedTextColor = OrbitForeground,
        cursorColor = accentColor
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        GlassPanel(
            hazeState = hazeState,
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .padding(vertical = 16.dp),
            shape = GlassDialogShape,
            shadowElevation = 24.dp,
            glassAlphaTop = 0.96f,
            glassAlphaBottom = 0.92f
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "SOLARIS NOTES",
                            fontFamily = OrbitMonoFamily,
                            fontSize = 10.sp,
                            color = accentColor,
                            letterSpacing = 1.2.sp
                        )
                        Text(
                            text = "Tasks & Study Notes",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OrbitForeground
                        )
                    }
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = OrbitMuted,
                        modifier = Modifier
                            .size(22.dp)
                            .clickable { onDismiss() }
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    (listOf("General") + subjects).distinct().forEach { subj ->
                        val active = selectedSubject == subj
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (active) accentColor.copy(alpha = 0.18f) else OrbitForeground.copy(alpha = 0.05f))
                                .border(1.dp, if (active) accentColor else OrbitLine, CircleShape)
                                .clickable { selectedSubject = subj }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(subj, style = MaterialTheme.typography.labelSmall, color = if (active) accentColor else OrbitMuted)
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Task or note title") },
                    singleLine = true,
                    colors = fieldColors,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it },
                    label = { Text("Details / links (optional)") },
                    maxLines = 2,
                    colors = fieldColors,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Button(
                    onClick = {
                        val trimmed = title.trim()
                        if (trimmed.isNotEmpty()) {
                            onSaveNote(
                                NoteEntry(
                                    subject = selectedSubject,
                                    title = trimmed,
                                    content = content.trim(),
                                    isDone = false,
                                    updatedAt = System.currentTimeMillis()
                                )
                            )
                            title = ""
                            content = ""
                        }
                    },
                    enabled = title.trim().isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = Color(0xFFFFFDF9), modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Note", fontWeight = FontWeight.Bold, color = Color(0xFFFFFDF9))
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (notes.isEmpty()) {
                        item {
                            Text(
                                text = "No notes yet. Add homework, lab reminders, or syllabus topics above.",
                                style = MaterialTheme.typography.bodySmall,
                                color = OrbitMuted,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    } else {
                        items(notes, key = { it.id }) { note ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(OrbitForeground.copy(alpha = 0.05f))
                                    .border(1.dp, OrbitLine, RoundedCornerShape(14.dp))
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(if (note.isDone) accentColor else Color.Transparent)
                                        .border(1.5.dp, if (note.isDone) accentColor else OrbitMuted, CircleShape)
                                        .clickable {
                                            onSaveNote(note.copy(isDone = !note.isDone, updatedAt = System.currentTimeMillis()))
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (note.isDone) {
                                        Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFFFFFDF9), modifier = Modifier.size(14.dp))
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = note.title,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (note.isDone) OrbitMuted else OrbitForeground,
                                        textDecoration = if (note.isDone) TextDecoration.LineThrough else TextDecoration.None
                                    )
                                    if (note.content.isNotBlank() || note.subject.isNotBlank()) {
                                        Text(
                                            text = listOfNotNull(
                                                note.subject.takeIf { it.isNotBlank() },
                                                note.content.takeIf { it.isNotBlank() }
                                            ).joinToString(" · "),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OrbitMuted,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Delete",
                                    tint = GlassErrorColor.copy(alpha = 0.85f),
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clickable { onDeleteNote(note.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
