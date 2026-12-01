package com.example.collegetimetable.screens

import java.time.LocalDate
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.collegetimetable.ClassEntry
import com.example.collegetimetable.GlassPanel
import com.example.collegetimetable.OrbitForeground
import com.example.collegetimetable.OrbitSurfaceTop
import com.example.collegetimetable.HeroStatus
import com.example.collegetimetable.WeekInfo
import com.example.collegetimetable.components.CurrentWeekStrip
import com.example.collegetimetable.components.HeroNowCard
import com.example.collegetimetable.components.TimelineClassCard
import com.example.collegetimetable.dayNames
import com.example.collegetimetable.entriesForDate
import com.example.collegetimetable.getClassProgressStatus
import com.example.collegetimetable.getHeroStatus
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.time.LocalDateTime

@Composable
fun TodayScreen(
    entries: List<ClassEntry>,
    weekInfo: WeekInfo,
    selectedDate: LocalDate,
    currentDateTime: LocalDateTime,
    accentColor: Color,
    hazeState: HazeState,
    is24Hour: Boolean = false,
    onDateSelected: (LocalDate) -> Unit,
    onAddClassClicked: () -> Unit,
    onClassClicked: (ClassEntry) -> Unit,
    onClassDeleteClicked: (ClassEntry, LocalDate) -> Unit,
    onOpenFullCalendar: () -> Unit = {},
    onMarkAttendance: (String, Boolean) -> Unit = { _, _ -> },
    overallAttendancePct: Float = 100f,
    openNotesCount: Int = 0,
    onOpenFocusTimer: () -> Unit = {},
    onOpenNotes: () -> Unit = {}
) {
    val coroutineScope = rememberCoroutineScope()
    val todayDate = remember(currentDateTime) { currentDateTime.toLocalDate() }
    val nowMin = remember(currentDateTime) { currentDateTime.hour * 60 + currentDateTime.minute }

    val pagerState = rememberPagerState(
        initialPage = weekInfo.days.indexOfFirst { it.date.isEqual(selectedDate) }.coerceIn(0, 6),
        pageCount = { 7 }
    )

    // Sync Pager Settled State to Selected Date without jitter during gesture
    LaunchedEffect(pagerState, weekInfo) {
        snapshotFlow { pagerState.settledPage }.collectLatest { page ->
            val pageDate = weekInfo.days.getOrNull(page)?.date
            if (pageDate != null && !pageDate.isEqual(selectedDate)) {
                onDateSelected(pageDate)
            }
        }
    }

    // Sync Selected Date changes from Strip/Calendar to Pager
    LaunchedEffect(selectedDate, weekInfo) {
        val targetPage = weekInfo.days.indexOfFirst { it.date.isEqual(selectedDate) }
        if (targetPage in 0..6 && pagerState.settledPage != targetPage && !pagerState.isScrollInProgress) {
            pagerState.animateScrollToPage(targetPage)
        }
    }

    val todayEntries = entriesForDate(entries, todayDate)
    val todayCompletedCount = todayEntries.count { nowMin >= it.endMin }

    Column(modifier = Modifier.fillMaxSize()) {
        CurrentWeekStrip(
            weekInfo = weekInfo,
            selectedDate = selectedDate,
            accentColor = accentColor,
            hazeState = hazeState,
            todayCompletedCount = todayCompletedCount,
            todayTotalCount = todayEntries.size,
            onDateSelected = { date ->
                onDateSelected(date)
                val targetPage = weekInfo.days.indexOfFirst { it.date.isEqual(date) }
                if (targetPage in 0..6) {
                    coroutineScope.launch {
                        pagerState.animateScrollToPage(targetPage)
                    }
                }
            },
            onJumpToToday = {
                onDateSelected(todayDate)
            },
            onOpenFullCalendar = onOpenFullCalendar
        )

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f)
        ) { pageIndex ->
            val pageDate = weekInfo.days.getOrNull(pageIndex)?.date ?: selectedDate
            val dayEntries = entriesForDate(entries, pageDate)
            val isSelectedToday = pageDate.isEqual(todayDate)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (isSelectedToday) {
                    item(key = "genz_3d_badge") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(accentColor.copy(alpha = 0.20f))
                                    .border(1.dp, accentColor, CircleShape)
                                    .padding(horizontal = 14.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "SOLARIS · CLOUD SYNC ACTIVE",
                                    fontFamily = com.example.collegetimetable.OrbitMonoFamily,
                                    color = accentColor,
                                    fontSize = 9.sp,
                                    letterSpacing = 1.2.sp
                                )
                            }
                        }
                    }
                }

                if (isSelectedToday) {
                    item(key = "bento_studio_row") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GlassPanel(
                                hazeState = hazeState,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(18.dp),
                                shadowElevation = 6.dp,
                                onClick = onOpenFocusTimer
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(accentColor.copy(alpha = 0.16f))
                                            .border(1.dp, accentColor.copy(alpha = 0.45f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Timer, contentDescription = null, tint = accentColor, modifier = Modifier.size(17.dp))
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text("Focus Timer", style = MaterialTheme.typography.labelMedium, color = OrbitForeground)
                                        Text("%.0f%% att.".format(overallAttendancePct), style = MaterialTheme.typography.bodySmall, fontSize = 11.sp)
                                    }
                                }
                            }
                            GlassPanel(
                                hazeState = hazeState,
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(18.dp),
                                shadowElevation = 6.dp,
                                onClick = onOpenNotes
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(com.example.collegetimetable.OrbitBlue.copy(alpha = 0.16f))
                                            .border(1.dp, com.example.collegetimetable.OrbitBlue.copy(alpha = 0.45f), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Checklist, contentDescription = null, tint = com.example.collegetimetable.OrbitBlue, modifier = Modifier.size(17.dp))
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text("Studio Notes", style = MaterialTheme.typography.labelMedium, color = OrbitForeground)
                                        Text("$openNotesCount open", style = MaterialTheme.typography.bodySmall, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                if (isSelectedToday && dayEntries.isNotEmpty()) {
                    item(key = "hero_now_card") {
                        val heroStatus = getHeroStatus(todayEntries, currentDateTime)
                        HeroNowCard(
                            status = heroStatus,
                            hazeState = hazeState,
                            accentColor = accentColor,
                            is24Hour = is24Hour,
                            onClick = {
                                if (heroStatus is HeroStatus.OngoingClass) {
                                    onClassClicked(heroStatus.entry)
                                } else if (heroStatus is HeroStatus.NextClass) {
                                    onClassClicked(heroStatus.entry)
                                }
                            }
                        )
                    }
                }

                if (dayEntries.isEmpty()) {
                    item(key = "empty_state") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 40.dp, start = 16.dp, end = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            GlassPanel(
                                hazeState = hazeState,
                                modifier = Modifier.fillMaxWidth(0.9f),
                                shape = RoundedCornerShape(28.dp),
                                shadowElevation = 10.dp
                            ) {
                                Column(
                                    modifier = Modifier.padding(32.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(CircleShape)
                                            .background(accentColor.copy(alpha = 0.25f))
                                            .border(1.dp, accentColor, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.EventNote,
                                            contentDescription = null,
                                            tint = accentColor,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    Text(
                                        text = "No classes on ${dayNames[pageDate.dayOfWeek.value - 1]}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center
                                    )

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = "Your schedule is clear! Tap below to add a lecture or lab slot.",
                                        style = MaterialTheme.typography.bodySmall,
                                        textAlign = TextAlign.Center,
                                        color = OrbitForeground.copy(alpha = 0.75f)
                                    )

                                    Spacer(modifier = Modifier.height(20.dp))

                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(accentColor)
                                            .clickable(onClick = onAddClassClicked)
                                            .padding(horizontal = 20.dp, vertical = 10.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Add,
                                                contentDescription = null,
                                                tint = Color(0xFFFFFDF9),
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Add Class",
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFFFFDF9)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    itemsIndexed(dayEntries, key = { _, item -> item.id }) { index, entry ->
                        val progressStatus = getClassProgressStatus(
                            entry = entry,
                            selectedDate = pageDate,
                            todayDate = todayDate,
                            currentDateTime = currentDateTime
                        )

                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn() + slideInVertically(initialOffsetY = { 30 * (index + 1) })
                        ) {
                            TimelineClassCard(
                                entry = entry,
                                progressStatus = progressStatus,
                                hazeState = hazeState,
                                is24Hour = is24Hour,
                                onClick = { onClassClicked(entry) },
                                onDelete = { onClassDeleteClicked(entry, pageDate) },
                                onMarkAttended = { onMarkAttendance(entry.subject, true) },
                                onMarkMissed = { onMarkAttendance(entry.subject, false) }
                            )
                        }
                    }
                }
            }
        }
    }
}
