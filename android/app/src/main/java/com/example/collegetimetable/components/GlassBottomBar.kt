package com.example.collegetimetable.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.collegetimetable.OrbitMonoFamily
import com.example.collegetimetable.OrbitLine
import com.example.collegetimetable.OrbitMuted
import com.example.collegetimetable.OrbitSurfaceTop
import dev.chrisbanes.haze.HazeState

enum class NavigationDestination(val label: String, val icon: ImageVector) {
    TODAY("CMD", Icons.Default.Today),
    WEEK("MATRIX", Icons.Default.GridView),
    ATTENDANCE("BUNKS", Icons.Default.CheckCircle),
    EXAMS("EXAMS", Icons.AutoMirrored.Filled.Assignment),
    SETTINGS("SYS", Icons.Default.Settings)
}

@Composable
fun GlassBottomBar(
    currentDestination: NavigationDestination,
    hazeState: HazeState,
    accentColor: Color,
    onDestinationSelected: (NavigationDestination) -> Unit
) {
    val haptic = LocalHapticFeedback.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(OrbitSurfaceTop.copy(alpha = 0.96f))
    ) {
        HorizontalDivider(color = OrbitLine, thickness = 1.dp)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            NavigationDestination.entries.forEach { destination ->
                val isSelected = currentDestination == destination

                val tintColor by animateColorAsState(
                    targetValue = if (isSelected) accentColor else OrbitMuted,
                    label = "nav_item_tint"
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) accentColor.copy(alpha = 0.12f) else Color.Transparent)
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDestinationSelected(destination)
                        }
                        .padding(vertical = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(24.dp)
                            .height(2.5.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (isSelected) accentColor else Color.Transparent)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Icon(
                        imageVector = destination.icon,
                        contentDescription = destination.label,
                        tint = tintColor,
                        modifier = Modifier.size(19.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = destination.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = OrbitMonoFamily,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) accentColor else OrbitMuted
                    )
                }
            }
        }
    }
}
