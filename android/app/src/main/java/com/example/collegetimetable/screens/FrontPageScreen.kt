package com.example.collegetimetable.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.collegetimetable.AttendanceRecord
import com.example.collegetimetable.ClassEntry
import com.example.collegetimetable.ExamEntry
import com.example.collegetimetable.GlassPanel
import com.example.collegetimetable.HeroStatus
import com.example.collegetimetable.OrbitBlue
import com.example.collegetimetable.OrbitForeground
import com.example.collegetimetable.OrbitLine
import com.example.collegetimetable.OrbitMonoFamily
import com.example.collegetimetable.OrbitMuted
import com.example.collegetimetable.OrbitPeach
import com.example.collegetimetable.OrbitSurfaceBottom
import com.example.collegetimetable.OrbitViolet
import com.example.collegetimetable.R
import com.example.collegetimetable.components.NavigationDestination
import com.example.collegetimetable.contrastOn
import com.example.collegetimetable.entriesForDate
import com.example.collegetimetable.formatTime
import com.example.collegetimetable.getHeroStatus
import dev.chrisbanes.haze.HazeState
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
fun FrontPageScreen(
    entries: List<ClassEntry>,
    attendanceRecords: Map<String, AttendanceRecord>,
    exams: List<ExamEntry>,
    openNotesCount: Int,
    currentDateTime: LocalDateTime,
    biometricLockEnabled: Boolean,
    accentColor: Color,
    hazeState: HazeState,
    onEnterStudio: (NavigationDestination) -> Unit,
    onOpenFocusTimer: () -> Unit,
    onOpenNotes: () -> Unit,
    is24Hour: Boolean = false
) {
    val context = LocalContext.current
    val todayDate = currentDateTime.toLocalDate()
    val todayEntries = remember(entries, todayDate) { entriesForDate(entries, todayDate) }
    val heroStatus = getHeroStatus(todayEntries, currentDateTime)
    val nowMin = currentDateTime.hour * 60 + currentDateTime.minute
    val completedToday = todayEntries.count { nowMin >= it.endMin }
    val upcomingToday = remember(todayEntries, nowMin) {
        todayEntries.filter { it.endMin > nowMin }.take(2)
    }

    val totalAttended = attendanceRecords.values.sumOf { it.attended }
    val totalConducted = attendanceRecords.values.sumOf { it.totalConducted }
    val overallPct = if (totalConducted == 0) 100f else (totalAttended.toFloat() / totalConducted.toFloat()) * 100f

    val greetingLabel = when (currentDateTime.hour) {
        in 5..11 -> "GOOD MORNING"
        in 12..16 -> "GOOD AFTERNOON"
        else -> "GOOD EVENING"
    }
    val dateLabel = remember(todayDate) {
        todayDate.format(DateTimeFormatter.ofPattern("EEEE, MMM d")).uppercase()
    }

    val (liveTitle, liveSubtitle, livePill) = when (heroStatus) {
        is HeroStatus.OngoingClass -> Triple(
            heroStatus.entry.subject,
            "${formatTime(heroStatus.entry.startMin, is24Hour)} – ${formatTime(heroStatus.entry.endMin, is24Hour)}" +
                if (heroStatus.entry.room.isNotBlank()) " · ${heroStatus.entry.room}" else "",
            "LIVE · ${heroStatus.formattedRemaining} LEFT"
        )
        is HeroStatus.NextClass -> Triple(
            heroStatus.entry.subject,
            "${formatTime(heroStatus.entry.startMin, is24Hour)} – ${formatTime(heroStatus.entry.endMin, is24Hour)}" +
                if (heroStatus.entry.room.isNotBlank()) " · ${heroStatus.entry.room}" else "",
            "UP NEXT · IN ${heroStatus.formattedUntilStart}"
        )
        is HeroStatus.AllDoneToday -> Triple(
            "All classes wrapped for today",
            "${todayEntries.size} ${if (todayEntries.size == 1) "session" else "sessions"} completed · Review notes or plan tomorrow",
            "COMPLETE"
        )
        is HeroStatus.NoClassesScheduled -> Triple(
            "Clear schedule today",
            "Add a one-off class or start a focus sprint",
            "OPEN DAY"
        )
    }

    val primaryButtonFg = contrastOn(accentColor)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Next-Gen Live Studio Command Card
        GlassPanel(
            hazeState = hazeState,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            shadowElevation = 16.dp
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                accentColor.copy(alpha = 0.16f),
                                Color.Transparent
                            )
                        )
                    )
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(11.dp))
                                    .background(OrbitSurfaceBottom)
                                    .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(11.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_solaris_logo),
                                    contentDescription = "Solaris",
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = greetingLabel,
                                    fontFamily = OrbitMonoFamily,
                                    fontSize = 10.sp,
                                    color = accentColor,
                                    letterSpacing = 1.2.sp
                                )
                                Text(
                                    text = dateLabel,
                                    fontFamily = OrbitMonoFamily,
                                    fontSize = 10.sp,
                                    color = OrbitMuted,
                                    letterSpacing = 0.8.sp
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(OrbitBlue.copy(alpha = 0.14f))
                                .border(1.dp, OrbitBlue.copy(alpha = 0.4f), CircleShape)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = livePill,
                                fontFamily = OrbitMonoFamily,
                                fontSize = 9.sp,
                                color = OrbitBlue,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = liveTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = OrbitForeground,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = liveSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = OrbitMuted,
                            lineHeight = 18.sp
                        )
                    }

                    // Today's Progress Bar
                    if (todayEntries.isNotEmpty()) {
                        val progress = (completedToday.toFloat() / todayEntries.size.toFloat()).coerceIn(0f, 1f)
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "TODAY'S PROGRESS",
                                    fontFamily = OrbitMonoFamily,
                                    fontSize = 9.sp,
                                    color = OrbitMuted,
                                    letterSpacing = 1.sp
                                )
                                Text(
                                    text = "$completedToday / ${todayEntries.size} DONE",
                                    fontFamily = OrbitMonoFamily,
                                    fontSize = 9.sp,
                                    color = OrbitForeground,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(CircleShape)
                                    .background(OrbitSurfaceBottom)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(progress)
                                        .height(5.dp)
                                        .clip(CircleShape)
                                        .background(
                                            Brush.horizontalGradient(listOf(accentColor, OrbitBlue))
                                        )
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onEnterStudio(NavigationDestination.TODAY) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accentColor,
                                contentColor = primaryButtonFg
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1.4f)
                                .height(44.dp)
                        ) {
                            Text(
                                text = "Enter Studio",
                                fontWeight = FontWeight.Bold,
                                color = primaryButtonFg
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = primaryButtonFg,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        OutlinedButton(
                            onClick = onOpenFocusTimer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Timer,
                                contentDescription = null,
                                tint = OrbitForeground,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Focus", color = OrbitForeground, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        // Upcoming Classes Preview Strip (if any remain today)
        if (upcomingToday.isNotEmpty()) {
            GlassPanel(
                hazeState = hazeState,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                shadowElevation = 6.dp,
                onClick = { onEnterStudio(NavigationDestination.TODAY) }
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "UPCOMING TODAY",
                            fontFamily = OrbitMonoFamily,
                            fontSize = 9.sp,
                            color = accentColor,
                            letterSpacing = 1.sp
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open Agenda",
                            tint = OrbitMuted,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    upcomingToday.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(OrbitSurfaceBottom)
                                .border(1.dp, OrbitLine, RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.subject,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = OrbitForeground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (item.room.isNotBlank()) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = null,
                                            tint = OrbitMuted,
                                            modifier = Modifier.size(11.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = item.room,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontSize = 11.sp,
                                            color = OrbitMuted
                                        )
                                    }
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = accentColor,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = formatTime(item.startMin, is24Hour),
                                    fontFamily = OrbitMonoFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = OrbitForeground
                                )
                            }
                        }
                    }
                }
            }
        }

        // 2x2 Bento Telemetry Grid
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FrontBentoTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.CalendarToday,
                tint = accentColor,
                label = "TODAY",
                value = "${todayEntries.size} ${if (todayEntries.size == 1) "class" else "classes"}",
                sub = "Open agenda",
                hazeState = hazeState,
                onClick = { onEnterStudio(NavigationDestination.TODAY) }
            )
            FrontBentoTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.CheckCircle,
                tint = OrbitBlue,
                label = "ATTENDANCE",
                value = "%.1f%%".format(overallPct),
                sub = if (overallPct >= 75f) "75% Safe zone" else "Needs attention",
                hazeState = hazeState,
                onClick = { onEnterStudio(NavigationDestination.ATTENDANCE) }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FrontBentoTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.School,
                tint = OrbitPeach,
                label = "EXAMS",
                value = "${exams.size} upcoming",
                sub = "View deadlines",
                hazeState = hazeState,
                onClick = { onEnterStudio(NavigationDestination.EXAMS) }
            )
            FrontBentoTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.Checklist,
                tint = OrbitViolet,
                label = "NOTES",
                value = "$openNotesCount open",
                sub = "Open checklist",
                hazeState = hazeState,
                onClick = onOpenNotes
            )
        }

        // Companion Web & Security Strip
        GlassPanel(
            hazeState = hazeState,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            shadowElevation = 6.dp,
            onClick = {
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://chronos-monarch.cv/")))
                }
            }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(
                        imageVector = Icons.Default.Fingerprint,
                        contentDescription = null,
                        tint = if (biometricLockEnabled) OrbitBlue else OrbitMuted,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Solaris Web Companion",
                            style = MaterialTheme.typography.labelMedium,
                            color = OrbitForeground
                        )
                        Text(
                            text = if (biometricLockEnabled) "Biometric lock active · chronos-monarch.cv" else "chronos-monarch.cv · Tap to open",
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = "Open Web",
                    tint = accentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun FrontBentoTile(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    tint: Color,
    label: String,
    value: String,
    sub: String,
    hazeState: HazeState,
    onClick: () -> Unit
) {
    GlassPanel(
        hazeState = hazeState,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 6.dp,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(tint.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(15.dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = label,
                    fontFamily = OrbitMonoFamily,
                    fontSize = 9.sp,
                    color = OrbitMuted,
                    letterSpacing = 1.sp
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = OrbitForeground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = sub,
                    style = MaterialTheme.typography.bodySmall,
                    fontSize = 11.sp,
                    color = tint
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(11.dp)
                )
            }
        }
    }
}
