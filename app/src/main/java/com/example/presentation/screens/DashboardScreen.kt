package com.example.presentation.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Gesture
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistAddCheck
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.models.AutomationMode
import com.example.domain.models.AutomationStatus
import com.example.presentation.components.PermissionBanner
import com.example.presentation.viewmodel.AutomationViewModel

@Composable
fun DashboardScreen(
    viewModel: AutomationViewModel,
    onNavigateToMode: (AutomationMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val accessibilityGranted by viewModel.accessibilityGranted.collectAsStateWithLifecycle()
    val overlayGranted by viewModel.overlayGranted.collectAsStateWithLifecycle()
    val automationStatus by viewModel.automationStatus.collectAsStateWithLifecycle()
    val automationStats by viewModel.automationStats.collectAsStateWithLifecycle()
    val savedProfiles by viewModel.savedProfiles.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.refreshPermissions()
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("dashboard_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // App Hero Branding Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF0D1E3A),
                                    Color(0xFF0F3227)
                                )
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .background(Color(0xFF00E676), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.TouchApp,
                                        contentDescription = "Logo",
                                        tint = Color(0xFF00391A),
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column {
                                    Text(
                                        text = "Auto Tap Pro",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Professional Automation Engine",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF69F0AE)
                                    )
                                }
                            }

                            // Active Status Chip
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = when (automationStatus) {
                                    is AutomationStatus.Running -> Color(0xFF00E676).copy(alpha = 0.2f)
                                    is AutomationStatus.Paused -> Color(0xFFFFB300).copy(alpha = 0.2f)
                                    else -> Color(0xFF263238)
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(
                                                color = when (automationStatus) {
                                                    is AutomationStatus.Running -> Color(0xFF00E676)
                                                    is AutomationStatus.Paused -> Color(0xFFFFB300)
                                                    else -> Color(0xFF78909C)
                                                },
                                                shape = CircleShape
                                            )
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = when (automationStatus) {
                                            is AutomationStatus.Running -> "RUNNING"
                                            is AutomationStatus.Paused -> "PAUSED"
                                            else -> "IDLE"
                                        },
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = when (automationStatus) {
                                            is AutomationStatus.Running -> Color(0xFF00E676)
                                            is AutomationStatus.Paused -> Color(0xFFFFB300)
                                            else -> Color(0xFFB0BEC5)
                                        }
                                    )
                                }
                            }
                        }

                        // Live Metrics Bar
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFF081220), RoundedCornerShape(14.dp))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            MetricItem("Clicks", "${automationStats.currentClicks}")
                            MetricItem("CPS", "%.1f".format(automationStats.clicksPerSecond))
                            MetricItem("Elapsed", formatElapsed(automationStats.elapsedTimeMs))
                        }
                    }
                }
            }
        }

        // Permission Card
        item {
            PermissionBanner(
                accessibilityGranted = accessibilityGranted,
                overlayGranted = overlayGranted,
                onRefresh = { viewModel.refreshPermissions() }
            )
        }

        // Quick Floating Controls Start / Stop Banner
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Floating Overlay Controller",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Access start/pause controls & target markers anywhere on screen",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = {
                            viewModel.refreshPermissions()
                            viewModel.launchFloatingOverlay()
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("launch_floating_overlay_button")
                    ) {
                        Icon(Icons.Default.Layers, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Show Bar", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Automation Modes Header
        item {
            Text(
                text = "Automation Modes",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // Mode Selection Cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ModeCard(
                    title = "Single Target Clicker",
                    description = "Automate repeated high-speed taps at a single point with precision interval and duration.",
                    icon = Icons.Default.RadioButtonChecked,
                    accentColor = Color(0xFF00E676),
                    onClick = { onNavigateToMode(AutomationMode.SINGLE) }
                )
                ModeCard(
                    title = "Multi Target Sequencer",
                    description = "Execute an ordered sequence of numbered target pins with per-target delay configuration.",
                    icon = Icons.Default.PlaylistAddCheck,
                    accentColor = Color(0xFF00E5FF),
                    onClick = { onNavigateToMode(AutomationMode.MULTI) }
                )
                ModeCard(
                    title = "Auto Swipe & Scroll",
                    description = "Smooth automatic scrolling and swipe gestures with customizable direction and duration.",
                    icon = Icons.Default.Gesture,
                    accentColor = Color(0xFFFF4081),
                    onClick = { onNavigateToMode(AutomationMode.SWIPE) }
                )
                ModeCard(
                    title = "Long Press Automation",
                    description = "Execute sustained continuous touch presses at any chosen position.",
                    icon = Icons.Default.TouchApp,
                    accentColor = Color(0xFFFFD54F),
                    onClick = { onNavigateToMode(AutomationMode.LONG_PRESS) }
                )
            }
        }

        // Saved Profiles Section
        if (savedProfiles.isNotEmpty()) {
            item {
                Text(
                    text = "Saved Profiles",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(savedProfiles) { profile ->
                        Card(
                            modifier = Modifier
                                .width(220.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    viewModel.loadProfile(profile)
                                    val mode = try {
                                        AutomationMode.valueOf(profile.mode)
                                    } catch (e: Exception) {
                                        AutomationMode.SINGLE
                                    }
                                    onNavigateToMode(mode)
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = profile.profileName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                    IconButton(
                                        onClick = { viewModel.deleteProfile(profile) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Delete",
                                            tint = Color(0xFFFF5252),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Mode: ${profile.mode}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color(0xFF64B5F6)
                                )
                                Text(
                                    text = "Interval: ${profile.clickInterval}ms | ${if (profile.infiniteMode) "Infinite" else "${profile.repeatCount}x"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun MetricItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF90A4AE)
        )
    }
}

@Composable
private fun ModeCard(
    title: String,
    description: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(accentColor.copy(alpha = 0.15f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun formatElapsed(ms: Long): String {
    val sec = (ms / 1000) % 60
    val min = (ms / (1000 * 60)) % 60
    return "%02d:%02d".format(min, sec)
}
