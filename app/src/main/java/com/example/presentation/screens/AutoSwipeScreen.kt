package com.example.presentation.screens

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
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.models.ActionType
import com.example.domain.models.AutomationMode
import com.example.domain.models.AutomationStatus
import com.example.domain.models.ClickTarget
import com.example.presentation.components.InteractiveTestCanvas
import com.example.presentation.viewmodel.AutomationViewModel

@Composable
fun AutoSwipeScreen(
    viewModel: AutomationViewModel,
    modifier: Modifier = Modifier
) {
    val interval by viewModel.clickIntervalMs.collectAsStateWithLifecycle()
    val duration by viewModel.clickDurationMs.collectAsStateWithLifecycle()
    val repetitions by viewModel.repeatCount.collectAsStateWithLifecycle()
    val isInfinite by viewModel.isInfinite.collectAsStateWithLifecycle()
    val targets by viewModel.targets.collectAsStateWithLifecycle()
    val automationStatus by viewModel.automationStatus.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("auto_swipe_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Auto Swipe & Scroll",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Automate continuous vertical or horizontal page scrolling & gestures",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Visualizer Canvas
        item {
            InteractiveTestCanvas(
                targets = targets,
                clickEvents = viewModel.clickEvents,
                onTargetMoved = { index, newX, newY ->
                    viewModel.updateTargetPosition(index, newX, newY)
                }
            )
        }

        // Direction Presets
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Quick Direction Presets", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                // Scroll Down: Swipe from (540, 1400) to (540, 500)
                                viewModel.setMode(AutomationMode.SWIPE)
                                viewModel.updateTargetPosition(0, 540f, 1400f)
                                if (targets.size > 1) {
                                    viewModel.updateTargetPosition(1, 540f, 500f)
                                } else {
                                    viewModel.addTarget(540f, 500f)
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00897B))
                        ) {
                            Icon(Icons.Default.ArrowDownward, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Scroll Down", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                // Scroll Up: Swipe from (540, 500) to (540, 1400)
                                viewModel.setMode(AutomationMode.SWIPE)
                                viewModel.updateTargetPosition(0, 540f, 500f)
                                if (targets.size > 1) {
                                    viewModel.updateTargetPosition(1, 540f, 1400f)
                                } else {
                                    viewModel.addTarget(540f, 1400f)
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0288D1))
                        ) {
                            Icon(Icons.Default.ArrowUpward, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Scroll Up", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                // Swipe Left: from (850, 900) to (200, 900)
                                viewModel.setMode(AutomationMode.SWIPE)
                                viewModel.updateTargetPosition(0, 850f, 900f)
                                if (targets.size > 1) {
                                    viewModel.updateTargetPosition(1, 200f, 900f)
                                } else {
                                    viewModel.addTarget(200f, 900f)
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8E24AA))
                        ) {
                            Icon(Icons.Default.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Swipe Left", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Swipe Duration Slider
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Swipe Speed / Duration", fontWeight = FontWeight.Bold)
                        Text("${duration * 2} ms", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                    Slider(
                        value = duration.toFloat(),
                        onValueChange = { viewModel.setClickDuration(it.toLong()) },
                        valueRange = 50f..1000f
                    )
                }
            }
        }

        // Interval between Swipes
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Delay Between Swipes", fontWeight = FontWeight.Bold)
                        Text("${interval} ms", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                    }
                    Slider(
                        value = interval.toFloat(),
                        onValueChange = { viewModel.setClickInterval(it.toLong()) },
                        valueRange = 100f..3000f
                    )
                }
            }
        }

        // Play Controls
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = {
                        viewModel.setMode(AutomationMode.SWIPE)
                        if (automationStatus is AutomationStatus.Running) {
                            viewModel.stopAutomation()
                        } else {
                            viewModel.startInAppSimulation()
                        }
                    },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (automationStatus is AutomationStatus.Running) Color(0xFFFF5252) else MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(if (automationStatus is AutomationStatus.Running) Icons.Default.Stop else Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (automationStatus is AutomationStatus.Running) "Stop Test" else "Test In-App", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = {
                        viewModel.setMode(AutomationMode.SWIPE)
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

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
