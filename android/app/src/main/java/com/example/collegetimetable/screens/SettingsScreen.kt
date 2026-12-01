package com.example.collegetimetable.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Person
import androidx.fragment.app.FragmentActivity
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import com.example.collegetimetable.AuthManager
import com.example.collegetimetable.ClassEntry
import com.example.collegetimetable.GlassErrorColor
import com.example.collegetimetable.GlassPanel
import com.example.collegetimetable.OrbitForeground
import com.example.collegetimetable.OrbitSurfaceTop
import com.example.collegetimetable.GrimoireAccent
import com.example.collegetimetable.OnGlassErrorColor
import com.example.collegetimetable.OrbitLine
import com.example.collegetimetable.SecurityManager
import com.example.collegetimetable.TimetableExporter
import com.example.collegetimetable.UserProfile
import com.example.collegetimetable.builtinWallpapers
import coil.compose.AsyncImage
import dev.chrisbanes.haze.HazeState

@Composable
fun SettingsScreen(
    currentWallpaper: String,
    is24Hour: Boolean,
    weekStartsMonday: Boolean,
    remindersEnabled: Boolean,
    reminderLeadMinutes: Int,
    accentColor: Color,
    hazeState: HazeState,
    onWallpaperSelected: (String) -> Unit,
    onPickGalleryWallpaperClicked: () -> Unit,
    on24HourToggled: (Boolean) -> Unit,
    onWeekStartsMondayToggled: (Boolean) -> Unit,
    onRemindersToggled: (Boolean) -> Unit,
    onReminderLeadMinutesSelected: (Int) -> Unit,
    onOpenAuthClicked: () -> Unit,
    userProfile: UserProfile,
    onOpenProfileClicked: () -> Unit,
    entries: List<ClassEntry>,
    selectedAccentTheme: String,
    onAccentThemeSelected: (String) -> Unit,
    onImportEntries: (List<ClassEntry>) -> Unit,
    biometricLockEnabled: Boolean,
    onBiometricLockToggled: (Boolean) -> Unit,
    isResettingData: Boolean,
    onResetAllDataClicked: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    var showResetDialog by remember { mutableStateOf(false) }
    var showImportDialog by remember { mutableStateOf(false) }
    var importInput by remember { mutableStateOf("") }
    var importError by remember { mutableStateOf<String?>(null) }
    val currentUser = AuthManager.currentUser

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Section Title
        Text(
            text = "Preferences & Style",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        // Profile & Data Card
        val profileDisplayName = userProfile.displayName.ifBlank {
            currentUser?.displayName?.takeIf { it.isNotBlank() }
                ?: currentUser?.email?.substringBefore("@")?.takeIf { it.isNotBlank() }
                ?: "Solaris Profile"
        }
        val profileImage = userProfile.profileImageUrl.ifBlank {
            currentUser?.photoUrl?.toString().orEmpty()
        }
        GlassPanel(
            hazeState = hazeState,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            shadowElevation = 10.dp,
            onClick = onOpenProfileClicked
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.3f))
                        .border(1.5.dp, accentColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (profileImage.isNotBlank()) {
                        AsyncImage(
                            model = profileImage,
                            contentDescription = "Profile photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else if (currentUser != null) {
                        Text(
                            text = profileDisplayName.firstOrNull()?.uppercaseChar()?.toString() ?: "S",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = OrbitForeground
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = OrbitForeground,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = profileDisplayName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (currentUser != null) "Edit name, Drive photo & JSON export" else "View profile & export your data",
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 11.sp,
                        color = OrbitForeground.copy(alpha = 0.75f)
                    )
                }
            }
        }

        // Cloud Sync & Account Card
        GlassPanel(
            hazeState = hazeState,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            shadowElevation = 10.dp,
            onClick = onOpenAuthClicked
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.3f))
                        .border(1.dp, accentColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CloudSync,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Cloud Sync & Web Account ☁️",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (currentUser != null) "Synced as ${currentUser.email} ⚡" else "Tap to sign in & sync with Web website",
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 11.sp,
                        color = if (currentUser != null) accentColor else OrbitForeground.copy(alpha = 0.75f)
                    )
                }
            }
        }

        // Class Alarms & Reminders Card
        GlassPanel(
            hazeState = hazeState,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            shadowElevation = 10.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(accentColor.copy(alpha = 0.3f))
                                .border(1.dp, accentColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Class Alarms ⚡",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (remindersEnabled) "Reminders active before lectures" else "Alarms disabled",
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = OrbitForeground.copy(alpha = 0.75f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Switch(
                        checked = remindersEnabled,
                        onCheckedChange = onRemindersToggled,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = OrbitForeground,
                            checkedTrackColor = accentColor,
                            uncheckedThumbColor = OrbitForeground.copy(alpha = 0.6f),
                            uncheckedTrackColor = OrbitForeground.copy(alpha = 0.2f)
                        )
                    )
                }

                if (remindersEnabled) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Reminder Lead Time",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = OrbitForeground.copy(alpha = 0.85f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(5 to "5 mins", 10 to "10 mins", 15 to "15 mins", 30 to "30 mins").forEach { (mins, label) ->
                            val isSelected = reminderLeadMinutes == mins
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (isSelected) accentColor else OrbitForeground.copy(alpha = 0.12f))
                                    .border(
                                        width = 1.dp,
                                        color = if (isSelected) OrbitForeground else OrbitForeground.copy(alpha = 0.2f),
                                        shape = CircleShape
                                    )
                                    .clickable { onReminderLeadMinutesSelected(mins) }
                                    .padding(horizontal = 14.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = "$label before",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = OrbitForeground
                                )
                            }
                        }
                    }
                }
            }
        }

        // Wallpaper Card
        GlassPanel(
            hazeState = hazeState,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            shadowElevation = 10.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.3f))
                            .border(1.dp, accentColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Background Wallpaper",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Select built-in theme or gallery photo",
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp,
                            color = OrbitForeground.copy(alpha = 0.75f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    builtinWallpapers.forEachIndexed { index, (resId, name) ->
                        val isSelected = currentWallpaper == "builtin:$index"

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .width(84.dp)
                                .clickable { onWallpaperSelected("builtin:$index") }
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .border(
                                        width = if (isSelected) 3.dp else 1.dp,
                                        color = if (isSelected) accentColor else OrbitForeground.copy(alpha = 0.3f),
                                        shape = RoundedCornerShape(18.dp)
                                    )
                            ) {
                                Image(
                                    painter = painterResource(id = resId),
                                    contentDescription = name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = name,
                                style = MaterialTheme.typography.bodySmall,
                                fontSize = 10.sp,
                                maxLines = 1,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(OrbitForeground.copy(alpha = 0.12f))
                        .border(1.dp, OrbitForeground.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                        .clickable(onClick = onPickGalleryWallpaperClicked)
                        .padding(14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.PhotoLibrary,
                            contentDescription = "Gallery",
                            tint = accentColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Choose Photo from Gallery",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = OrbitForeground
                        )
                    }
                }
            }
        }

        // Time Format Card
        GlassPanel(
            hazeState = hazeState,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            shadowElevation = 10.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.3f))
                            .border(1.dp, accentColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "24-Hour Format",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (is24Hour) "Display times as 14:30" else "Display times as 2:30 PM",
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = OrbitForeground.copy(alpha = 0.75f)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Switch(
                    checked = is24Hour,
                    onCheckedChange = on24HourToggled,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = OrbitForeground,
                        checkedTrackColor = accentColor,
                        uncheckedThumbColor = OrbitForeground.copy(alpha = 0.6f),
                        uncheckedTrackColor = OrbitForeground.copy(alpha = 0.2f)
                    )
                )
            }
        }

        // Week Start Day Card
        GlassPanel(
            hazeState = hazeState,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            shadowElevation = 10.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.3f))
                            .border(1.dp, accentColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Start Week on Monday",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (weekStartsMonday) "Monday to Sunday" else "Sunday to Saturday",
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = OrbitForeground.copy(alpha = 0.75f)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Switch(
                    checked = weekStartsMonday,
                    onCheckedChange = onWeekStartsMondayToggled,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = OrbitForeground,
                        checkedTrackColor = accentColor,
                        uncheckedThumbColor = OrbitForeground.copy(alpha = 0.6f),
                        uncheckedTrackColor = OrbitForeground.copy(alpha = 0.2f)
                    )
                )
            }
        }

        // Synced Accent Theme Card
        GlassPanel(
            hazeState = hazeState,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            shadowElevation = 10.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Synced Accent Theme",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Synced across Solaris Web and Android.",
                    style = MaterialTheme.typography.bodySmall,
                    color = OrbitForeground.copy(alpha = 0.72f)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val options = listOf("" to OrbitForeground) + GrimoireAccent.entries.map { it.key to it.color }
                    options.forEach { (key, swatch) ->
                        val label = GrimoireAccent.fromKey(key)?.label ?: "Auto"
                        val isSelected = selectedAccentTheme == key
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(if (isSelected) swatch.copy(alpha = 0.22f) else OrbitForeground.copy(alpha = 0.06f))
                                .border(1.dp, if (isSelected) swatch else OrbitLine, CircleShape)
                                .clickable { onAccentThemeSelected(key) }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(swatch)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = OrbitForeground
                            )
                        }
                    }
                }
            }
        }

        // Timetable Share & Import Card
        GlassPanel(
            hazeState = hazeState,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            shadowElevation = 10.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Timetable Share & Import",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Copy a share code for classmates or import a timetable from JSON / code.",
                    style = MaterialTheme.typography.bodySmall,
                    color = OrbitForeground.copy(alpha = 0.72f)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(accentColor.copy(alpha = 0.22f))
                            .border(1.dp, accentColor.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                            .clickable {
                                val code = TimetableExporter.exportShareCode(entries)
                                clipboard.setText(AnnotatedString(code))
                                Toast.makeText(context, "Share code copied!", Toast.LENGTH_SHORT).show()
                            }
                            .padding(vertical = 10.dp)
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = null, tint = accentColor, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy Code", style = MaterialTheme.typography.labelSmall, color = OrbitForeground)
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(OrbitForeground.copy(alpha = 0.08f))
                            .border(1.dp, OrbitLine, RoundedCornerShape(14.dp))
                            .clickable {
                                importInput = ""
                                importError = null
                                showImportDialog = true
                            }
                            .padding(vertical = 10.dp)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, tint = OrbitForeground, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Import", style = MaterialTheme.typography.labelSmall, color = OrbitForeground)
                    }
                }
            }
        }

        // Biometric App Lock Card (PhonePe-style)
        val biometricAvailable = remember { SecurityManager.isBiometricAvailable(context) }
        GlassPanel(
            hazeState = hazeState,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            shadowElevation = 10.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.25f))
                            .border(1.dp, accentColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fingerprint,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "App Biometric Lock",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = when {
                                !biometricAvailable -> "Set up fingerprint or screen lock in phone settings"
                                biometricLockEnabled -> "Locks Solaris on launch & background"
                                else -> "Require fingerprint, face, or PIN to open"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 11.sp,
                            color = OrbitForeground.copy(alpha = 0.75f)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Switch(
                    checked = biometricLockEnabled,
                    enabled = biometricAvailable,
                    onCheckedChange = { wantEnable ->
                        if (!wantEnable) {
                            onBiometricLockToggled(false)
                        } else {
                            val activity = context as? FragmentActivity
                            if (activity != null) {
                                SecurityManager.promptBiometricUnlock(
                                    activity = activity,
                                    title = "Enable Solaris Lock",
                                    subtitle = "Verify your fingerprint or screen lock to turn on App Lock",
                                    onSuccess = { onBiometricLockToggled(true) },
                                    onError = { err ->
                                        Toast.makeText(context, err, Toast.LENGTH_SHORT).show()
                                    }
                                )
                            }
                        }
                    },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = OrbitForeground,
                        checkedTrackColor = accentColor,
                        uncheckedThumbColor = OrbitForeground.copy(alpha = 0.6f),
                        uncheckedTrackColor = OrbitForeground.copy(alpha = 0.2f)
                    )
                )
            }
        }

        // Open Solaris Web Companion Card
        GlassPanel(
            hazeState = hazeState,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            shadowElevation = 10.dp,
            onClick = {
                runCatching {
                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://chronos-monarch.cv/")))
                }
            }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.25f))
                        .border(1.dp, accentColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.OpenInNew,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Open Solaris Web",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "https://chronos-monarch.cv/",
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 11.sp,
                        color = accentColor
                    )
                }
            }
        }

        // Reset All App Data Card (Red Danger Zone)
        GlassPanel(
            hazeState = hazeState,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp),
            shadowElevation = 10.dp,
            glassColor = GlassErrorColor,
            glassAlphaTop = 0.25f,
            glassAlphaBottom = 0.12f,
            onClick = { if (!isResettingData) showResetDialog = true }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(GlassErrorColor.copy(alpha = 0.3f))
                        .border(1.dp, GlassErrorColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteForever,
                        contentDescription = null,
                        tint = OnGlassErrorColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Reset All App Data ⚠️",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = OnGlassErrorColor
                    )
                    Text(
                        text = if (currentUser != null) "Clear this device and your signed-in Firestore data" else "Clear all timetable data stored on this device",
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 11.sp,
                        color = OrbitForeground.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }

    // Confirmation Alert Dialog
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            containerColor = OrbitSurfaceTop,
            title = {
                Text(
                    text = "Reset Everything? ⚠️",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = OrbitForeground
                )
            },
            text = {
                Text(
                    text = if (currentUser != null) {
                        "This permanently deletes your classes, attendance, exams, and profile details from Firestore for ${currentUser.email}, then clears app settings on this device. Your sign-in remains active."
                    } else {
                        "This clears classes, attendance, exams, and app settings stored on this device. Sign in to also clear your Firestore data."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = OrbitForeground.copy(alpha = 0.85f)
                )
            },
            confirmButton = {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(GlassErrorColor)
                        .clickable(enabled = !isResettingData) {
                            showResetDialog = false
                            onResetAllDataClicked()
                        }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = if (isResettingData) "Clearing data…" else "Reset Everything ⚠️",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = OrbitForeground
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }, enabled = !isResettingData) {
                    Text("Cancel", color = OrbitForeground.copy(alpha = 0.7f))
                }
            }
        )
    }

    if (showImportDialog) {
        AlertDialog(
            onDismissRequest = { showImportDialog = false },
            containerColor = OrbitSurfaceTop,
            title = {
                Text(
                    text = "Import Timetable",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = OrbitForeground
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Paste a GRIMOIRE1:... share code or exported schedule JSON.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OrbitForeground.copy(alpha = 0.75f)
                    )
                    OutlinedTextField(
                        value = importInput,
                        onValueChange = {
                            importInput = it
                            importError = null
                        },
                        label = { Text("Share code or JSON") },
                        maxLines = 5,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = accentColor,
                            unfocusedBorderColor = OrbitForeground.copy(alpha = 0.24f),
                            focusedTextColor = OrbitForeground,
                            unfocusedTextColor = OrbitForeground
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    importError?.let { err ->
                        Text(err, style = MaterialTheme.typography.bodySmall, color = GlassErrorColor)
                    }
                }
            },
            confirmButton = {
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(accentColor)
                        .clickable {
                            val parsed = runCatching { TimetableExporter.importFromCodeOrJson(importInput) }.getOrNull()
                            if (parsed.isNullOrEmpty()) {
                                importError = "Could not find any valid classes in that code or JSON."
                            } else {
                                onImportEntries(parsed)
                                showImportDialog = false
                                Toast.makeText(context, "Imported ${parsed.size} classes!", Toast.LENGTH_SHORT).show()
                            }
                        }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text("Import", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = Color(0xFFFFFDF9))
                }
            },
            dismissButton = {
                TextButton(onClick = { showImportDialog = false }) {
                    Text("Cancel", color = OrbitForeground.copy(alpha = 0.7f))
                }
            }
        )
    }
}
