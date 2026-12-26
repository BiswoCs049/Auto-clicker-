package com.example.services

import android.annotation.SuppressLint
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.automation.engine.AutomationEngine
import com.example.domain.models.ActionType
import com.example.domain.models.AutomationConfig
import com.example.domain.models.AutomationMode
import com.example.domain.models.AutomationStatus
import com.example.domain.models.ClickTarget
import com.example.utils.AudioHapticHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class FloatingOverlayService : Service() {

    companion object {
        const val ACTION_START_OVERLAY = "com.example.action.START_OVERLAY"
        const val ACTION_STOP_OVERLAY = "com.example.action.STOP_OVERLAY"
        const val EXTRA_MODE = "extra_mode"
        const val EXTRA_INTERVAL = "extra_interval"
        const val EXTRA_DURATION = "extra_duration"
        const val EXTRA_REPEAT = "extra_repeat"
        const val EXTRA_INFINITE = "extra_infinite"
        const val EXTRA_RANDOM_INTERVAL = "extra_random_interval"
        const val EXTRA_RANDOM_RADIUS = "extra_random_radius"
        const val EXTRA_SPEED = "extra_speed"

        private const val NOTIFICATION_CHANNEL_ID = "auto_tap_overlay_channel"
        private const val NOTIFICATION_ID = 1001

        @Volatile
        var isOverlayRunning = false
            private set
    }

    private lateinit var windowManager: WindowManager
    private val serviceScope = CoroutineScope(Dispatchers.Main + Job())
    private var statsCollectorJob: Job? = null
    private var audioHapticHelper: AudioHapticHelper? = null

    // Floating Views
    private var controlPanelView: View? = null
    private var minimizedBubbleView: View? = null
    private var controlLayoutParams: WindowManager.LayoutParams? = null
    private var bubbleLayoutParams: WindowManager.LayoutParams? = null

    // Target Markers
    private val targetMarkers = mutableListOf<TargetMarkerHolder>()

    // Current automation settings
    private var currentMode = AutomationMode.SINGLE
    private var clickInterval = 100L
    private var clickDuration = 50L
    private var repeatCount = 10
    private var isInfinite = true
    private var randomInterval = false
    private var randomRadius = 0
    private var speedMultiplier = 1.0f

    // UI references on floating panel
    private var playPauseButton: TextView? = null
    private var statusBadge: TextView? = null
    private var clickCounterText: TextView? = null

    private data class TargetMarkerHolder(
        val view: View,
        val params: WindowManager.LayoutParams,
        var targetOrder: Int,
        var isSwipeEnd: Boolean = false
    )

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        audioHapticHelper = AudioHapticHelper(this)
        createNotificationChannel()
        isOverlayRunning = true
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP_OVERLAY) {
            stopSelf()
            return START_NOT_STICKY
        }

        // Start Foreground immediately
        val notification = buildNotification("Auto Tap Pro Ready", "Overlay controls are active")
        startForeground(NOTIFICATION_ID, notification)

        // Extract parameters
        val modeStr = intent?.getStringExtra(EXTRA_MODE) ?: AutomationMode.SINGLE.name
        currentMode = try {
            AutomationMode.valueOf(modeStr)
        } catch (e: Exception) {
            AutomationMode.SINGLE
        }
        clickInterval = intent?.getLongExtra(EXTRA_INTERVAL, 100L) ?: 100L
        clickDuration = intent?.getLongExtra(EXTRA_DURATION, 50L) ?: 50L
        repeatCount = intent?.getIntExtra(EXTRA_REPEAT, 10) ?: 10
        isInfinite = intent?.getBooleanExtra(EXTRA_INFINITE, true) ?: true
        randomInterval = intent?.getBooleanExtra(EXTRA_RANDOM_INTERVAL, false) ?: false
        randomRadius = intent?.getIntExtra(EXTRA_RANDOM_RADIUS, 0) ?: 0
        speedMultiplier = intent?.getFloatExtra(EXTRA_SPEED, 1.0f) ?: 1.0f

        setupFloatingPanel()
        setupInitialMarkers()
        observeAutomationEngine()

        return START_STICKY
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                "Auto Tap Pro Controls",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows active floating auto-clicker status"
                setShowBadge(false)
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(title: String, text: String): Notification {
        val appIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            appIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, FloatingOverlayService::class.java).apply {
            action = ACTION_STOP_OVERLAY
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setContentTitle(title)
            .setContentText(text)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Stop Overlay", stopPendingIntent)
            .build()
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setupFloatingPanel() {
        if (controlPanelView != null) return

        val layoutFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        controlLayoutParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            layoutFlag,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 40
            y = 200
        }

        // Build premium floating toolbar container
        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dpToPx(8), dpToPx(6), dpToPx(8), dpToPx(6))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = dpToPx(16).toFloat()
                setColor(Color.parseColor("#E60B162C")) // Semi-transparent dark slate
                setStroke(dpToPx(1), Color.parseColor("#334D66"))
            }
            elevation = dpToPx(8).toFloat()
        }

        // Drag handle bar
        val dragHandle = TextView(this).apply {
            text = "⠿"
            setTextColor(Color.parseColor("#64B5F6"))
            textSize = 18f
            setPadding(dpToPx(4), dpToPx(4), dpToPx(6), dpToPx(4))
        }
        rootLayout.addView(dragHandle)

        // Live Click Counter Badge
        clickCounterText = TextView(this).apply {
            text = "0"
            setTextColor(Color.parseColor("#69F0AE"))
            textSize = 13f
            typeface = android.graphics.Typeface.MONOSPACE
            setPadding(dpToPx(6), dpToPx(2), dpToPx(6), dpToPx(2))
            background = GradientDrawable().apply {
                cornerRadius = dpToPx(8).toFloat()
                setColor(Color.parseColor("#1B3B2B"))
            }
        }
        rootLayout.addView(clickCounterText)

        // Status pill
        statusBadge = TextView(this).apply {
            text = "IDLE"
            setTextColor(Color.parseColor("#B0BEC5"))
            textSize = 10f
            setPadding(dpToPx(6), dpToPx(4), dpToPx(6), dpToPx(4))
        }
        rootLayout.addView(statusBadge)

        // Play / Pause Button
        playPauseButton = createToolbarButton("▶", "#00E676") {
            togglePlayPause()
        }
        rootLayout.addView(playPauseButton)

        // Stop Button
        val stopButton = createToolbarButton("■", "#FF5252") {
            AutomationEngine.shared.stop()
        }
        rootLayout.addView(stopButton)

        // Add Target (+) Button
        val addTargetButton = createToolbarButton("+", "#40C4FF") {
            addTargetMarker()
        }
        rootLayout.addView(addTargetButton)

        // Remove Target (-) Button
        val removeTargetButton = createToolbarButton("−", "#FFA726") {
            removeLastTargetMarker()
        }
        rootLayout.addView(removeTargetButton)

        // Settings / App Button
        val settingsButton = createToolbarButton("⚙", "#E0E0E0") {
            val appIntent = Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            startActivity(appIntent)
        }
        rootLayout.addView(settingsButton)

        // Minimize Button
        val minimizeButton = createToolbarButton("🗕", "#B0BEC5") {
            minimizeToBubble()
        }
        rootLayout.addView(minimizeButton)

        // Close / Dismiss Button
        val closeButton = createToolbarButton("✕", "#EF5350") {
            stopSelf()
        }
        rootLayout.addView(closeButton)

        // Dragging Logic on rootLayout
        rootLayout.setOnTouchListener(createDragListener(controlLayoutParams!!) {
            windowManager.updateViewLayout(rootLayout, controlLayoutParams)
        })

        controlPanelView = rootLayout
        windowManager.addView(controlPanelView, controlLayoutParams)
    }

    private fun createToolbarButton(
        label: String,
        colorHex: String,
        onClick: () -> Unit
    ): TextView {
        return TextView(this).apply {
            text = label
            setTextColor(Color.parseColor(colorHex))
            textSize = 15f
            gravity = Gravity.CENTER
            minWidth = dpToPx(36)
            minHeight = dpToPx(36)
            setPadding(dpToPx(6), dpToPx(4), dpToPx(6), dpToPx(4))
            background = GradientDrawable().apply {
                cornerRadius = dpToPx(10).toFloat()
                setColor(Color.parseColor("#152238"))
            }
            isClickable = true
            isFocusable = true
            setOnClickListener {
                audioHapticHelper?.triggerVibration(15)
                onClick()
            }
        }
    }

    private fun setupInitialMarkers() {
        when (currentMode) {
            AutomationMode.SINGLE, AutomationMode.LONG_PRESS -> {
                createMarker(540, 1100, 1, false)
            }
            AutomationMode.MULTI -> {
                createMarker(380, 900, 1, false)
                createMarker(700, 1250, 2, false)
            }
            AutomationMode.SWIPE -> {
                createMarker(540, 1400, 1, false) // Start
                createMarker(540, 600, 1, true)   // End
            }
            AutomationMode.MACRO -> {
                // In Macro mode, markers represent recorded preview points
                createMarker(540, 1000, 1, false)
            }
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun createMarker(initialX: Int, initialY: Int, order: Int, isSwipeEnd: Boolean) {
        val layoutFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val sizePx = dpToPx(46)
        val params = WindowManager.LayoutParams(
            sizePx,
            sizePx,
            layoutFlag,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = initialX - sizePx / 2
            y = initialY - sizePx / 2
        }

        val container = FrameLayout(this)
        val markerView = TextView(this).apply {
            val label = when {
                currentMode == AutomationMode.SWIPE && isSwipeEnd -> "1E"
                currentMode == AutomationMode.SWIPE -> "1S"
                else -> "$order"
            }
            text = label
            setTextColor(Color.WHITE)
            textSize = 13f
            typeface = android.graphics.Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                val bgColor = if (isSwipeEnd) Color.parseColor("#E91E63") else Color.parseColor("#00E676")
                setColor(bgColor)
                setStroke(dpToPx(2), Color.WHITE)
            }
            elevation = dpToPx(6).toFloat()
        }
        container.addView(markerView)

        container.setOnTouchListener(createDragListener(params) {
            windowManager.updateViewLayout(container, params)
        })

        val holder = TargetMarkerHolder(container, params, order, isSwipeEnd)
        targetMarkers.add(holder)
        windowManager.addView(container, params)
    }

    private fun addTargetMarker() {
        val newOrder = targetMarkers.size + 1
        val lastParams = targetMarkers.lastOrNull()?.params
        val newX = (lastParams?.x ?: 500) + dpToPx(30)
        val newY = (lastParams?.y ?: 1000) + dpToPx(30)
        createMarker(newX, newY, newOrder, false)
    }

    private fun removeLastTargetMarker() {
        if (targetMarkers.size > 1) {
            val last = targetMarkers.removeAt(targetMarkers.lastIndex)
            windowManager.removeView(last.view)
        }
    }

    private fun togglePlayPause() {
        val engine = AutomationEngine.shared
        when (engine.status.value) {
            is AutomationStatus.Running -> {
                engine.pause()
            }
            is AutomationStatus.Paused -> {
                engine.resume()
            }
            is AutomationStatus.Idle, is AutomationStatus.Completed, is AutomationStatus.Error -> {
                startAutomationFromMarkers()
            }
            is AutomationStatus.Countdown -> {
                engine.stop()
            }
        }
    }

    private fun startAutomationFromMarkers() {
        val centerOffset = dpToPx(23).toFloat()
        val targets = targetMarkers.map { holder ->
            val centerScreenX = holder.params.x + centerOffset
            val centerScreenY = holder.params.y + centerOffset
            ClickTarget(
                x = centerScreenX,
                y = centerScreenY,
                order = holder.targetOrder,
                type = when (currentMode) {
                    AutomationMode.LONG_PRESS -> ActionType.LONG_PRESS
                    AutomationMode.SWIPE -> ActionType.SWIPE
                    else -> ActionType.TAP
                }
            )
        }

        val config = AutomationConfig(
            mode = currentMode,
            clickIntervalMs = clickInterval,
            clickDurationMs = clickDuration,
            repeatCount = repeatCount,
            isInfinite = isInfinite,
            randomInterval = randomInterval,
            randomRadiusPx = randomRadius,
            speedMultiplier = speedMultiplier,
            targets = targets
        )
        AutomationEngine.shared.start(config)
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun minimizeToBubble() {
        if (controlPanelView == null || minimizedBubbleView != null) return

        controlPanelView?.visibility = View.GONE

        val layoutFlag = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val bubbleSize = dpToPx(52)
        bubbleLayoutParams = WindowManager.LayoutParams(
            bubbleSize,
            bubbleSize,
            layoutFlag,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = controlLayoutParams?.x ?: 40
            y = controlLayoutParams?.y ?: 200
        }

        val bubble = TextView(this).apply {
            text = "⚡"
            textSize = 22f
            gravity = Gravity.CENTER
            setTextColor(Color.parseColor("#00E676"))
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.parseColor("#F20B162C"))
                setStroke(dpToPx(2), Color.parseColor("#00E676"))
            }
            elevation = dpToPx(8).toFloat()
            isClickable = true
            isFocusable = true
            setOnClickListener {
                expandFromBubble()
            }
        }

        bubble.setOnTouchListener(createDragListener(bubbleLayoutParams!!) {
            windowManager.updateViewLayout(bubble, bubbleLayoutParams)
        })

        minimizedBubbleView = bubble
        windowManager.addView(minimizedBubbleView, bubbleLayoutParams)
    }

    private fun expandFromBubble() {
        minimizedBubbleView?.let {
            windowManager.removeView(it)
            minimizedBubbleView = null
        }
        controlLayoutParams?.x = bubbleLayoutParams?.x ?: 40
        controlLayoutParams?.y = bubbleLayoutParams?.y ?: 200
        controlPanelView?.visibility = View.VISIBLE
        windowManager.updateViewLayout(controlPanelView, controlLayoutParams)
    }

    private fun observeAutomationEngine() {
        statsCollectorJob?.cancel()
        statsCollectorJob = serviceScope.launch {
            launch {
                AutomationEngine.shared.status.collectLatest { status ->
                    when (status) {
                        is AutomationStatus.Running -> {
                            playPauseButton?.text = "⏸"
                            playPauseButton?.setTextColor(Color.parseColor("#FFD54F"))
                            statusBadge?.text = "ACTIVE"
                            statusBadge?.setTextColor(Color.parseColor("#00E676"))
                        }
                        is AutomationStatus.Paused -> {
                            playPauseButton?.text = "▶"
                            playPauseButton?.setTextColor(Color.parseColor("#00E676"))
                            statusBadge?.text = "PAUSED"
                            statusBadge?.setTextColor(Color.parseColor("#FFA726"))
                        }
                        is AutomationStatus.Countdown -> {
                            playPauseButton?.text = "${status.secondsRemaining}"
                            statusBadge?.text = "WAIT"
                        }
                        is AutomationStatus.Idle -> {
                            playPauseButton?.text = "▶"
                            playPauseButton?.setTextColor(Color.parseColor("#00E676"))
                            statusBadge?.text = "IDLE"
                            statusBadge?.setTextColor(Color.parseColor("#B0BEC5"))
                        }
                        is AutomationStatus.Completed -> {
                            playPauseButton?.text = "▶"
                            statusBadge?.text = "DONE"
                        }
                        is AutomationStatus.Error -> {
                            playPauseButton?.text = "▶"
                            statusBadge?.text = "ERR"
                            statusBadge?.setTextColor(Color.RED)
                        }
                    }
                }
            }
            launch {
                AutomationEngine.shared.stats.collectLatest { stats ->
                    clickCounterText?.text = "${stats.currentClicks}"
                }
            }
        }
    }

    private fun createDragListener(
        params: WindowManager.LayoutParams,
        onPositionChanged: () -> Unit
    ): View.OnTouchListener {
        return object : View.OnTouchListener {
            private var initialX = 0
            private var initialY = 0
            private var initialTouchX = 0f
            private var initialTouchY = 0f
            private var isMoving = false

            @SuppressLint("ClickableViewAccessibility")
            override fun onTouch(v: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        initialX = params.x
                        initialY = params.y
                        initialTouchX = event.rawX
                        initialTouchY = event.rawY
                        isMoving = false
                        return false // Allow click listener to trigger if not dragged
                    }
                    MotionEvent.ACTION_MOVE -> {
                        val dx = (event.rawX - initialTouchX).toInt()
                        val dy = (event.rawY - initialTouchY).toInt()
                        if (Math.abs(dx) > dpToPx(4) || Math.abs(dy) > dpToPx(4)) {
                            isMoving = true
                            params.x = initialX + dx
                            params.y = initialY + dy
                            onPositionChanged()
                            return true
                        }
                    }
                    MotionEvent.ACTION_UP -> {
                        if (isMoving) return true
                    }
                }
                return false
            }
        }
    }

    private fun dpToPx(dp: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp.toFloat(),
            resources.displayMetrics
        ).toInt()
    }

    override fun onDestroy() {
        super.onDestroy()
        isOverlayRunning = false
        statsCollectorJob?.cancel()
        AutomationEngine.shared.stop()
        audioHapticHelper?.release()

        controlPanelView?.let {
            windowManager.removeView(it)
            controlPanelView = null
        }
        minimizedBubbleView?.let {
            windowManager.removeView(it)
            minimizedBubbleView = null
        }
        targetMarkers.forEach {
            windowManager.removeView(it.view)
        }
        targetMarkers.clear()
    }
}
