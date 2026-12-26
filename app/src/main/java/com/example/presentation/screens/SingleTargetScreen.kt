package com.example.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.models.AutomationMode
import com.example.domain.models.AutomationStatus
import com.example.presentation.components.InteractiveTestCanvas
import com.example.presentation.viewmodel.AutomationViewModel

@Composable
fun SingleTargetScreen(
    viewModel: AutomationViewModel,
    modifier: Modifier = Modifier
) {
    val interval by viewModel.clickIntervalMs.collectAsStateWithLifecycle()
    val duration by viewModel.clickDurationMs.collectAsStateWithLifecycle()
    val repetitions by viewModel.repeatCount.collectAsStateWithLifecycle()
    val isInfinite by viewModel.isInfinite.collectAsStateWithLifecycle()
    val randomInterval by viewModel.randomInterval.collectAsStateWithLifecycle()
    val randomRadius by viewModel.randomRadiusPx.collectAsStateWithLifecycle()
    val startDelay by viewModel.startDelaySeconds.collectAsStateWithLifecycle()
    val autoStopMinutes by viewModel.autoStopMinutes.collectAsStateWithLifecycle()
    val speedMultiplier by viewModel.speedMultiplier.collectAsStateWithLifecycle()
    val targets by viewModel.targets.collectAsStateWithLifecycle()
    val automationStatus by viewModel.automationStatus.collectAsStateWithLifecycle()
    val automationStats by viewModel.automationStats.collectAsStateWithLifecycle()

    var showSaveDialog by remember { mutableStateOf(false) }
    var profileNameInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("single_target_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Single Target Clicker",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Precision high-speed taps at a single coordinate",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Interactive Live Preview Canvas
        item {
            InteractiveTestCanvas(
                targets = targets,
                clickEvents = viewModel.clickEvents,
                onTargetMoved = { _, newX, newY ->
                    viewModel.updateTargetPosition(0, newX, newY)
                }
            )
        }

        // Live stats during test execution
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${automationStats.currentClicks}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00E676)
                        )
                        Text("Clicks Done", style = MaterialTheme.typography.labelSmall)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "%.1f".format(automationStats.clicksPerSecond),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF00E5FF)
                        )
                        Text("Clicks/Sec", style = MaterialTheme.typography.labelSmall)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = when (automationStatus) {
                                is AutomationStatus.Running -> "RUNNING"
                                is AutomationStatus.Paused -> "PAUSED"
                                is AutomationStatus.Countdown -> "WAIT ${automationStatus}"
                                else -> "IDLE"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = when (automationStatus) {
                                is AutomationStatus.Running -> Color(0xFF00E676)
                                is AutomationStatus.Paused -> Color(0xFFFFB300)
                                else -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                        Text("Status", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        // Click Interval Setting
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Click Interval", fontWeight = FontWeight.Bold)
                        Text("${interval} ms", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                    Slider(
                        value = interval.toFloat(),
                        onValueChange = { viewModel.setClickInterval(it.toLong()) },
                        valueRange = 10f..2000f,
                        steps = 199
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(20L, 50L, 100L, 250L, 500L, 1000L).forEach { preset ->
                            OutlinedButton(
                                onClick = { viewModel.setClickInterval(preset) },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(2.dp),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text("${preset}m", fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }

        // Click Duration Setting
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Touch Down Duration", fontWeight = FontWeight.Bold)
                        Text("${duration} ms", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                    }
                    Slider(
                        value = duration.toFloat(),
                        onValueChange = { viewModel.setClickDuration(it.toLong()) },
                        valueRange = 10f..1000f,
                        steps = 99
                    )
                }
            }
        }

        // Repetition and Infinite Mode
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Infinite Clicking Mode", fontWeight = FontWeight.Bold)
                            Text("Run indefinitely until manually stopped", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = isInfinite,
                            onCheckedChange = { viewModel.setInfinite(it) }
                        )
                    }

                    if (!isInfinite) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Max Click Count", fontWeight = FontWeight.Medium)
                            Text("$repetitions clicks", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Slider(
                            value = repetitions.toFloat(),
                            onValueChange = { viewModel.setRepeatCount(it.toInt()) },
                            valueRange = 1f..1000f,
                            steps = 99
                        )
                    }
                }
            }
        }

        // Advanced Settings: Random Interval, Radius, Delay, Timer
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Advanced Automation Options", fontWeight = FontWeight.Bold)

                    // Random Interval Jitter
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Randomized Interval", fontWeight = FontWeight.Medium)
                            Text("Adds ±25% natural timing jitter", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = randomInterval,
                            onCheckedChange = { viewModel.setRandomInterval(it) }
                        )
                    }

                    // Random Coordinate Radius
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Random Tap Area Radius", fontWeight = FontWeight.Medium)
                            Text("${randomRadius} px", fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = randomRadius.toFloat(),
                            onValueChange = { viewModel.setRandomRadius(it.toInt()) },
                            valueRange = 0f..100f
                        )
                    }

                    // Start Delay
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Initial Start Countdown", fontWeight = FontWeight.Medium)
                            Text("${startDelay}s delay", fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = startDelay.toFloat(),
                            onValueChange = { viewModel.setStartDelay(it.toInt()) },
                            valueRange = 0f..10f,
                            steps = 9
                        )
                    }
                }
            }
        }

        // Primary Action Controls (Floating Overlay & Test Canvas)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // In-App Simulation Play / Stop
                if (automationStatus is AutomationStatus.Running) {
                    Button(
                        onClick = { viewModel.pauseAutomation() },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFB300))
                    ) {
                        Icon(Icons.Default.Pause, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pause Test", fontWeight = FontWeight.Bold)
                    }
                } else if (automationStatus is AutomationStatus.Paused) {
                    Button(
                        onClick = { viewModel.resumeAutomation() },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E676))
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Resume Test", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Button(
                        onClick = {
                            viewModel.setMode(AutomationMode.SINGLE)
                            viewModel.startInAppSimulation()
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Test In-App", fontWeight = FontWeight.Bold)
                    }
                }

                if (automationStatus is AutomationStatus.Running || automationStatus is AutomationStatus.Paused) {
                    Button(
                        onClick = { viewModel.stopAutomation() },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5252))
                    ) {
                        Icon(Icons.Default.Stop, contentDescription = null)
                    }
                }

                // Launch System Floating Bar
                Button(
                    onClick = {
                        viewModel.setMode(AutomationMode.SINGLE)
                        viewModel.refreshPermissions()
                        viewModel.launchFloatingOverlay()
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0288D1))
                ) {
                    Icon(Icons.Default.Layers, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Floating Bar", fontWeight = FontWeight.Bold)
                }
            }
        }

        // Save Profile Button
        item {
            OutlinedButton(
                onClick = { showSaveDialog = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.BookmarkAdd, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Save As Profile")
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    if (showSaveDialog) {
        AlertDialog(
            onDismissRequest = { showSaveDialog = false },
            title = { Text("Save Profile") },
            text = {
                OutlinedTextField(
                    value = profileNameInput,
                    onValueChange = { profileNameInput = it },
                    label = { Text("Profile Name") },
                    placeholder = { Text("e.g. Fast Clicker 50ms") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (profileNameInput.isNotBlank()) {
                            viewModel.saveCurrentProfile(profileNameInput)
                            showSaveDialog = false
                            profileNameInput = ""
                        }
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSaveDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
