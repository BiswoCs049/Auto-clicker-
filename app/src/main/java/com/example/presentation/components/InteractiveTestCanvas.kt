package com.example.presentation.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.models.ActionType
import com.example.domain.models.ClickTarget
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch

private data class RippleEffect(
    val id: Long,
    val x: Float,
    val y: Float,
    val color: Color,
    val radius: Animatable<Float, *> = Animatable(0f),
    val alpha: Animatable<Float, *> = Animatable(1f)
)

@Composable
fun InteractiveTestCanvas(
    targets: List<ClickTarget>,
    clickEvents: SharedFlow<ClickTarget>? = null,
    isRecording: Boolean = false,
    onTargetMoved: ((Int, Float, Float) -> Unit)? = null,
    onCanvasActionRecorded: ((ActionType, Float, Float, Float, Float, Long) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val ripples = remember { mutableStateListOf<RippleEffect>() }

    // Listen to engine click events to produce visual tap ripples on the canvas
    LaunchedEffect(clickEvents) {
        clickEvents?.collect { target ->
            val ripple = RippleEffect(
                id = System.nanoTime(),
                x = target.x,
                y = target.y,
                color = when (target.type) {
                    ActionType.SWIPE -> Color(0xFF00E5FF)
                    ActionType.LONG_PRESS -> Color(0xFFFFD54F)
                    ActionType.TAP -> Color(0xFF00E676)
                }
            )
            ripples.add(ripple)
            coroutineScope.launch {
                launch { ripple.radius.animateTo(80f, tween(350)) }
                launch { ripple.alpha.animateTo(0f, tween(350)) }
                ripples.remove(ripple)
            }
        }
    }

    var dragStart by remember { mutableStateOf<Offset?>(null) }
    var dragStartTime by remember { mutableStateOf(0L) }
    var activeDraggedTargetIndex by remember { mutableStateOf<Int?>(null) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(280.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF0B1424))
            .pointerInput(isRecording, targets) {
                if (isRecording) {
                    // Macro Recording gestures
                    detectDragGestures(
                        onDragStart = { offset ->
                            dragStart = offset
                            dragStartTime = System.currentTimeMillis()
                        },
                        onDragEnd = {
                            val start = dragStart
                            if (start != null) {
                                val duration = (System.currentTimeMillis() - dragStartTime).coerceAtLeast(50L)
                                onCanvasActionRecorded?.invoke(ActionType.SWIPE, start.x, start.y, start.x, start.y, duration)
                            }
                            dragStart = null
                        },
                        onDragCancel = { dragStart = null },
                        onDrag = { change, dragAmount ->
                            change.consume()
                        }
                    )
                } else {
                    // Moving target markers on the canvas
                    detectDragGestures(
                        onDragStart = { offset ->
                            // Find nearest target within 60px
                            val index = targets.indexOfFirst {
                                val dx = it.x - offset.x
                                val dy = it.y - offset.y
                                (dx * dx + dy * dy) < 3600f
                            }
                            activeDraggedTargetIndex = if (index >= 0) index else null
                        },
                        onDragEnd = { activeDraggedTargetIndex = null },
                        onDragCancel = { activeDraggedTargetIndex = null },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            activeDraggedTargetIndex?.let { idx ->
                                val target = targets[idx]
                                onTargetMoved?.invoke(idx, target.x + dragAmount.x, target.y + dragAmount.y)
                            }
                        }
                    )
                }
            }
            .pointerInput(isRecording) {
                if (isRecording) {
                    detectTapGestures(
                        onTap = { offset ->
                            onCanvasActionRecorded?.invoke(ActionType.TAP, offset.x, offset.y, offset.x, offset.y, 40L)
                            // Spawn local ripple
                            val ripple = RippleEffect(System.nanoTime(), offset.x, offset.y, Color(0xFF00E676))
                            ripples.add(ripple)
                            coroutineScope.launch {
                                launch { ripple.radius.animateTo(70f, tween(300)) }
                                launch { ripple.alpha.animateTo(0f, tween(300)) }
                                ripples.remove(ripple)
                            }
                        },
                        onLongPress = { offset ->
                            onCanvasActionRecorded?.invoke(ActionType.LONG_PRESS, offset.x, offset.y, offset.x, offset.y, 800L)
                            val ripple = RippleEffect(System.nanoTime(), offset.x, offset.y, Color(0xFFFFD54F))
                            ripples.add(ripple)
                            coroutineScope.launch {
                                launch { ripple.radius.animateTo(90f, tween(500)) }
                                launch { ripple.alpha.animateTo(0f, tween(500)) }
                                ripples.remove(ripple)
                            }
                        }
                    )
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasWidth = size.width
            val canvasHeight = size.height

            // Draw subtle high-tech grid lines
            val gridStep = 40.dp.toPx()
            var x = 0f
            while (x < canvasWidth) {
                drawLine(
                    color = Color(0xFF16233B),
                    start = Offset(x, 0f),
                    end = Offset(x, canvasHeight),
                    strokeWidth = 1f
                )
                x += gridStep
            }
            var y = 0f
            while (y < canvasHeight) {
                drawLine(
                    color = Color(0xFF16233B),
                    start = Offset(0f, y),
                    end = Offset(canvasWidth, y),
                    strokeWidth = 1f
                )
                y += gridStep
            }

            // Draw connection path for multi-target sequences
            if (targets.size > 1) {
                for (i in 0 until targets.size - 1) {
                    val p1 = Offset(targets[i].x.coerceIn(20f, canvasWidth - 20f), targets[i].y.coerceIn(20f, canvasHeight - 20f))
                    val p2 = Offset(targets[i + 1].x.coerceIn(20f, canvasWidth - 20f), targets[i + 1].y.coerceIn(20f, canvasHeight - 20f))
                    drawLine(
                        color = Color(0xFF00E5FF).copy(alpha = 0.5f),
                        start = p1,
                        end = p2,
                        strokeWidth = 3f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f),
                        cap = StrokeCap.Round
                    )
                }
            }

            // Draw target markers
            targets.forEachIndexed { index, target ->
                val cx = target.x.coerceIn(24f, canvasWidth - 24f)
                val cy = target.y.coerceIn(24f, canvasHeight - 24f)

                val markerColor = when {
                    target.type == ActionType.SWIPE && index == 1 -> Color(0xFFE91E63)
                    target.type == ActionType.LONG_PRESS -> Color(0xFFFFD54F)
                    else -> Color(0xFF00E676)
                }

                // Outer pulsing target ring
                drawCircle(
                    color = markerColor.copy(alpha = 0.25f),
                    radius = 28f,
                    center = Offset(cx, cy)
                )
                // Center solid target
                drawCircle(
                    color = markerColor,
                    radius = 18f,
                    center = Offset(cx, cy)
                )
                drawCircle(
                    color = Color.White,
                    radius = 18f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 3f)
                )
                // Crosshairs
                drawLine(
                    color = Color.White,
                    start = Offset(cx - 24f, cy),
                    end = Offset(cx + 24f, cy),
                    strokeWidth = 2f
                )
                drawLine(
                    color = Color.White,
                    start = Offset(cx, cy - 24f),
                    end = Offset(cx, cy + 24f),
                    strokeWidth = 2f
                )
            }

            // Draw active animation ripples
            ripples.forEach { ripple ->
                drawCircle(
                    color = ripple.color.copy(alpha = ripple.alpha.value.coerceIn(0f, 1f)),
                    radius = ripple.radius.value,
                    center = Offset(ripple.x.coerceIn(0f, canvasWidth), ripple.y.coerceIn(0f, canvasHeight)),
                    style = Stroke(width = 4f)
                )
            }
        }

        // Overlay canvas status label
        Text(
            text = if (isRecording) "🔴 RECORDING: Tap or drag on canvas" else "Drag target pins to reposition | Live preview",
            style = MaterialTheme.typography.labelSmall,
            color = if (isRecording) Color(0xFFFF5252) else Color(0xFF90CAF9),
            fontSize = 11.sp,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(12.dp)
        )
    }
}
