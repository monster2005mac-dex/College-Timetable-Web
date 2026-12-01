package com.example.collegetimetable.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.collegetimetable.entriesForDate
import com.example.collegetimetable.getHeroStatus
import dev.chrisbanes.haze.HazeState
import java.time.LocalDateTime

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
    onOpenNotes: () -> Unit
) {
    val context = LocalContext.current
    val todayEntries = entriesForDate(entries, currentDateTime.toLocalDate())
    val heroStatus = getHeroStatus(todayEntries, currentDateTime)

    val totalAttended = attendanceRecords.values.sumOf { it.attended }
    val totalConducted = attendanceRecords.values.sumOf { it.totalConducted }
    val overallPct = if (totalConducted == 0) 100f else (totalAttended.toFloat() / totalConducted.toFloat()) * 100f

    val liveBadgeText = when (heroStatus) {
        is HeroStatus.OngoingClass -> "IN SESSION · ${heroStatus.entry.subject}"
        is HeroStatus.NextClass -> "UP NEXT · ${heroStatus.entry.subject}"
        is HeroStatus.AllDoneToday -> "ALL CLASSES COMPLETE TODAY"
        is HeroStatus.NoClassesScheduled -> "CLEAR SCHEDULE TODAY"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Next-Gen Hero Studio Card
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
                                accentColor.copy(alpha = 0.14f),
                                Color.Transparent
                            )
                        )
                    )
                    .padding(22.dp)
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
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(OrbitSurfaceBottom)
                                    .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_solaris_logo),
                                    contentDescription = "Solaris",
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "SOLARIS STUDIO",
                                    fontFamily = OrbitMonoFamily,
                                    fontSize = 10.sp,
                                    color = accentColor,
                                    letterSpacing = 1.3.sp
                                )
                                Text(
                                    text = "Edition 02 · Synced",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontSize = 11.sp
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
                                text = "LIVE",
                                fontFamily = OrbitMonoFamily,
                                fontSize = 9.sp,
                                color = OrbitBlue,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Text(
                        text = "Your week,\nengineered.",
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = OrbitForeground,
                        lineHeight = 36.sp
                    )

                    Text(
                        text = "Classes, bunk simulator, focus timer, and study notes in one synchronized command center.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OrbitMuted,
                        lineHeight = 18.sp
                    )

                    // Live Status Strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(OrbitSurfaceBottom)
                            .border(1.dp, OrbitLine, RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(OrbitBlue)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = liveBadgeText,
                            fontFamily = OrbitMonoFamily,
                            fontSize = 10.sp,
                            color = OrbitForeground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { onEnterStudio(NavigationDestination.TODAY) },
                            colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1.4f)
                        ) {
                            Text(
                                text = "Enter Studio",
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        OutlinedButton(
                            onClick = onOpenFocusTimer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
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
                sub = "Open agenda →",
                hazeState = hazeState,
                onClick = { onEnterStudio(NavigationDestination.TODAY) }
            )
            FrontBentoTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.CheckCircle,
                tint = OrbitBlue,
                label = "ATTENDANCE",
                value = "%.1f%%".format(overallPct),
                sub = "Bunk simulator →",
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
                sub = "View deadlines →",
                hazeState = hazeState,
                onClick = { onEnterStudio(NavigationDestination.EXAMS) }
            )
            FrontBentoTile(
                modifier = Modifier.weight(1f),
                icon = Icons.Default.Checklist,
                tint = OrbitViolet,
                label = "NOTES",
                value = "$openNotesCount open",
                sub = "Open checklist →",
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
            Text(
                text = sub,
                style = MaterialTheme.typography.bodySmall,
                fontSize = 11.sp,
                color = tint
            )
        }
    }
}
