@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.collegetimetable

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import java.time.LocalDate
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import com.example.collegetimetable.components.FocusTimerDialog
import com.example.collegetimetable.components.FullMonthCalendarDialog
import com.example.collegetimetable.components.ThreeDInteractiveBackground
import com.example.collegetimetable.components.GlassAuthDialog
import com.example.collegetimetable.components.GlassBottomBar
import com.example.collegetimetable.components.GlassClassDialog
import com.example.collegetimetable.components.NavigationDestination
import com.example.collegetimetable.components.NoteRepository
import com.example.collegetimetable.components.NotesDialog
import com.example.collegetimetable.screens.AttendanceScreen
import com.example.collegetimetable.screens.ExamsScreen
import com.example.collegetimetable.screens.FrontPageScreen
import com.example.collegetimetable.screens.ProfileScreen
import com.example.collegetimetable.screens.SettingsScreen
import com.example.collegetimetable.screens.TodayScreen
import com.example.collegetimetable.screens.WeekGridScreen
import com.google.firebase.auth.FirebaseAuth
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.haze
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        ClassReminderReceiver.createNotificationChannel(this)
        WidgetUpdateWorker.enqueuePeriodicWork(this)

        val shortcutAction = intent?.action

        setContent {
            TimetableTheme {
                TimetableApp(shortcutAction = shortcutAction)
            }
        }
    }
}

@Composable
fun TimetableApp(
    shortcutAction: String? = null,
    vm: TimetableViewModel = viewModel()
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    val attendanceRepo = remember { AttendanceRepository(context) }
    val examRepo = remember { ExamRepository(context) }
    val noteRepo = remember { NoteRepository(context) }

    var attendanceRecords by remember { mutableStateOf(attendanceRepo.loadAll()) }
    var exams by remember { mutableStateOf(examRepo.loadAll()) }
    var notes by remember { mutableStateOf(noteRepo.loadAll()) }
    var isResettingData by remember { mutableStateOf(false) }

    val prefs = remember { context.getSharedPreferences("app_settings_prefs", Context.MODE_PRIVATE) }

    // Realtime Cloud Sync
    LaunchedEffect(Unit) {
        FirestoreSyncManager.startRealtimeSync(
            context = context,
            onEntriesUpdated = { list ->
                list.forEach { vm.upsert(it) }
            },
            onAttendanceUpdated = { map ->
                attendanceRecords = map
                attendanceRepo.saveAll(map)
            },
            onExamsUpdated = { list ->
                exams = list
                examRepo.saveAll(list)
            }
        )
    }

    // Persistent Settings
    var selectedWallpaper by remember {
        mutableStateOf(prefs.getString("selected_wallpaper", "builtin:0") ?: "builtin:0")
    }
    var is24Hour by remember {
        mutableStateOf(prefs.getBoolean("is_24_hour", false))
    }
    var weekStartsMonday by remember {
        mutableStateOf(prefs.getBoolean("week_starts_monday", true))
    }
    var remindersEnabled by remember {
        mutableStateOf(prefs.getBoolean("reminders_enabled", true))
    }
    var reminderLeadMinutes by remember {
        mutableIntStateOf(prefs.getInt("reminder_lead_minutes", 10))
    }

    var dynamicColors by remember { mutableStateOf(DynamicWallpaperColors()) }

    // Notification Permission Launcher for Android 13+
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    LaunchedEffect(remindersEnabled) {
        prefs.edit().putBoolean("reminders_enabled", remindersEnabled).apply()
        if (remindersEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    LaunchedEffect(reminderLeadMinutes) {
        prefs.edit().putInt("reminder_lead_minutes", reminderLeadMinutes).apply()
    }

    LaunchedEffect(selectedWallpaper) {
        prefs.edit().putString("selected_wallpaper", selectedWallpaper).apply()
        dynamicColors = extractWallpaperColors(context, selectedWallpaper)
    }

    LaunchedEffect(is24Hour) {
        prefs.edit().putBoolean("is_24_hour", is24Hour).apply()
    }

    LaunchedEffect(weekStartsMonday) {
        prefs.edit().putBoolean("week_starts_monday", weekStartsMonday).apply()
    }

    var selectedAccentTheme by remember {
        mutableStateOf(prefs.getString("accent_theme", "") ?: "")
    }
    var biometricLockEnabled by remember {
        mutableStateOf(prefs.getBoolean("biometric_lock_enabled", false))
    }
    var isAppLocked by rememberSaveable {
        mutableStateOf(biometricLockEnabled && SecurityManager.isBiometricAvailable(context))
    }
    var isAuthenticating by remember { mutableStateOf(false) }
    var biometricLockError by remember { mutableStateOf<String?>(null) }
    var userProfile by remember { mutableStateOf(UserProfile()) }

    LaunchedEffect(biometricLockEnabled) {
        prefs.edit().putBoolean("biometric_lock_enabled", biometricLockEnabled).apply()
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, biometricLockEnabled) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP &&
                biometricLockEnabled &&
                !isAuthenticating &&
                SecurityManager.isBiometricAvailable(context)
            ) {
                isAppLocked = true
                biometricLockError = null
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    fun triggerAppUnlock() {
        val activity = context as? FragmentActivity ?: return
        if (isAuthenticating) return
        isAuthenticating = true
        biometricLockError = null
        SecurityManager.promptBiometricUnlock(
            activity = activity,
            title = "Unlock Grimoire",
            subtitle = "Use your phone fingerprint, face, or screen lock",
            onSuccess = {
                isAuthenticating = false
                isAppLocked = false
                biometricLockError = null
            },
            onError = { err ->
                isAuthenticating = false
                biometricLockError = err
            }
        )
    }

    LaunchedEffect(isAppLocked) {
        if (isAppLocked && biometricLockEnabled) {
            triggerAppUnlock()
        }
    }

    LaunchedEffect(selectedAccentTheme) {
        prefs.edit().putString("accent_theme", selectedAccentTheme).apply()
    }

    val effectiveAccent = GrimoireAccent.fromKey(selectedAccentTheme)?.color ?: dynamicColors.accent
    val animatedAccent by animateColorAsState(targetValue = effectiveAccent, label = "accent")

    // State & Real-Time Time Ticker
    val hazeState = remember { HazeState() }
    val entries by vm.entries.collectAsStateWithLifecycle()
    val currentDateTime by rememberCurrentDateTime()
    val todayDate = remember(currentDateTime) { currentDateTime.toLocalDate() }

    // Schedule Alarms whenever entries or reminder settings update
    LaunchedEffect(entries, remindersEnabled, reminderLeadMinutes, is24Hour) {
        if (remindersEnabled) {
            AlarmScheduler.rescheduleAll(context, entries, reminderLeadMinutes, is24Hour)
        }
        TimetableWidget.refreshAll(context)
    }

    var selectedDateIso by rememberSaveable { mutableStateOf(todayDate.toString()) }
    val selectedDate = remember(selectedDateIso) {
        runCatching { java.time.LocalDate.parse(selectedDateIso) }.getOrDefault(todayDate)
    }
    var currentDestination by rememberSaveable { mutableStateOf(NavigationDestination.TODAY) }
    var showFrontPage by rememberSaveable { mutableStateOf(true) }
    var showProfileScreen by rememberSaveable { mutableStateOf(false) }
    var dialogEntry by remember { mutableStateOf<ClassEntry?>(null) }
    var showFullCalendarDialog by remember { mutableStateOf(false) }
    var showFocusTimerDialog by remember { mutableStateOf(false) }
    var showNotesDialog by remember { mutableStateOf(false) }
    var showAuthDialog by remember { mutableStateOf(false) }
    var currentUserUid by remember { mutableStateOf(AuthManager.currentUser?.uid) }
    val snackbarHostState = remember { SnackbarHostState() }

    DisposableEffect(Unit) {
        val auth = FirebaseAuth.getInstance()
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUserUid = firebaseAuth.currentUser?.uid
        }
        auth.addAuthStateListener(listener)
        onDispose { auth.removeAuthStateListener(listener) }
    }

    DisposableEffect(currentUserUid) {
        if (currentUserUid == null) {
            userProfile = UserProfile()
            onDispose { }
        } else {
            val profileReg = FirestoreSyncManager.subscribeUserProfile { profile ->
                userProfile = profile
                if (profile.accentTheme.isNotBlank()) {
                    selectedAccentTheme = profile.accentTheme
                }
            }
            val notesReg = FirestoreSyncManager.subscribeNotes { cloudNotes ->
                notes = cloudNotes
                noteRepo.saveAll(cloudNotes)
            }
            onDispose {
                profileReg?.remove()
                notesReg?.remove()
            }
        }
    }

    BackHandler(enabled = showProfileScreen) {
        showProfileScreen = false
    }

    // Handle App Shortcut intents
    LaunchedEffect(shortcutAction) {
        when (shortcutAction) {
            "com.example.collegetimetable.ADD_CLASS" -> {
                currentDestination = NavigationDestination.TODAY
                dialogEntry = ClassEntry(
                    subject = "", room = "", teacher = "",
                    day = selectedDate.dayOfWeek.value, startMin = 9 * 60, endMin = 10 * 60, colorIndex = 0,
                    dateIso = selectedDate.toString()
                )
            }
            "com.example.collegetimetable.OPEN_ATTENDANCE" -> {
                currentDestination = NavigationDestination.ATTENDANCE
            }
            "com.example.collegetimetable.OPEN_EXAMS" -> {
                currentDestination = NavigationDestination.EXAMS
            }
        }
    }

    val weekInfo = remember(selectedDate, entries, weekStartsMonday, todayDate) {
        getWeekInfo(selectedDate, entries, weekStartsMonday, todayDate = todayDate)
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        uri?.let {
            try {
                context.contentResolver.takePersistableUriPermission(
                    it,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            selectedWallpaper = it.toString()
        }
    }

    val statusBarPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val navBarPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color.Transparent
    ) { paddingValues ->
        Box(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            // Full Screen Solaris Warm Paper Background
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(OrbitBackground)
                    .haze(hazeState)
            ) {
                if (selectedWallpaper != "builtin:0") {
                    WallpaperImage(selectedWallpaper = selectedWallpaper)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(OrbitBackground.copy(alpha = 0.72f))
                    )
                }
                AmbientAuraBackground(accentColor = animatedAccent)
                ThreeDInteractiveBackground(accentColor = animatedAccent)
            }

            // Main Content Area
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = statusBarPadding)
            ) {
                // Top Header Bar (Campus Orbit Web Style)
                GlassPanel(
                    hazeState = hazeState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(20.dp),
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(11.dp))
                                .background(OrbitSurfaceBottom)
                                .border(1.dp, OrbitLine, RoundedCornerShape(11.dp))
                                .clickable {
                                    showProfileScreen = false
                                    showFrontPage = true
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_solaris_logo),
                                contentDescription = "Solaris",
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { showFullCalendarDialog = true },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "SOLARIS",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = OrbitForeground,
                                letterSpacing = 0.6.sp
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(OrbitSurfaceBottom)
                                    .border(1.dp, OrbitLine, RoundedCornerShape(5.dp))
                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "APP",
                                    fontFamily = OrbitMonoFamily,
                                    fontSize = 8.sp,
                                    color = OrbitMuted,
                                    letterSpacing = 1.sp
                                )
                            }
                        }

                        // Focus Timer Button
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(OrbitSurfaceBottom)
                                .border(1.dp, OrbitLine, CircleShape)
                                .clickable { showFocusTimerDialog = true }
                                .padding(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Timer,
                                contentDescription = "Focus Timer",
                                tint = OrbitForeground,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        // Notes & Tasks Button
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(OrbitSurfaceBottom)
                                .border(1.dp, OrbitLine, CircleShape)
                                .clickable { showNotesDialog = true }
                                .padding(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Checklist,
                                contentDescription = "Notes & Tasks",
                                tint = OrbitForeground,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        // Full Month Calendar Button
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(OrbitSurfaceBottom)
                                .border(1.dp, OrbitLine, CircleShape)
                                .clickable { showFullCalendarDialog = true }
                                .padding(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = "Full Month Calendar",
                                tint = OrbitForeground,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        // Calendar Export Share Button
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(OrbitSurfaceBottom)
                                .border(1.dp, OrbitLine, CircleShape)
                                .clickable { TimetableExporter.exportToIcs(context, entries) }
                                .padding(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Export Calendar",
                                tint = OrbitForeground,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Profile Avatar Button
                        val headerUser = AuthManager.currentUser
                        val headerName = userProfile.displayName.ifBlank {
                            headerUser?.displayName?.takeIf { it.isNotBlank() }
                                ?: headerUser?.email?.substringBefore("@")?.takeIf { it.isNotBlank() }
                                ?: ""
                        }
                        val headerImageUrl = userProfile.profileImageUrl.ifBlank {
                            headerUser?.photoUrl?.toString().orEmpty()
                        }
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    if (showProfileScreen) animatedAccent.copy(alpha = 0.22f)
                                    else OrbitSurfaceBottom
                                )
                                .border(
                                    1.2.dp,
                                    if (showProfileScreen) animatedAccent else animatedAccent.copy(alpha = 0.45f),
                                    CircleShape
                                )
                                .clickable { showProfileScreen = !showProfileScreen },
                            contentAlignment = Alignment.Center
                        ) {
                            if (headerImageUrl.isNotBlank()) {
                                AsyncImage(
                                    model = headerImageUrl,
                                    contentDescription = "Profile",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else if (headerName.isNotBlank()) {
                                Text(
                                    text = headerName.first().uppercaseChar().toString(),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = animatedAccent
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Profile",
                                    tint = animatedAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // Screen Navigation Switcher
                if (showProfileScreen) {
                    Box(modifier = Modifier.weight(1f)) {
                        ProfileScreen(
                            userProfile = userProfile,
                            entries = entries,
                            attendance = attendanceRecords,
                            exams = exams,
                            accentColor = animatedAccent,
                            hazeState = hazeState,
                            onBack = { showProfileScreen = false },
                            onOpenAuthClicked = { showAuthDialog = true }
                        )
                    }
                } else if (showFrontPage) {
                    Box(modifier = Modifier.weight(1f)) {
                        FrontPageScreen(
                            entries = entries,
                            attendanceRecords = attendanceRecords,
                            exams = exams,
                            openNotesCount = notes.count { !it.isDone },
                            currentDateTime = currentDateTime,
                            biometricLockEnabled = biometricLockEnabled,
                            accentColor = animatedAccent,
                            hazeState = hazeState,
                            onEnterStudio = { dest ->
                                showFrontPage = false
                                currentDestination = dest
                            },
                            onOpenFocusTimer = { showFocusTimerDialog = true },
                            onOpenNotes = { showNotesDialog = true },
                            is24Hour = is24Hour
                        )
                    }
                } else {
                    AnimatedContent(
                        targetState = currentDestination,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        modifier = Modifier.weight(1f),
                        label = "screen_transition"
                    ) { destination ->
                    when (destination) {
                        NavigationDestination.TODAY -> {
                            TodayScreen(
                                entries = entries,
                                weekInfo = weekInfo,
                                selectedDate = selectedDate,
                                currentDateTime = currentDateTime,
                                accentColor = animatedAccent,
                                hazeState = hazeState,
                                is24Hour = is24Hour,
                                onDateSelected = { selectedDateIso = it.toString() },
                                onAddClassClicked = {
                                    dialogEntry = ClassEntry(
                                        subject = "", room = "", teacher = "",
                                        day = selectedDate.dayOfWeek.value, startMin = 9 * 60, endMin = 10 * 60, colorIndex = 0,
                                        dateIso = selectedDate.toString()
                                    )
                                },
                                onClassClicked = { dialogEntry = it },
                                onClassDeleteClicked = { entry, pageDate ->
                                    if (entry.dateIso == null) {
                                        val cancelledOverride = ClassEntry(
                                            id = "occ_${pageDate}_${entry.id}",
                                            subject = entry.subject,
                                            room = entry.room,
                                            teacher = entry.teacher,
                                            day = pageDate.dayOfWeek.value,
                                            startMin = entry.startMin,
                                            endMin = entry.endMin,
                                            colorIndex = entry.colorIndex,
                                            dateIso = pageDate.toString(),
                                            overrideOfId = entry.id,
                                            isCancelled = true
                                        )
                                        vm.upsert(cancelledOverride)
                                        FirestoreSyncManager.syncEntriesToCloud(context, cancelledOverride)
                                        coroutineScope.launch {
                                            TimetableWidget.refreshAll(context)
                                            val result = snackbarHostState.showSnackbar(
                                                message = "Removed ${entry.subject} on $pageDate",
                                                actionLabel = "UNDO",
                                                duration = SnackbarDuration.Short
                                            )
                                            if (result == SnackbarResult.ActionPerformed) {
                                                vm.delete(cancelledOverride.id)
                                                FirestoreSyncManager.deleteEntryFromCloud(cancelledOverride.id)
                                                TimetableWidget.refreshAll(context)
                                            }
                                        }
                                    } else {
                                        vm.delete(entry.id)
                                        FirestoreSyncManager.deleteEntryFromCloud(entry.id)
                                        AlarmScheduler.cancelReminder(context, entry.id)
                                        coroutineScope.launch {
                                            TimetableWidget.refreshAll(context)
                                            val result = snackbarHostState.showSnackbar(
                                                message = "Deleted ${entry.subject}",
                                                actionLabel = "UNDO",
                                                duration = SnackbarDuration.Short
                                            )
                                            if (result == SnackbarResult.ActionPerformed) {
                                                vm.upsert(entry)
                                                FirestoreSyncManager.syncEntriesToCloud(context, entry)
                                                if (remindersEnabled) {
                                                    AlarmScheduler.scheduleReminder(context, entry, reminderLeadMinutes, is24Hour)
                                                }
                                                TimetableWidget.refreshAll(context)
                                            }
                                        }
                                    }
                                },
                                onOpenFullCalendar = { showFullCalendarDialog = true },
                                onMarkAttendance = { subject, attended ->
                                    val existing = attendanceRecords[subject] ?: AttendanceRecord(subject = subject)
                                    val updated = if (attended) {
                                        existing.copy(attended = existing.attended + 1)
                                    } else {
                                        existing.copy(missed = existing.missed + 1)
                                    }
                                    val newMap = attendanceRecords.toMutableMap()
                                    newMap[subject] = updated
                                    attendanceRecords = newMap
                                    attendanceRepo.saveAll(newMap)
                                    FirestoreSyncManager.syncAttendanceToCloud(updated)
                                    coroutineScope.launch {
                                        TimetableWidget.refreshAll(context)
                                        snackbarHostState.showSnackbar(
                                            if (attended) "Marked $subject attended" else "Marked $subject missed"
                                        )
                                    }
                                },
                                overallAttendancePct = run {
                                    val totalAtt = attendanceRecords.values.sumOf { it.attended }
                                    val totalCond = attendanceRecords.values.sumOf { it.totalConducted }
                                    if (totalCond == 0) 100f else (totalAtt.toFloat() / totalCond.toFloat()) * 100f
                                },
                                openNotesCount = notes.count { !it.isDone },
                                onOpenFocusTimer = { showFocusTimerDialog = true },
                                onOpenNotes = { showNotesDialog = true }
                            )
                        }

                        NavigationDestination.WEEK -> {
                            WeekGridScreen(
                                entries = entries,
                                accentColor = animatedAccent,
                                hazeState = hazeState,
                                is24Hour = is24Hour,
                                onClassClicked = { dialogEntry = it }
                            )
                        }

                        NavigationDestination.ATTENDANCE -> {
                            AttendanceScreen(
                                entries = entries,
                                attendanceRecords = attendanceRecords,
                                accentColor = animatedAccent,
                                hazeState = hazeState,
                                onAttendanceUpdated = { subject, updated ->
                                    val newMap = attendanceRecords.toMutableMap()
                                    newMap[subject] = updated
                                    attendanceRecords = newMap
                                    attendanceRepo.saveAll(newMap)
                                    FirestoreSyncManager.syncAttendanceToCloud(updated)
                                    coroutineScope.launch {
                                        TimetableWidget.refreshAll(context)
                                    }
                                }
                            )
                        }

                        NavigationDestination.EXAMS -> {
                            ExamsScreen(
                                exams = exams,
                                entries = entries,
                                accentColor = animatedAccent,
                                hazeState = hazeState,
                                onSaveExam = { savedExam ->
                                    val list = exams.toMutableList()
                                    val idx = list.indexOfFirst { it.id == savedExam.id }
                                    if (idx >= 0) list[idx] = savedExam else list.add(savedExam)
                                    exams = list
                                    examRepo.saveAll(list)
                                    FirestoreSyncManager.syncExamToCloud(savedExam)
                                },
                                onDeleteExam = { id ->
                                    val list = exams.filterNot { it.id == id }
                                    exams = list
                                    examRepo.saveAll(list)
                                    FirestoreSyncManager.deleteExamFromCloud(id)
                                }
                            )
                        }

                        NavigationDestination.SETTINGS -> {
                            SettingsScreen(
                                currentWallpaper = selectedWallpaper,
                                is24Hour = is24Hour,
                                weekStartsMonday = weekStartsMonday,
                                remindersEnabled = remindersEnabled,
                                reminderLeadMinutes = reminderLeadMinutes,
                                accentColor = animatedAccent,
                                hazeState = hazeState,
                                onWallpaperSelected = { selectedWallpaper = it },
                                onPickGalleryWallpaperClicked = {
                                    photoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                on24HourToggled = { is24Hour = it },
                                onWeekStartsMondayToggled = { weekStartsMonday = it },
                                onRemindersToggled = { remindersEnabled = it },
                                onReminderLeadMinutesSelected = { reminderLeadMinutes = it },
                                onOpenAuthClicked = { showAuthDialog = true },
                                userProfile = userProfile,
                                onOpenProfileClicked = { showProfileScreen = true },
                                entries = entries,
                                selectedAccentTheme = selectedAccentTheme,
                                onAccentThemeSelected = { themeKey ->
                                    selectedAccentTheme = themeKey
                                    if (AuthManager.currentUser != null) {
                                        FirestoreSyncManager.saveUserProfile(accentTheme = themeKey) {}
                                    }
                                },
                                onImportEntries = { imported ->
                                    imported.forEach { item ->
                                        vm.upsert(item)
                                        FirestoreSyncManager.syncEntriesToCloud(context, item)
                                        if (remindersEnabled) {
                                            AlarmScheduler.scheduleReminder(context, item, reminderLeadMinutes, is24Hour)
                                        }
                                    }
                                    coroutineScope.launch {
                                        TimetableWidget.refreshAll(context)
                                    }
                                },
                                biometricLockEnabled = biometricLockEnabled,
                                onBiometricLockToggled = { enabled ->
                                    biometricLockEnabled = enabled
                                    if (!enabled) isAppLocked = false
                                },
                                isResettingData = isResettingData,
                                onResetAllDataClicked = {
                                    if (isResettingData) return@SettingsScreen
                                    val hadSignedInUser = AuthManager.currentUser != null
                                    isResettingData = true
                                    FirestoreSyncManager.clearCurrentUserData { error ->
                                        if (error != null) {
                                            isResettingData = false
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar("Couldn’t clear your cloud data. Check your connection and try again.")
                                            }
                                            return@clearCurrentUserData
                                        }

                                        AlarmScheduler.cancelAll(context, entries)
                                        vm.clearAll()
                                        attendanceRepo.clearAll()
                                        examRepo.clearAll()
                                        prefs.edit().clear().apply()

                                        attendanceRecords = emptyMap()
                                        exams = emptyList()
                                        selectedWallpaper = "builtin:0"
                                        is24Hour = false
                                        weekStartsMonday = true
                                        remindersEnabled = true
                                        reminderLeadMinutes = 10
                                        biometricLockEnabled = false
                                        isAppLocked = false
                                        isResettingData = false

                                        coroutineScope.launch {
                                            TimetableWidget.refreshAll(context)
                                            snackbarHostState.showSnackbar(
                                                if (hadSignedInUser) "Local and cloud data cleared." else "Local app data cleared."
                                            )
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
            }

            // Bottom Floating Glass Navigation Bar (Aligned with Phone Nav Inset)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = navBarPadding)
            ) {
                GlassBottomBar(
                    currentDestination = currentDestination,
                    hazeState = hazeState,
                    accentColor = animatedAccent,
                    onDestinationSelected = {
                        showProfileScreen = false
                        showFrontPage = false
                        currentDestination = it
                    }
                )
            }

            // Floating Action Button (FAB) (Aligned above Bottom Bar & Phone Nav Inset)
            if (!showProfileScreen && !showFrontPage && currentDestination == NavigationDestination.TODAY) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(bottom = navBarPadding + 88.dp, end = 20.dp)
                ) {
                    GlassPanel(
                        hazeState = hazeState,
                        shape = CircleShape,
                        shadowElevation = 16.dp,
                        glassColor = animatedAccent,
                        glassAlphaTop = 0.45f,
                        glassAlphaBottom = 0.25f,
                        onClick = {
                            dialogEntry = ClassEntry(
                                subject = "", room = "", teacher = "",
                                day = selectedDate.dayOfWeek.value, startMin = 9 * 60, endMin = 10 * 60, colorIndex = 0,
                                dateIso = selectedDate.toString()
                            )
                        }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            animatedAccent.copy(alpha = 0.6f),
                                            animatedAccent.copy(alpha = 0.2f)
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add class",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
            }

            // PhonePe-Style Full-Screen Biometric Lock Overlay
            if (isAppLocked && biometricLockEnabled) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(OrbitBackground.copy(alpha = 0.96f))
                        .clickable(enabled = false) {},
                    contentAlignment = Alignment.Center
                ) {
                    GlassPanel(
                        hazeState = hazeState,
                        modifier = Modifier
                            .fillMaxWidth(0.88f)
                            .padding(16.dp),
                        shape = RoundedCornerShape(28.dp),
                        shadowElevation = 24.dp,
                        glassAlphaTop = 0.96f,
                        glassAlphaBottom = 0.92f
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(animatedAccent.copy(alpha = 0.2f))
                                    .border(1.5.dp, animatedAccent, RoundedCornerShape(18.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_solaris_logo),
                                    contentDescription = "Solaris",
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                            Spacer(modifier = Modifier.size(16.dp))
                            Text(
                                text = "Solaris is Locked",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = OrbitForeground
                            )
                            Spacer(modifier = Modifier.size(6.dp))
                            Text(
                                text = "Use your phone fingerprint, face, or screen lock to continue.",
                                style = MaterialTheme.typography.bodySmall,
                                color = OrbitMuted
                            )
                            biometricLockError?.let { err ->
                                Spacer(modifier = Modifier.size(10.dp))
                                Text(
                                    text = err,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GlassErrorColor
                                )
                            }
                            Spacer(modifier = Modifier.size(20.dp))
                            Button(
                                onClick = { triggerAppUnlock() },
                                colors = ButtonDefaults.buttonColors(containerColor = animatedAccent),
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Fingerprint,
                                    contentDescription = null,
                                    tint = Color(0xFF10160C),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Unlock Solaris",
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFFFDF9)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Auth Sign-In / Cloud Sync Glass Dialog
    if (showAuthDialog) {
        GlassAuthDialog(
            accentColor = animatedAccent,
            hazeState = hazeState,
            onSuccessLogin = {
                FirestoreSyncManager.startRealtimeSync(
                    context = context,
                    onEntriesUpdated = { list -> list.forEach { vm.upsert(it) } },
                    onAttendanceUpdated = { map -> attendanceRecords = map; attendanceRepo.saveAll(map) },
                    onExamsUpdated = { list -> exams = list; examRepo.saveAll(list) }
                )
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Signed in & Cloud Sync Active ⚡")
                }
            },
            onSignOut = {
                coroutineScope.launch {
                    snackbarHostState.showSnackbar("Signed out of Cloud Sync")
                }
            },
            onDismiss = { showAuthDialog = false }
        )
    }

    // Focus Timer Dialog
    if (showFocusTimerDialog) {
        val uniqueSubjects = entries.map { it.subject }.distinct().filter { it.isNotBlank() }
        FocusTimerDialog(
            subjects = uniqueSubjects,
            accentColor = animatedAccent,
            hazeState = hazeState,
            onDismiss = { showFocusTimerDialog = false }
        )
    }

    // Notes & Tasks Dialog
    if (showNotesDialog) {
        val uniqueSubjects = entries.map { it.subject }.distinct().filter { it.isNotBlank() }
        NotesDialog(
            notes = notes,
            subjects = uniqueSubjects,
            accentColor = animatedAccent,
            hazeState = hazeState,
            onSaveNote = { saved ->
                val list = notes.toMutableList()
                val idx = list.indexOfFirst { it.id == saved.id }
                if (idx >= 0) list[idx] = saved else list.add(0, saved)
                notes = list
                noteRepo.saveAll(list)
                FirestoreSyncManager.saveNoteToCloud(saved)
            },
            onDeleteNote = { id ->
                val list = notes.filterNot { it.id == id }
                notes = list
                noteRepo.saveAll(list)
                FirestoreSyncManager.deleteNoteFromCloud(id)
            },
            onDismiss = { showNotesDialog = false }
        )
    }

    // Full Month Interactive Calendar Dialog
    if (showFullCalendarDialog) {
        FullMonthCalendarDialog(
            initialDate = selectedDate,
            entries = entries,
            exams = exams,
            accentColor = animatedAccent,
            hazeState = hazeState,
            is24Hour = is24Hour,
            onDateSelected = { date ->
                selectedDateIso = date.toString()
            },
            onDismiss = { showFullCalendarDialog = false }
        )
    }

    // Add / Edit Glass Dialog
    dialogEntry?.let { entry ->
        GlassClassDialog(
            entry = entry,
            isNew = entries.none { it.id == entry.id },
            findConflict = vm::findConflict,
            accentColor = animatedAccent,
            hazeState = hazeState,
            is24Hour = is24Hour,
            onSaveEntries = { savedList ->
                savedList.forEach { saved ->
                    vm.upsert(saved)
                    FirestoreSyncManager.syncEntriesToCloud(context, saved)
                    if (remindersEnabled) {
                        AlarmScheduler.scheduleReminder(context, saved, reminderLeadMinutes, is24Hour)
                    }
                }
                coroutineScope.launch {
                    TimetableWidget.refreshAll(context)
                }
                dialogEntry = null
            },
            onDelete = {
                vm.delete(entry.id)
                FirestoreSyncManager.deleteEntryFromCloud(entry.id)
                AlarmScheduler.cancelReminder(context, entry.id)
                dialogEntry = null
                coroutineScope.launch {
                    TimetableWidget.refreshAll(context)
                    val result = snackbarHostState.showSnackbar(
                        message = "Deleted ${entry.subject}",
                        actionLabel = "UNDO",
                        duration = SnackbarDuration.Short
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        vm.upsert(entry)
                        FirestoreSyncManager.syncEntriesToCloud(context, entry)
                        if (remindersEnabled) {
                            AlarmScheduler.scheduleReminder(context, entry, reminderLeadMinutes, is24Hour)
                        }
                        TimetableWidget.refreshAll(context)
                    }
                }
            },
            onDismiss = { dialogEntry = null }
        )
    }
}

/** Background wallpaper renderer */
@Composable
fun WallpaperImage(selectedWallpaper: String) {
    if (selectedWallpaper.startsWith("builtin:")) {
        val index = selectedWallpaper.removePrefix("builtin:").toIntOrNull() ?: 0
        val resId = builtinWallpapers.getOrNull(index)?.first ?: builtinWallpapers[0].first
        Image(
            painter = painterResource(id = resId),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    } else {
        val painter: Painter = rememberAsyncImagePainter(model = Uri.parse(selectedWallpaper))
        Image(
            painter = painter,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}
