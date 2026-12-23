package com.example.collegetimetable.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Today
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.collegetimetable.FusionCyan
import com.example.collegetimetable.GlassPanel
import dev.chrisbanes.haze.HazeState

enum class NavigationDestination(val label: String, val icon: ImageVector) {
    TODAY("CMD", Icons.Default.Today),
    WEEK("MATRIX", Icons.Default.GridView),
    ATTENDANCE("BUNKS", Icons.Default.CheckCircle),
    EXAMS("EXAMS", Icons.Default.Assignment),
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
    val activeAccent = if (accentColor == Color(0xFFE0B0FF)) FusionCyan else accentColor

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        GlassPanel(
            hazeState = hazeState,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            shadowElevation = 18.dp,
            glassColor = Color(0xFF090D16),
            glassAlphaTop = 0.96f,
            glassAlphaBottom = 0.94f,
            borderAlphaTop = 0.30f,
            borderAlphaBottom = 0.12f
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                NavigationDestination.entries.forEach { destination ->
                    val isSelected = currentDestination == destination

                    val itemBg by animateColorAsState(
                        targetValue = if (isSelected) activeAccent.copy(alpha = 0.18f) else Color.Transparent,
                        label = "nav_item_bg"
                    )

                    val itemBorder by animateColorAsState(
                        targetValue = if (isSelected) activeAccent else Color.Transparent,
                        label = "nav_item_border"
                    )

                    val itemShape = RoundedCornerShape(8.dp)

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .clip(itemShape)
                            .background(itemBg)
                            .border(1.dp, itemBorder, itemShape)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onDestinationSelected(destination)
                            }
                            .padding(
                                horizontal = if (isSelected) 11.dp else 9.dp,
                                vertical = 8.dp
                            )
                    ) {
                        Icon(
                            imageVector = destination.icon,
                            contentDescription = destination.label,
                            tint = if (isSelected) activeAccent else Color.White.copy(alpha = 0.62f),
                            modifier = Modifier.size(18.dp)
                        )

                        if (isSelected) {
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = destination.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontFamily = FontFamily.Monospace,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = activeAccent
                            )
                        }
                    }
                }
            }
        }
    }
}
