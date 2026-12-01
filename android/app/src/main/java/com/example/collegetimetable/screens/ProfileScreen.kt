package com.example.collegetimetable.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.collegetimetable.AttendanceRecord
import com.example.collegetimetable.AuthManager
import com.example.collegetimetable.ClassEntry
import com.example.collegetimetable.ExamEntry
import com.example.collegetimetable.FirestoreSyncManager
import com.example.collegetimetable.GlassErrorColor
import com.example.collegetimetable.GlassPanel
import com.example.collegetimetable.OrbitForeground
import com.example.collegetimetable.OrbitSurfaceTop
import com.example.collegetimetable.TimetableExporter
import com.example.collegetimetable.UserProfile
import com.example.collegetimetable.parseDriveImageLink
import dev.chrisbanes.haze.HazeState

@Composable
fun ProfileScreen(
    userProfile: UserProfile,
    entries: List<ClassEntry>,
    attendance: Map<String, AttendanceRecord>,
    exams: List<ExamEntry>,
    accentColor: Color,
    hazeState: HazeState,
    onBack: () -> Unit,
    onOpenAuthClicked: () -> Unit
) {
    val context = LocalContext.current
    val currentUser = AuthManager.currentUser

    val fallbackName = currentUser?.displayName?.takeIf { it.isNotBlank() }
        ?: currentUser?.email?.substringBefore("@")?.takeIf { it.isNotBlank() }
        ?: "Student"

    var profileName by remember(userProfile.displayName, currentUser?.uid) {
        mutableStateOf(userProfile.displayName.ifBlank { fallbackName })
    }
    var driveUrl by remember(userProfile.profileDriveUrl, currentUser?.uid) {
        mutableStateOf(userProfile.profileDriveUrl)
    }
    var failedImageUrl by remember { mutableStateOf("") }
    var isSavingName by remember { mutableStateOf(false) }
    var isSavingPhoto by remember { mutableStateOf(false) }
    var isExporting by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(userProfile.displayName, userProfile.profileDriveUrl, userProfile.profileImageUrl) {
        if (userProfile.displayName.isNotBlank()) {
            profileName = userProfile.displayName
        }
        driveUrl = userProfile.profileDriveUrl
        failedImageUrl = ""
    }

    val displayName = profileName.trim().ifBlank { fallbackName }
    val avatarInitial = displayName.firstOrNull()?.uppercaseChar()?.toString() ?: "S"
    val candidateImageUrl = when {
        userProfile.profileImageUrl.isNotBlank() && failedImageUrl != userProfile.profileImageUrl ->
            userProfile.profileImageUrl
        currentUser?.photoUrl != null && failedImageUrl != currentUser.photoUrl.toString() ->
            currentUser.photoUrl.toString()
        else -> ""
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = accentColor,
        unfocusedBorderColor = OrbitForeground.copy(alpha = 0.24f),
        focusedLabelColor = accentColor,
        unfocusedLabelColor = OrbitForeground.copy(alpha = 0.7f),
        focusedTextColor = OrbitForeground,
        unfocusedTextColor = OrbitForeground,
        cursorColor = accentColor
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Back link
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .clickable { onBack() }
                .padding(horizontal = 4.dp, vertical = 6.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = OrbitForeground.copy(alpha = 0.85f),
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "Back",
                style = MaterialTheme.typography.bodyMedium,
                color = OrbitForeground.copy(alpha = 0.85f),
                fontWeight = FontWeight.SemiBold
            )
        }

        // Heading
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "YOUR ACCOUNT",
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp
                )
            }
            Text(
                text = "Make it yours.",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.ExtraBold,
                color = OrbitForeground
            )
            Text(
                text = "Customize your profile and keep a copy of your Solaris data.",
                style = MaterialTheme.typography.bodySmall,
                color = OrbitForeground.copy(alpha = 0.72f)
            )
        }

        if (currentUser == null) {
            GlassPanel(
                hazeState = hazeState,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                shadowElevation = 10.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(accentColor.copy(alpha = 0.28f))
                                .border(1.dp, accentColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudSync,
                                contentDescription = null,
                                tint = OrbitForeground,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Sign in to sync your profile",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = OrbitForeground
                            )
                            Text(
                                text = "Connect your Solaris account to customize your name, photo, and cloud backup.",
                                style = MaterialTheme.typography.bodySmall,
                                color = OrbitForeground.copy(alpha = 0.72f)
                            )
                        }
                    }

                    Button(
                        onClick = onOpenAuthClicked,
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Sign In / Sync Account", fontWeight = FontWeight.Bold, color = OrbitForeground)
                    }
                }
            }
        } else {
            // Profile Preview Card
            GlassPanel(
                hazeState = hazeState,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                shadowElevation = 12.dp
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Subtle orbital ring decoration
                    Canvas(
                        modifier = Modifier
                            .matchParentSize()
                    ) {
                        val center = Offset(size.width * 0.86f, size.height * 0.24f)
                        drawCircle(
                            color = accentColor.copy(alpha = 0.16f),
                            radius = size.minDimension * 0.42f,
                            center = center,
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                        drawCircle(
                            color = OrbitForeground.copy(alpha = 0.08f),
                            radius = size.minDimension * 0.62f,
                            center = center,
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            colors = listOf(
                                                accentColor.copy(alpha = 0.65f),
                                                accentColor.copy(alpha = 0.25f)
                                            )
                                        )
                                    )
                                    .border(2.dp, accentColor.copy(alpha = 0.9f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                if (candidateImageUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = candidateImageUrl,
                                        contentDescription = "$displayName's profile photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                        onError = { failedImageUrl = candidateImageUrl }
                                    )
                                } else {
                                    Text(
                                        text = avatarInitial,
                                        style = MaterialTheme.typography.headlineMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = OrbitForeground
                                    )
                                }
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "SOLARIS PROFILE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accentColor,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.1.sp
                                )
                                Text(
                                    text = displayName,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = OrbitForeground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = currentUser.email ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OrbitForeground.copy(alpha = 0.72f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        HorizontalDivider(color = OrbitForeground.copy(alpha = 0.12f))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF4CAF50))
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "ACCOUNT ACTIVE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OrbitForeground.copy(alpha = 0.8f),
                                    letterSpacing = 1.sp
                                )
                            }
                            Text(
                                text = "PROFILE / 01",
                                style = MaterialTheme.typography.labelSmall,
                                color = OrbitForeground.copy(alpha = 0.5f),
                                letterSpacing = 1.sp
                            )
                        }
                    }
                }
            }

            // Status / Error Feedback
            statusMessage?.let { msg ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF2E7D32).copy(alpha = 0.28f))
                        .border(1.dp, Color(0xFF66BB6A).copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF81C784),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = msg,
                        style = MaterialTheme.typography.bodySmall,
                        color = OrbitForeground
                    )
                }
            }

            errorMessage?.let { err ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(GlassErrorColor.copy(alpha = 0.22f))
                        .border(1.dp, GlassErrorColor.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodySmall,
                        color = OrbitForeground
                    )
                }
            }

            // Profile Details & Photo Form Card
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
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(accentColor.copy(alpha = 0.26f))
                                .border(1.dp, accentColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = null,
                                tint = OrbitForeground,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Profile details",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = OrbitForeground
                            )
                            Text(
                                text = "Choose the name shown across Solaris.",
                                style = MaterialTheme.typography.bodySmall,
                                color = OrbitForeground.copy(alpha = 0.68f)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = profileName,
                        onValueChange = {
                            if (it.length <= 60) {
                                profileName = it
                                statusMessage = null
                                errorMessage = null
                            }
                        },
                        label = { Text("Display name") },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            val trimmed = profileName.trim()
                            if (trimmed.isEmpty()) {
                                errorMessage = "Enter a name to show on your profile."
                                statusMessage = null
                                return@Button
                            }
                            isSavingName = true
                            errorMessage = null
                            statusMessage = null
                            FirestoreSyncManager.saveUserProfile(displayName = trimmed) { err ->
                                isSavingName = false
                                if (err == null) {
                                    profileName = trimmed
                                    statusMessage = "Display name saved."
                                } else {
                                    errorMessage = "We couldn't save your display name. Please try again."
                                }
                            }
                        },
                        enabled = !isSavingName && profileName.trim().isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (isSavingName) "Saving…" else "Save name",
                            fontWeight = FontWeight.Bold,
                            color = OrbitForeground
                        )
                    }

                    HorizontalDivider(color = OrbitForeground.copy(alpha = 0.14f))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(accentColor.copy(alpha = 0.26f))
                                .border(1.dp, accentColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Image,
                                contentDescription = null,
                                tint = OrbitForeground,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Profile photo",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = OrbitForeground
                            )
                            Text(
                                text = "Use an image shared from Google Drive.",
                                style = MaterialTheme.typography.bodySmall,
                                color = OrbitForeground.copy(alpha = 0.68f)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = driveUrl,
                        onValueChange = {
                            if (it.length <= 2048) {
                                driveUrl = it
                                statusMessage = null
                                errorMessage = null
                            }
                        },
                        label = { Text("Google Drive image link") },
                        placeholder = { Text("https://drive.google.com/file/d/...", color = OrbitForeground.copy(alpha = 0.4f)) },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Default.Link,
                            contentDescription = null,
                            tint = OrbitForeground.copy(alpha = 0.65f),
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "In Google Drive, set General access to \"Anyone with the link\" and copy the file link. It is saved only to your profile in Solaris.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OrbitForeground.copy(alpha = 0.65f),
                            fontSize = 11.sp
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Signed in as",
                            style = MaterialTheme.typography.bodySmall,
                            color = OrbitForeground.copy(alpha = 0.65f)
                        )
                        Text(
                            text = currentUser.email ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = OrbitForeground
                        )
                    }

                    Button(
                        onClick = {
                            val trimmedUrl = driveUrl.trim()
                            val parsed = if (trimmedUrl.isNotEmpty()) parseDriveImageLink(trimmedUrl) else null
                            if (trimmedUrl.isNotEmpty() && parsed == null) {
                                errorMessage = "Paste a valid https://drive.google.com file link."
                                statusMessage = null
                                return@Button
                            }
                            isSavingPhoto = true
                            errorMessage = null
                            statusMessage = null
                            FirestoreSyncManager.saveUserProfile(
                                profileDriveUrl = parsed?.shareUrl ?: "",
                                profileImageUrl = parsed?.imageUrl ?: ""
                            ) { err ->
                                isSavingPhoto = false
                                if (err == null) {
                                    statusMessage = if (parsed != null) "Profile photo saved." else "Profile photo removed."
                                } else {
                                    errorMessage = "We couldn't save your profile photo. Please try again."
                                }
                            }
                        },
                        enabled = !isSavingPhoto,
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = when {
                                isSavingPhoto -> "Saving…"
                                driveUrl.trim().isNotEmpty() -> "Save profile photo"
                                else -> "Remove profile photo"
                            },
                            fontWeight = FontWeight.Bold,
                            color = OrbitForeground
                        )
                    }
                }
            }
        }

        // Save All Your Data Card (always available)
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
                    text = "Save all your data",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = OrbitForeground
                )
                Text(
                    text = "Download your profile, schedule, attendance, and exam details as a private JSON file.",
                    style = MaterialTheme.typography.bodySmall,
                    color = OrbitForeground.copy(alpha = 0.72f)
                )
                OutlinedButton(
                    onClick = {
                        isExporting = true
                        errorMessage = null
                        statusMessage = null
                        val ok = TimetableExporter.exportAllDataJson(
                            context = context,
                            userEmail = currentUser?.email,
                            displayName = displayName,
                            profile = userProfile,
                            entries = entries,
                            attendance = attendance,
                            exams = exams
                        )
                        isExporting = false
                        if (ok) {
                            statusMessage = "Your data export is ready."
                        } else {
                            errorMessage = "We couldn't export your data. Please try again."
                        }
                    },
                    enabled = !isExporting,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = null,
                        tint = OrbitForeground,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isExporting) "Preparing export…" else "Download all data",
                        fontWeight = FontWeight.Bold,
                        color = OrbitForeground
                    )
                }
            }
        }
    }
}
